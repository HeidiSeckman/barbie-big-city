package io.github.heidi.barbiebigcity.block;

import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public class ModBlocks {
    public static final Block HOT_PINK_CONCRETE = register("hot_pink_concrete", new Block(AbstractBlock.Settings.copy(Blocks.PINK_CONCRETE).strength(1.8f)));
    public static final Block PASTEL_PINK_MARBLE = register("pastel_pink_marble", new Block(AbstractBlock.Settings.copy(Blocks.QUARTZ_BLOCK).strength(1.5f).sounds(BlockSoundGroup.CALCITE)));
    public static final Block ROSE_GOLD_TRIM = register("rose_gold_trim", new Block(AbstractBlock.Settings.copy(Blocks.GOLD_BLOCK).strength(2.0f).luminance(s -> 3)));
    public static final Block POOL_TILE = register("pool_tile", new Block(AbstractBlock.Settings.copy(Blocks.PRISMARINE).strength(1.2f).luminance(s -> 8)));
    public static final Block PALM_LOG = register("palm_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.OAK_LOG)));
    public static final Block PALM_PLANKS = register("palm_planks", new Block(AbstractBlock.Settings.copy(Blocks.OAK_PLANKS)));
    public static final Block PALM_LEAVES = register("palm_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.OAK_LEAVES)));
    public static final Block CITY_ASPHALT = register("city_asphalt", new Block(AbstractBlock.Settings.copy(Blocks.BLACK_CONCRETE).strength(2.0f)));
    public static final Block PINK_SIDEWALK = register("pink_sidewalk", new Block(AbstractBlock.Settings.copy(Blocks.SMOOTH_STONE).strength(1.5f)));
    public static final Block GATED_WALL_PILLAR = register("gated_wall_pillar", new PillarBlock(AbstractBlock.Settings.copy(Blocks.QUARTZ_PILLAR)));
    public static final Block NEON_SIGN_BLOCK = register("neon_sign_block", new Block(AbstractBlock.Settings.copy(Blocks.SEA_LANTERN).luminance(s -> 15)));

    private static Block register(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of("barbie-big-city", name), new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, Identifier.of("barbie-big-city", name), block);
    }

    public static void registerModBlocks() {}
}
