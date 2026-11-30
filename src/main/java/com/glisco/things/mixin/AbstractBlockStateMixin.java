package com.glisco.things.mixin;

import com.glisco.things.Things;
import net.minecraft.world.LockCode;
import com.glisco.things.mixin.access.LockableContainerBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public class AbstractBlockStateMixin {

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void disallowBreakingLockedContainers(BlockGetter world, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        if (!Things.CONFIG.makeLockedContainersUnbreakable()) return;

        if (!(world.getBlockEntity(pos) instanceof LockableContainerBlockEntityAccessor lockable) ||
                lockable.things$getLock().equals(LockCode.NO_LOCK)) return;

        cir.setReturnValue(-1f);
    }

}
