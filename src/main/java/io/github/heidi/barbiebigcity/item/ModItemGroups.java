package io.github.heidi.barbiebigcity.item;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItemGroups {
    public static final Item PINK_CONVERTIBLE_KEY = Registry.register(Registries.ITEM,
            Identifier.of("barbie-big-city", "pink_convertible_key"),
            new ConvertibleKeyItem(new Item.Settings().maxCount(1)));

    public static final ItemGroup BARBIE_CITY_GROUP = Registry.register(Registries.ITEM_GROUP,
            Identifier.of("barbie-big-city", "barbie_city"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemgroup.barbie-big-city.barbie_city"))
                    .icon(() -> new ItemStack(ModBlocks.HOT_PINK_CONCRETE))
                    .entries((ctx, entries) -> {
                        entries.add(PINK_CONVERTIBLE_KEY);
                        entries.add(ModBlocks.HOT_PINK_CONCRETE);
                        entries.add(ModBlocks.PASTEL_PINK_MARBLE);
                        entries.add(ModBlocks.ROSE_GOLD_TRIM);
                        entries.add(ModBlocks.POOL_TILE);
                        entries.add(ModBlocks.NEON_SIGN_BLOCK);
                        entries.add(ModBlocks.PALM_LOG);
                        entries.add(ModBlocks.PALM_PLANKS);
                        entries.add(ModBlocks.PALM_LEAVES);
                        entries.add(ModBlocks.CITY_ASPHALT);
                        entries.add(ModBlocks.PINK_SIDEWALK);
                        entries.add(ModBlocks.GATED_WALL_PILLAR);
                    }).build());

    public static void registerItemGroups() {}
}
