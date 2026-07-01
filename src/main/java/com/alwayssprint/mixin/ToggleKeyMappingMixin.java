package com.alwayssprint.mixin;

import com.alwayssprint.AlwaysSprint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.ToggleKeyMapping;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents the sprint toggle key from being toggled OFF and from being reset.
 * Automatically initializes the sprint toggle key to ON when the mod is enabled.
 */
@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin {

    @Inject(method = "<init>(Ljava/lang/String;ILnet/minecraft/client/KeyMapping$Category;Ljava/util/function/BooleanSupplier;Z)V", at = @At("RETURN"))
    private void alwaysSprint$init1(CallbackInfo ci) {
        alwaysSprint$init();
    }

    @Inject(method = "<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILnet/minecraft/client/KeyMapping$Category;Ljava/util/function/BooleanSupplier;Z)V", at = @At("RETURN"))
    private void alwaysSprint$init2(CallbackInfo ci) {
        alwaysSprint$init();
    }

    private void alwaysSprint$init() {
        if (AlwaysSprint.isEnabled()) {
            ToggleKeyMapping self = (ToggleKeyMapping) (Object) this;
            if ("key.sprint".equals(self.getName())) {
                ((KeyMappingAccessor) self).setDownField(true);
            }
        }
    }

    /**
     * Intercept setDown to prevent toggling OFF when the mod is enabled.
     * Overrides vanilla setDown for keySprint so it behaves as a toggle even if
     * vanilla sprint setting is Hold mode.
     */
    @Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
    private void alwaysSprint$overrideSetDown(boolean down, CallbackInfo ci) {
        if (!AlwaysSprint.isEnabled()) return;

        ToggleKeyMapping self = (ToggleKeyMapping) (Object) this;
        Minecraft mc = Minecraft.getInstance();

        // Only intercept the sprint key
        if (mc.options == null || self != mc.options.keySprint) return;

        // Override sprint key behaviour:
        // A press (down=true) turns sprint ON if it was OFF. If it was already ON, keep it ON.
        // A release (down=false) does nothing.
        if (down && !self.isDown()) {
            ((KeyMappingAccessor) self).setDownField(true);
        }
        ci.cancel();
    }

    /**
     * Intercept reset() to prevent clearing the sprint toggle state.
     * reset() is called during player recreation, dimension changes, disconnect, etc.
     */
    @Inject(method = "reset", at = @At("HEAD"), cancellable = true)
    private void alwaysSprint$preventReset(CallbackInfo ci) {
        if (!AlwaysSprint.isEnabled()) return;

        ToggleKeyMapping self = (ToggleKeyMapping) (Object) this;
        Minecraft mc = Minecraft.getInstance();

        // Only intercept the sprint key
        if (mc.options == null || self != mc.options.keySprint) return;

        // Only preserve if currently toggled ON
        if (self.isDown()) {
            ci.cancel();
        }
    }
}
