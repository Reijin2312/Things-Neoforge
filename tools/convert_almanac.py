"""Convert the upstream Lavender Almanac into Patchouli's book format."""
import json
from pathlib import Path
import re

RESOURCES = Path(__file__).resolve().parents[1] / "src/main/resources"
SOURCE = RESOURCES / "assets/things/lavender"
BOOK_DATA = RESOURCES / "data/things/patchouli_books/almanac"
BOOK_ASSETS = RESOURCES / "assets/things/patchouli_books/almanac"


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def read_markdown(path):
    text = path.read_text(encoding="utf-8")
    header = re.match(r"^\x60{3}json\s*({.*?})\s*\x60{3}\s*", text, re.S)
    if header is None:
        raise ValueError(f"Missing Lavender entry metadata in {path}")
    return json.loads(header[1]), text[header.end():].strip()


def format_text(text):
    text = re.sub(r"\[([^\]]+)\]\((\^?[^)]+)\)",
                  lambda match: f"$(l:{match[2].removeprefix('^')}){match[1]}$(/l)", text)
    for old, new in {
        "{gold}": "$(6)", "{light_purple}": "$(d)", "{#999999}": "$(7)", "{#ff0000}": "$(c)", "{}": "$()",
    }.items():
        text = text.replace(old, new)
    text = re.sub(r"<keybind;([^>]+)>", r"$(k:\1)", text)
    return "$(br2)".join(" ".join(paragraph.splitlines()).strip() for paragraph in text.split("\n\n"))


def pages_for(text):
    result = []
    for page in re.split(r"\n\s*;{5}\s*\n", text):
        page = page.strip()
        if not page:
            continue
        offset = 0
        markup = r"<recipe;([^>]+)>|!\[\]\(([^,)]+),fit\)"
        for token in re.finditer(markup, page):
            prose = page[offset:token.start()].strip()
            if prose:
                result.append({"type": "patchouli:text", "text": format_text(prose)})
            if token[1]:
                result.append({"type": "patchouli:crafting", "recipe": token[1]})
            else:
                result.append({"type": "patchouli:image", "images": [token[2]], "border": False})
            offset = token.end()
        prose = page[offset:].strip()
        if prose:
            result.append({"type": "patchouli:text", "text": format_text(prose)})
    return result


def language_and_path(path, folder):
    relative = path.relative_to(SOURCE / folder / "almanac")
    if re.fullmatch("[a-z]{2}_[a-z]{2}", relative.parts[0]):
        return relative.parts[0], Path(*relative.parts[1:]).with_suffix(".json")
    return "en_us", relative.with_suffix(".json")


def main():
    _, landing = read_markdown(SOURCE / "entries/almanac/landing_page.md")
    write_json(BOOK_DATA / "book.json", {
        "name": "Things Almanac",
        "landing_text": format_text(landing),
        "version": "1",
        "use_resource_pack": True,
        "dont_generate_book": True,
        "custom_book_item": "things:things_almanac",
        "book_texture": "patchouli:textures/gui/book_purple.png",
        "show_progress": False,
    })
    write_json(BOOK_ASSETS / "en_us/categories/blocks.json",
               {"name": "Blocks", "description": "Ores, fixtures and other blocks.", "icon": "things:gleaming_ore"})
    for path in sorted((SOURCE / "categories").rglob("*.md")):
        language, relative = language_and_path(path, "categories")
        meta, body = read_markdown(path)
        write_json(BOOK_ASSETS / language / "categories" / relative,
                   {"name": meta["title"], "description": format_text(body), "icon": meta["icon"]})
    for path in sorted((SOURCE / "entries").rglob("*.md")):
        language, relative = language_and_path(path, "entries")
        meta, body = read_markdown(path)
        category = meta.get("category", "things:blocks")
        if relative.name == "landing_page.json":
            category = "things:items"
        entry = {"name": meta["title"], "category": category,
                 "icon": meta.get("icon", "things:things_almanac"), "pages": pages_for(body)}
        mapped_items = meta.get("associated_items", [])
        if mapped_items:
            entry["extra_recipe_mappings"] = {item: 0 for item in mapped_items}
        write_json(BOOK_ASSETS / language / "entries" / relative, entry)


if __name__ == "__main__":
    main()
