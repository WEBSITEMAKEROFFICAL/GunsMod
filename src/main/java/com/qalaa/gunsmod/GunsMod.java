package com.qalaa.gunsmod;

import com.qalaa.gunsmod.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GunsMod implements ModInitializer {
    public static final String MOD_ID = "gunsmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.registerModItems();
        LOGGER.info("Qalaa Arsenal (GunsMod) loaded successfully for Minecraft 26.3!");
    }
}
