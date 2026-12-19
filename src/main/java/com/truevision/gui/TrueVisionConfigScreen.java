package com.truevision.gui;

import com.truevision.TrueVisionClient;
import com.truevision.config.TrueVisionConfig;
import com.truevision.config.VisionMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Pure vanilla Minecraft 26.4.1 configuration screen for TrueVision.
 * Accessible via Mod Menu (when installed) or the client-side /tv config command,
 * with zero external UI library dependencies (works without Cloth Config or YACL).
 */
public class TrueVisionConfigScreen extends Screen {
    private static final int BUTTON_WIDTH = 240;
    private static final int BUTTON_HEIGHT = 20;
    private static final int ROW_SPACING = 24;

    private final Screen parent;

    public TrueVisionConfigScreen(Screen parent) {
        super(Component.literal("TrueVision Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int leftX = centerX - (BUTTON_WIDTH / 2);
        int y = Math.max(46, this.height / 2 - 78);

        // 1. Master Enable Toggle
        this.addRenderableWidget(
            CycleButton.onOffBuilder(TrueVisionConfig.isEnabled())
                .withTooltip(value -> Tooltip.create(Component.literal(
                    "Enable or disable TrueVision entity reveal on the client."
                )))
                .create(
                    leftX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                    Component.literal("TrueVision"),
                    (button, value) -> TrueVisionConfig.setEnabled(value)
                )
        );
        y += ROW_SPACING;

        // 2. Vision Mode Selector
        this.addRenderableWidget(
            CycleButton.<VisionMode>builder(
                    mode -> Component.literal(mode.getDisplayName()),
                    TrueVisionConfig.getVisionMode()
                )
                .withValues(VisionMode.values())
                .withTooltip(mode -> Tooltip.create(Component.literal(mode.getDescription())))
                .create(
                    leftX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                    Component.literal("Vision Mode"),
                    (button, value) -> TrueVisionConfig.setVisionMode(value)
                )
        );
        y += ROW_SPACING;

        // 3. See Through Walls Toggle
        this.addRenderableWidget(
            CycleButton.onOffBuilder(TrueVisionConfig.isSeeThroughWalls())
                .withTooltip(value -> Tooltip.create(Component.literal(
                    value
                        ? "Outlines and sneaking nametags remain visible through solid walls."
                        : "Visual line-of-sight only (glass and fences still allow vision)."
                )))
                .create(
                    leftX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                    Component.literal("See Through Walls"),
                    (button, value) -> TrueVisionConfig.setSeeThroughWalls(value)
                )
        );
        y += ROW_SPACING;

        // 4. Target Filter Toggle (Players Only vs All Living Entities)
        this.addRenderableWidget(
            CycleButton.<Boolean>builder(
                    playersOnly -> Component.literal(playersOnly ? "§aPlayers Only" : "§ePlayers & Mobs"),
                    TrueVisionConfig.isAffectPlayersOnly()
                )
                .withValues(Boolean.FALSE, Boolean.TRUE)
                .withTooltip(playersOnly -> Tooltip.create(Component.literal(
                    "Server hologram ArmorStands and decorative ItemFrames are always ignored."
                )))
                .create(
                    leftX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                    Component.literal("Target Filter"),
                    (button, value) -> TrueVisionConfig.setAffectPlayersOnly(value)
                )
        );
        y += ROW_SPACING;

        // 5. [INVIS] Nametag Badge Toggle
        this.addRenderableWidget(
            CycleButton.onOffBuilder(TrueVisionConfig.isShowNameBadge())
                .withTooltip(value -> Tooltip.create(Component.literal(
                    "Prefix revealed players and custom-named mobs with an [INVIS] nametag badge."
                )))
                .create(
                    leftX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                    Component.literal("[INVIS] Nametag Badge"),
                    (button, value) -> TrueVisionConfig.setShowNameBadge(value)
                )
        );
        y += ROW_SPACING + 10;

        // Footer buttons: Reset Defaults & Done
        int halfWidth = (BUTTON_WIDTH - 8) / 2;
        this.addRenderableWidget(
            Button.builder(Component.literal("Reset Defaults"), button -> {
                TrueVisionConfig.resetDefaults();
                if (this.minecraft != null && this.minecraft.gui != null) {
                    this.minecraft.gui.setScreen(new TrueVisionConfigScreen(this.parent));
                }
            }).bounds(leftX, y, halfWidth, BUTTON_HEIGHT).build()
        );

        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                .bounds(leftX + halfWidth + 8, y, halfWidth, BUTTON_HEIGHT)
                .build()
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int centerX = this.width / 2;
        graphics.centeredText(this.font, this.title, centerX, 20, 0xFFFFFFFF);

        String keyInfo = "Keybinds: [" + TrueVisionClient.getToggleKeyLabel() + "] Toggle  |  ["
            + TrueVisionClient.getModeKeyLabel() + "] Cycle Mode  |  Commands: /tv";
        graphics.centeredText(this.font, Component.literal(keyInfo), centerX, this.height - 20, 0xFFA0A0A0);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
