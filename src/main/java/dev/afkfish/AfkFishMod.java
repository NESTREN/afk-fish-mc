package dev.afkfish;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AfkFishMod implements ModInitializer {
    public static final String MOD_ID = "afk-fish";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        AfkFishConfig.load();
        LOGGER.info("AFK Fish initialized");
    }
}
