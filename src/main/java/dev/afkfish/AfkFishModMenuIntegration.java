package dev.afkfish;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;

public final class AfkFishModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            AfkFishConfig config = AfkFishConfig.get();

            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.translatable("title.afk-fish.config"));
            builder.setSavingRunnable(AfkFishConfig::save);

            ConfigCategory general = builder.getOrCreateCategory(Text.translatable("category.afk-fish.general"));
            ConfigEntryBuilder entries = builder.entryBuilder();

            general.addEntry(entries.startBooleanToggle(Text.translatable("option.afk-fish.auto_start"), config.autoStartNearWater)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> config.autoStartNearWater = value)
                    .build());

            general.addEntry(entries.startIntSlider(Text.translatable("option.afk-fish.scan_radius"), config.scanRadius, 2, 12)
                    .setDefaultValue(5)
                    .setSaveConsumer(value -> config.scanRadius = value)
                    .build());

            general.addEntry(entries.startIntSlider(Text.translatable("option.afk-fish.recast_delay"), config.recastDelayTicks, 2, 40)
                    .setDefaultValue(14)
                    .setSaveConsumer(value -> config.recastDelayTicks = value)
                    .build());

            general.addEntry(entries.startBooleanToggle(Text.translatable("option.afk-fish.actionbar"), config.showActionBarState)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> config.showActionBarState = value)
                    .build());

            return builder.build();
        };
    }
}
