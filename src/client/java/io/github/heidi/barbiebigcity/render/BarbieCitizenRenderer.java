package io.github.heidi.barbiebigcity.render;

import io.github.heidi.barbiebigcity.entity.BarbieCitizenEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class BarbieCitizenRenderer extends BipedEntityRenderer<BarbieCitizenEntity, BipedEntityModel<BarbieCitizenEntity>> {
    private static final Identifier[] SKINS = {
            Identifier.of("barbie-big-city", "textures/entity/citizen_0.png"),
            Identifier.of("barbie-big-city", "textures/entity/citizen_1.png"),
            Identifier.of("barbie-big-city", "textures/entity/citizen_2.png"),
            Identifier.of("barbie-big-city", "textures/entity/citizen_3.png"),
            Identifier.of("barbie-big-city", "textures/entity/citizen_4.png"),
            Identifier.of("barbie-big-city", "textures/entity/citizen_5.png")
    };

    public BarbieCitizenRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 0.5f);
    }

    @Override
    protected void scale(BarbieCitizenEntity entity, MatrixStack matrices, float amount) {
        float h = entity.getBodyScale();
        float w = 0.88f + ((entity.getVariant() % 3) * 0.12f);
        matrices.scale(w, h, w);
    }

    @Override
    public Identifier getTexture(BarbieCitizenEntity entity) {
        return SKINS[Math.abs(entity.getVariant()) % SKINS.length];
    }
}
