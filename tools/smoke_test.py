"""Check Things' packaged assets and run registry and block-entity checks on an isolated server."""
import argparse
from pathlib import Path
import re
import socket
import struct
import subprocess
import sys
import tempfile
import time
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]


def verify_artifact():
    resources = ROOT / "src/main/resources"
    jar, = (ROOT / "build/libs").glob("things-neoforge-*.jar")
    required = [
        "assets/things/icon.png",
        "data/things/patchouli_books/almanac/book.json",
        "assets/things/patchouli_books/almanac/en_us/entries/items/displacement_tome.json",
        "assets/things/owo_ui/displacement_tome.xml",
        "assets/things/almanac/recipes.json",
        "assets/things/items/displacement_tome.json",
        "things.mixins.json",
        "LICENSE",
    ]
    with ZipFile(jar) as archive:
        assert all(archive.getinfo(name).file_size for name in required), required
        metadata = archive.read("META-INF/neoforge.mods.toml").decode("utf-8")
        assert 'authors = "glisco, Raijin"' in metadata
        for folder in ("assets", "data"):
            for file in (resources / folder).rglob("*"):
                if file.is_file():
                    assert archive.read(file.relative_to(resources).as_posix()) == file.read_bytes(), file
    print(f"Verified {jar.name}", flush=True)


def read_exact(connection, size):
    data = bytearray()
    while len(data) < size:
        chunk = connection.recv(size - len(data))
        if not chunk:
            raise ConnectionError("RCON connection closed")
        data.extend(chunk)
    return data


def receive(connection):
    size, = struct.unpack("<i", read_exact(connection, 4))
    if size < 10 or size > 65536:
        raise ValueError(f"Invalid RCON packet size: {size}")
    packet = read_exact(connection, size)
    request_id, kind = struct.unpack_from("<ii", packet)
    return request_id, kind, packet[8:-2].decode("utf-8")


def request(connection, request_id, kind, payload):
    packet = struct.pack("<ii", request_id, kind) + payload.encode() + b"\0\0"
    connection.sendall(struct.pack("<i", len(packet)) + packet)
    return receive(connection)


def rcon(port):
    connection = socket.create_connection(("127.0.0.1", port), timeout=90)
    request_id, kind, _ = request(connection, 1, 3, "local-smoke-test")
    if (request_id, kind) != (1, 2):
        connection.close()
        raise ConnectionError("RCON login failed")
    return connection


def command(connection, value):
    _, _, result = request(connection, 2, 2, value)
    print(f"{value} -> {result}", flush=True)
    return result


def prepare_run(directory):
    with socket.socket() as listener:
        listener.bind(("127.0.0.1", 0))
        port = listener.getsockname()[1]
    (directory / "eula.txt").write_text("eula=true\n")
    (directory / "server.properties").write_text(
        f"server-ip=127.0.0.1\nserver-port=0\nenable-rcon=true\nrcon.port={port}\n"
        "rcon.password=local-smoke-test\nlevel-seed=76183344\nview-distance=3\nsimulation-distance=3\n"
        "online-mode=false\nmax-tick-time=-1\nregion-file-compression=deflate\n"
    )
    return port


def run_server(directory, check):
    port = prepare_run(directory)
    wrapper = str(ROOT / ("gradlew.bat" if sys.platform == "win32" else "gradlew"))
    arguments = [wrapper, "--console=plain", "runServer", f"-PsmokeRunDir={directory}"]
    log_path = directory / "console.log"
    print(f"Server log: {log_path}", flush=True)
    with log_path.open("wb") as output:
        process = subprocess.Popen(arguments, cwd=ROOT, stdout=output, stderr=subprocess.STDOUT)
        try:
            deadline = time.monotonic() + 300
            while time.monotonic() < deadline:
                log = log_path.read_text(encoding="utf-8", errors="replace")
                if process.poll() is not None:
                    raise RuntimeError(f"Server exited before checks:\n{log[-6000:]}")
                if "Done (" in log:
                    try:
                        connection = rcon(port)
                    except OSError:
                        time.sleep(1)
                        continue
                    with connection:
                        try:
                            return check(connection, log)
                        finally:
                            try:
                                command(connection, "stop")
                            except (ConnectionError, OSError):
                                pass
                time.sleep(1)
            raise TimeoutError(f"Server did not start:\n{log[-6000:]}")
        finally:
            try:
                process.wait(timeout=45)
            except subprocess.TimeoutExpired:
                if sys.platform == "win32":
                    subprocess.run(["taskkill", "/PID", str(process.pid), "/T", "/F"], check=False)
                else:
                    process.terminate()
                process.wait(timeout=15)


def verify_server(connection, log):
    errors = re.findall(r"(?m)^.*(?:Parsing error|Failed to parse|Couldn't parse|Unknown recipe serializer).*things:.*$", log)
    assert not errors, errors
    assert "Failed to load datapacks" not in log
    assert "FabricLoaderBootstrap" not in log and "connectormod" not in log.lower()

    command(connection, "execute in minecraft:overworld run forceload add 0 0")
    for _ in range(45):
        if "test passed" in command(connection, "execute in minecraft:overworld if loaded 0 100 0").lower():
            break
        time.sleep(1)
    else:
        raise AssertionError("The test chunk did not load")

    def overworld(text):
        return command(connection, f"execute in minecraft:overworld run {text}")

    assert "changed the block" in overworld("setblock 0 99 0 minecraft:stone").lower()
    assert "changed the block" in overworld("setblock 0 100 0 things:placed_item[facing=down]").lower()
    result = overworld('data merge block 0 100 0 {item:{id:"minecraft:diamond",count:1},rotation:5}')
    assert "modified block data" in result.lower(), result
    result = overworld("data get block 0 100 0")
    assert "minecraft:diamond" in result and "rotation: 5" in result, result
    assert "changed the block" in overworld("setblock 1 100 0 things:gleaming_ore").lower()
    result = overworld('summon minecraft:item 0 100 0 {Tags:["things_smoke"],Item:{id:"things:displacement_tome",count:1}}')
    assert "summoned" in result.lower(), result
    result = overworld("data get entity @e[tag=things_smoke,limit=1] Item")
    assert "things:displacement_tome" in result, result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--artifact-only", action="store_true")
    args = parser.parse_args()
    verify_artifact()
    if args.artifact_only:
        return
    directory = Path(tempfile.mkdtemp(prefix="smoke-", dir=ROOT / "build"))
    run_server(directory, verify_server)
    print("Smoke checks passed", flush=True)


if __name__ == "__main__":
    main()
