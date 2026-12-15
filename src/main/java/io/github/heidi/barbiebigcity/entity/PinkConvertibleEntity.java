package io.github.heidi.barbiebigcity.entity;

import net.minecraft.entity.*;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PinkConvertibleEntity extends Entity {
    private float speed = 0.0f;

    public PinkConvertibleEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    @Override
    public float getStepHeight() { return 1.0f;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {}

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient) {
            return player.startRiding(this) ? ActionResult.CONSUME : ActionResult.PASS;
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean canHit() { return !this.isRemoved(); }

    @Override
    public void tick() {
        super.tick();
        if (this.hasPassengers() && this.getFirstPassenger() instanceof PlayerEntity driver) {
            this.setYaw(driver.getYaw());
            float forward = driver.forwardSpeed;
            if (forward > 0) speed = Math.min(0.85f, speed + 0.04f);
            else if (forward < 0) speed = Math.max(-0.35f, speed - 0.04f);
            else speed *= 0.90f;

            float rad = this.getYaw() * ((float) Math.PI / 180F);
            Vec3d vel = new Vec3d(-MathHelper.sin(rad) * speed, this.isOnGround() ? -0.05 : -0.25, MathHelper.cos(rad) * speed);
            this.move(MovementType.SELF, vel);

            if (this.getWorld().isClient && Math.abs(speed) > 0.1f) {
                this.getWorld().addParticle(ParticleTypes.HEART, this.getX(), this.getY() + 0.4, this.getZ(), 0, 0.05, 0);
            }
        } else {
            speed *= 0.85f;
            this.move(MovementType.SELF, new Vec3d(0, -0.25, 0));
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {}

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {}
}
