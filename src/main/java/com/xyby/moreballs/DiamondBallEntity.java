package com.xyby.moreballs;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class DiamondBallEntity extends ThrowableItemProjectile {
    public DiamondBallEntity(EntityType<? extends DiamondBallEntity> type, Level level) {
        super(type, level);
    }

    public DiamondBallEntity(Level level, LivingEntity shooter) {
        super(XybyMod.DIAMOND_BALL_ENTITY.get(), shooter, level);
    }

    public DiamondBallEntity(Level level, double x, double y, double z) {
        super(XybyMod.DIAMOND_BALL_ENTITY.get(), x, y, z, level);
    }

    @Override
    protected Item getDefaultItem() {
        return XybyMod.DIAMOND_BALL.get();
    }
    @Override
    protected float getGravity() {
        return 0.02F;
    }

    private ParticleOptions getParticle() {
        return new ItemParticleOption(ParticleTypes.ITEM, this.getItem());
    }

    private void spawnHitParticles(ServerLevel serverLevel, HitResult result) {
        double px;
        double py;
        double pz;

        if (result instanceof BlockHitResult blockHit) {
            // 砸方块：用命中点沿法线往外推 0.15 格，避免嵌进方块
            Vec3 loc = blockHit.getLocation();
            Direction dir = blockHit.getDirection();
            px = loc.x + dir.getStepX() * 0.15D;
            py = loc.y + dir.getStepY() * 0.15D;
            pz = loc.z + dir.getStepZ() * 0.15D;
        } else {
            // 砸生物：EntityHitResult.getLocation() 是脚底坐标，必须用球自身的位置
            px = this.getX();
            py = this.getY();
            pz = this.getZ();
        }

        serverLevel.sendParticles(this.getParticle(), px, py, pz, 8, 0.05D, 0.05D, 0.05D, 0.12D);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity entity = result.getEntity();
        // 对所有生物（包括烈焰人）统一造成 0 点伤害，仅保留击退
        entity.hurt(this.damageSources().thrown(this, this.getOwner()), 21.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.STONE_BREAK, SoundSource.NEUTRAL,
                    1.0F, 1.65F);
            this.spawnHitParticles(serverLevel, result);
            this.discard();
        }
    }
}

