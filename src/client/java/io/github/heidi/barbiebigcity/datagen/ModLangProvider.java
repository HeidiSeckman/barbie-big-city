package io.github.heidi.barbiebigcity.datagen;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import io.github.heidi.barbiebigcity.item.ModItemGroups;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;
import java.util.concurrent.CompletableFuture;

public class ModLangProvider extends FabricLanguageProvider {
    public ModLangProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> lookup) { super(output, lookup); }

    @Override
    public void generateTranslations(RegistryWrapper.WrapperLookup lookup, TranslationBuilder builder) {
        builder.add("itemgroup.barbie-big-city.barbie_city", "Barbie Big City");
        builder.add(ModItemGroups.PINK_CONVERTIBLE_KEY, "Pink Convertible Keys");
        builder.add(ModBlocks.HOT_PINK_CONCRETE, "Hot Pink Concrete");
        builder.add(ModBlocks.PASTEL_PINK_MARBLE, "Pastel Pink Marble");
        builder.add(ModBlocks.ROSE_GOLD_TRIM, "Rose Gold Trim");
        builder.add(ModBlocks.POOL_TILE, "Glowing Pool Tile");
        builder.add(ModBlocks.NEON_SIGN_BLOCK, "Barbie Neon Light");
        builder.add(ModBlocks.PALM_LOG, "Palm Log");
        builder.add(ModBlocks.PALM_PLANKS, "Palm Planks");
        builder.add(ModBlocks.PALM_LEAVES, "Palm Leaves");
        builder.add(ModBlocks.CITY_ASPHALT, "City Asphalt Road");
        builder.add(ModBlocks.PINK_SIDEWALK, "Pink Terrazzo Sidewalk");
        builder.add(ModBlocks.GATED_WALL_PILLAR, "Gated Estate Pillar");
    }
}
