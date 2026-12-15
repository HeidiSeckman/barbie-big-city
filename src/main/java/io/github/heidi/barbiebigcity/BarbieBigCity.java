package io.github.heidi.barbiebigcity;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import io.github.heidi.barbiebigcity.entity.ModEntities;
import io.github.heidi.barbiebigcity.item.ModItemGroups;
import io.github.heidi.barbiebigcity.worldgen.BarbieCityGenerator;
import net.fabricmc.api.ModInitializer;

public class BarbieBigCity implements ModInitializer {
    public static final String MOD_ID = "barbie-big-city";

    @Override
    public void onInitialize() {
        ModItemGroups.registerItemGroups();
        ModBlocks.registerModBlocks();
        ModEntities.registerEntities();
        BarbieCityGenerator.register();
    }
}
