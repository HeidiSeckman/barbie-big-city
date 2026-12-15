package io.github.heidi.barbiebigcity;

import io.github.heidi.barbiebigcity.datagen.ModLangProvider;
import io.github.heidi.barbiebigcity.datagen.ModLootTableProvider;
import io.github.heidi.barbiebigcity.datagen.ModModelProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class BarbieBigCityDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider(ModModelProvider::new);
        pack.addProvider(ModLootTableProvider::new);
        pack.addProvider(ModLangProvider::new);
    }
}
