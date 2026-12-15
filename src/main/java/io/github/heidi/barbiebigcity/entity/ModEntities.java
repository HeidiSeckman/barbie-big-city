package io.github.heidi.barbiebigcity.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<PinkConvertibleEntity> PINK_CONVERTIBLE = Registry.register(
            Registries.ENTITY_TYPE, Identifier.of("barbie-big-city", "pink_convertible"),
            EntityType.Builder.create(PinkConvertibleEntity::new, SpawnGroup.MISC).dimensions(1.9f, 1.1f).build());

    public static final EntityType<BarbieCitizenEntity> BARBIE_CITIZEN = Registry.register(
            Registries.ENTITY_TYPE, Identifier.of("barbie-big-city", "barbie_citizen"),
            EntityType.Builder.create(BarbieCitizenEntity::new, SpawnGroup.CREATURE).dimensions(0.6f, 1.95f).build());

    public static void registerEntities() {
        FabricDefaultAttributeRegistry.register(BARBIE_CITIZEN, BarbieCitizenEntity.createCitizenAttributes());
    }
}
