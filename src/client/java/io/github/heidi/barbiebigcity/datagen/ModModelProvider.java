package io.github.heidi.barbiebigcity.datagen;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import io.github.heidi.barbiebigcity.item.ModItemGroups;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.data.client.Models;

public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricDataOutput output) { super(output); }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator gen) {
        gen.registerSimpleCubeAll(ModBlocks.HOT_PINK_CONCRETE);
        gen.registerSimpleCubeAll(ModBlocks.PASTEL_PINK_MARBLE);
        gen.registerSimpleCubeAll(ModBlocks.ROSE_GOLD_TRIM);
        gen.registerSimpleCubeAll(ModBlocks.POOL_TILE);
        gen.registerSimpleCubeAll(ModBlocks.NEON_SIGN_BLOCK);
        gen.registerLog(ModBlocks.PALM_LOG).log(ModBlocks.PALM_LOG);
        gen.registerSimpleCubeAll(ModBlocks.PALM_PLANKS);
        gen.registerSimpleCubeAll(ModBlocks.PALM_LEAVES);
        gen.registerSimpleCubeAll(ModBlocks.CITY_ASPHALT);
        gen.registerSimpleCubeAll(ModBlocks.PINK_SIDEWALK);
        gen.registerLog(ModBlocks.GATED_WALL_PILLAR).log(ModBlocks.GATED_WALL_PILLAR);
    }

    @Override
    public void generateItemModels(ItemModelGenerator gen) {
        gen.register(ModItemGroups.PINK_CONVERTIBLE_KEY, Models.GENERATED);
    }
}
