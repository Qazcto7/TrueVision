package com.truevision.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.truevision.gui.TrueVisionConfigScreen;

/**
 * Optional Mod Menu integration entrypoint.
 * Only loaded by Fabric when Mod Menu is installed, adding a native config button for TrueVision.
 */
public class TrueVisionModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return TrueVisionConfigScreen::new;
    }
}
