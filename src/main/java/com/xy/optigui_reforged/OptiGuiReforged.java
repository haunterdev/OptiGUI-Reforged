package com.xy.optigui_reforged;

import com.xy.optigui_reforged.util.Constants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * The mod entry point. Everything runs on the client; on a dedicated server the mod loads and does nothing.
 */
@Mod(Constants.MOD_ID)
public final class OptiGuiReforged {
    public OptiGuiReforged() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            OptiGuiReforgedClient.init(FMLJavaModLoadingContext.get().getModEventBus());
        }
    }
}
