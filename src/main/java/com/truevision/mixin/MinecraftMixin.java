package com.truevision.mixin;

import com.truevision.VisionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks Minecraft.shouldEntityAppearGlowing for OPAQUE_GLOWING mode.
 *
 * Enables Minecraft's native outline buffer for revealed invisible entities while
 * respecting the seeThroughWalls visual line-of-sight option (transparent blocks such as
 * glass do not block vision) and Sodium's entity culling exemption check.
 */
@Mixin(value = Minecraft.class, priority = 1100)
public abstract class MinecraftMixin {

    @Inject(
        method = "shouldEntityAppearGlowing",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void truevision$onShouldEntityAppearGlowing(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (VisionHelper.shouldAppearGlowing((Minecraft) (Object) this, entity)) {
            cir.setReturnValue(true);
        }
    }
}
