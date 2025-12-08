package me.lukiiy.allbuggy.mixin;

import me.lukiiy.allbuggy.client.AllbuggyIngameConfScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugOptionsScreen.class)
public abstract class DebugConfigMixin {
    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;visitWidgets(Ljava/util/function/Consumer;)V", shift = At.Shift.AFTER))
    private void allbuggy$addButton(CallbackInfo ci) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null) return;

        Button btn = Button.builder(Component.translatable("debug.flags.title"), b -> Minecraft.getInstance().setScreen(new AllbuggyIngameConfScreen())).size(90, 20).build();

        btn.setPosition(10, 10);
        ((ScreenAccessor) screen).addWidgetToRender(btn);
    }
}

