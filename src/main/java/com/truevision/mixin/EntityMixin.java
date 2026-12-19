package com.truevision.mixin;

import com.truevision.VisionHelper;
import com.truevision.config.TrueVisionConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks Entity.isInvisibleTo purely for the local client player's perspective.
 *
 * Strictly isolates the integrated server thread and LAN guests in singleplayer by checking
 * {@code player != mc.player}, ensuring zero impact on server-side AI or game logic.
 *
 * Modpack compatibility:
 * - Zero @Overwrite annotations.
 * - priority = 1100 and require = 0 for conflict-free interoperability with ViaFabricPlus and optimization mods.
 */
@Mixin(value = Entity.class, priority = 1100)
public abstract class EntityMixin {

    @Inject(
        method = "isInvisibleTo",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void truevision$onIsInvisibleTo(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!TrueVisionConfig.isEnabled()) {
            return;
        }

        // Only affect the local client player's view (never integrated server or LAN ServerPlayers)
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || player != mc.player) {
            return;
        }

        if (VisionHelper.isTargetEntity((Entity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    /**
     * Reports TrueVision glowing targets on the client side so third-party entity occlusion
     * cullers that inspect {@link Entity#isCurrentlyGlowing()} (such as SiliciumX) exempt
     * revealed invisible mobs and avatars from wall occlusion culling when See Through Walls is enabled.
     * Strictly isolated to client-side levels so integrated servers and Lithium AI are untouched.
     */
    @Inject(
        method = "isCurrentlyGlowing",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void truevision$onIsCurrentlyGlowing(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self.level() == null || !self.level().isClientSide()) {
            return;
        }

        if (VisionHelper.shouldAppearGlowing(Minecraft.getInstance(), self)) {
            cir.setReturnValue(true);
        }
    }
}
