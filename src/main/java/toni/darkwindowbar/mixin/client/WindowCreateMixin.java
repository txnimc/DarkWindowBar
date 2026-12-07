package toni.darkwindowbar.mixin.client;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.darkwindowbar.DarkTitleBar;

/** Once the game has made its window. */
@Mixin(Minecraft.class)
public class WindowCreateMixin {
    @Shadow @Final private Window window;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void darkwindowbar$windowCreated(GameConfig gameConfig, CallbackInfo ci) {
        DarkTitleBar.apply(this.window.handle());
    }
}
