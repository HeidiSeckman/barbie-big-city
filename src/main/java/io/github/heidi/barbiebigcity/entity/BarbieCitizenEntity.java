package io.github.heidi.barbiebigcity.entity;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class BarbieCitizenEntity extends PathAwareEntity {
    private static final TrackedData<Integer> VARIANT = DataTracker.registerData(BarbieCitizenEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> BODY_SCALE = DataTracker.registerData(BarbieCitizenEntity.class, TrackedDataHandlerRegistry.FLOAT);
    @Nullable
    private BlockPos homePos = null;

    public BarbieCitizenEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        if (!world.isClient) {
            this.dataTracker.set(VARIANT, world.random.nextInt(6));
            float sc = switch (world.random.nextInt(3)) {
                case 0 -> 0.56f;
                case 1 -> 0.80f;
                default -> 0.96f + world.random.nextFloat() * 0.16f;
            };
            this.dataTracker.set(BODY_SCALE, sc);
        }
    }

    public void setHomePos(@Nullable BlockPos pos) {
        this.homePos = pos;
    }

    public static DefaultAttributeContainer.Builder createCitizenAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(VARIANT, 0);
        builder.add(BODY_SCALE, 1.0f);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new SidewalkAndHomeWanderGoal(this, 0.8));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public float getBodyScale() { return this.dataTracker.get(BODY_SCALE); }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Variant", getVariant());
        nbt.putFloat("BodyScale", getBodyScale());
        if (homePos != null) nbt.putLong("HomePos", homePos.asLong());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(VARIANT, nbt.getInt("Variant"));
        this.dataTracker.set(BODY_SCALE, nbt.contains("BodyScale") ? nbt.getFloat("BodyScale") : 1.0f);
        if (nbt.contains("HomePos")) this.homePos = BlockPos.fromLong(nbt.getLong("HomePos"));
    }

    private static class SidewalkAndHomeWanderGoal extends WanderAroundGoal {
        private final BarbieCitizenEntity citizen;

        public SidewalkAndHomeWanderGoal(BarbieCitizenEntity mob, double speed) {
            super(mob, speed, 50);
            this.citizen = mob;
        }

        @Nullable
        @Override
        protected Vec3d getWanderTarget() {
            if (citizen.homePos != null) {
                if (citizen.getBlockPos().getSquaredDistance(citizen.homePos) > 121) {
                    return Vec3d.ofBottomCenter(citizen.homePos);
                }
                return NoPenaltyTargeting.findTo(citizen, 7, 3, Vec3d.ofBottomCenter(citizen.homePos), Math.PI / 2);
            }
            for (int attempt = 0; attempt < 10; attempt++) {
                Vec3d candidate = NoPenaltyTargeting.find(citizen, 12, 3);
                if (candidate != null) {
                    Block floor = citizen.getWorld().getBlockState(BlockPos.ofFloored(candidate).down()).getBlock();
                    if (floor == ModBlocks.PINK_SIDEWALK || floor == ModBlocks.PASTEL_PINK_MARBLE
                            || floor == ModBlocks.PALM_PLANKS || floor == Blocks.SAND) {
                        return candidate;
                    }
                }
            }
            return null;
        }
    }
}
