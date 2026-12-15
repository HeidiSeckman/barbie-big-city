package io.github.heidi.barbiebigcity.datagen;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.registry.RegistryWrapper;
import java.util.concurrent.CompletableFuture;

public class ModLootTableProvider extends FabricBlockLootTableProvider {
    public ModLootTableProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> lookup) { super(output, lookup); }

    @Override
    public void generate() {
        addDrop(ModBlocks.HOT_PINK_CONCRETE);
        addDrop(ModBlocks.PASTEL_PINK_MARBLE);
        addDrop(ModBlocks.ROSE_GOLD_TRIM);
        addDrop(ModBlocks.POOL_TILE);
        addDrop(ModBlocks.NEON_SIGN_BLOCK);
        addDrop(ModBlocks.PALM_LOG);
        addDrop(ModBlocks.PALM_PLANKS);
        addDrop(ModBlocks.PALM_LEAVES);
        addDrop(ModBlocks.CITY_ASPHALT);
        addDrop(ModBlocks.PINK_SIDEWALK);
        addDrop(ModBlocks.GATED_WALL_PILLAR);
    }
}
