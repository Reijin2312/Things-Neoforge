package com.glisco.things.mixin.client.access;

import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BookViewScreen.class)
public interface BookViewScreenAccessor {
    @Accessor("currentPage")
    int things$currentPage();

    @Invoker("backgroundLeft")
    int things$backgroundLeft();

    @Invoker("backgroundTop")
    int things$backgroundTop();
}
