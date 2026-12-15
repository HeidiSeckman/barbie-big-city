package io.github.heidi.barbiebigcity.render;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import io.github.heidi.barbiebigcity.entity.PinkConvertibleEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class PinkConvertibleRenderer extends EntityRenderer<PinkConvertibleEntity> {
    public PinkConvertibleRenderer(EntityRendererFactory.Context ctx) { super(ctx); }

    private void drawPart(MatrixStack m, VertexConsumerProvider vc, int light, BlockState state, float x, float y, float z, float sx, float sy, float sz) {
        m.push();
        m.translate(x, y, z);
        m.scale(sx, sy, sz);
        m.translate(-0.5f, 0f, -0.5f);
        MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(state, m, vc, light, OverlayTexture.DEFAULT_UV);
        m.pop();
    }

    @Override
    public void render(PinkConvertibleEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vc, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        // Full-size luxury convertible body, chrome bumper, windshield, leather seats, headlights & 4 tires
        drawPart(matrices, vc, light, ModBlocks.HOT_PINK_CONCRETE.getDefaultState(), 0f, 0.45f, 0f, 2.5f, 0.72f, 4.7f);
        drawPart(matrices, vc, light, ModBlocks.ROSE_GOLD_TRIM.getDefaultState(), 0f, 0.85f, 2.32f, 2.45f, 0.22f, 0.22f);
        drawPart(matrices, vc, light, ModBlocks.NEON_SIGN_BLOCK.getDefaultState(), -0.85f, 0.75f, 2.36f, 0.45f, 0.25f, 0.12f);
        drawPart(matrices, vc, light, ModBlocks.NEON_SIGN_BLOCK.getDefaultState(), 0.85f, 0.75f, 2.36f, 0.45f, 0.25f, 0.12f);
        drawPart(matrices, vc, light, Blocks.GLASS_PANE.getDefaultState(), 0f, 1.18f, 0.85f, 2.25f, 0.75f, 0.14f);
        drawPart(matrices, vc, light, Blocks.WHITE_WOOL.getDefaultState(), 0f, 0.92f, -0.45f, 2.05f, 0.55f, 1.65f);
        for (float wx : new float[]{-1.25f, 1.25f}) {
            for (float wz : new float[]{-1.45f, 1.45f}) {
                drawPart(matrices, vc, light, Blocks.BLACK_CONCRETE.getDefaultState(), wx, 0.0f, wz, 0.38f, 0.92f, 0.92f);
            }
        }
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vc, light);
    }

    @Override
    public Identifier getTexture(PinkConvertibleEntity entity) {
        return Identifier.of("barbie-big-city", "textures/block/hot_pink_concrete.png");
    }
}
