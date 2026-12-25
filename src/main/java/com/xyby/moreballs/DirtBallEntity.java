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

public class DirtBallEntity extends ThrowableItemProjectile {
    public DirtBallEntity(EntityType<? extends DirtBallEntity> type, Level level) {
        super(type, level);
    }

    public DirtBallEntity(Level level, LivingEntity shooter) {
        super(XybyMod.DIRT_BALL_ENTITY.get(), shooter, level);
    }

    public DirtBallEntity(Level level, double x, double y, double z) {
        super(XybyMod.DIRT_BALL_ENTITY.get(), x, y, z, level);
    }

    @Override
    protected Item getDefaultItem() {
        return XybyMod.DIRT_BALL.get();
    }

    private ParticleOptions getParticle() {
        return new ItemParticleOption(ParticleTypes.ITEM, this.getItem());
    }

    private void spawnHitParticles(ServerLevel serverLevel, HitResult result) {
        Vec3 loc = result.getLocation();
        double px = loc.x;
        double py = loc.y;
        double pz = loc.z;

        // 砸中方块时沿命中面往外推 0.15 格，防止嵌入方块内部
        if (result instanceof BlockHitResult blockHit) {
            Direction dir = blockHit.getDirection();
            px += dir.getStepX() * 0.15D;
            py += dir.getStepY() * 0.15D;
            pz += dir.getStepZ() * 0.15D;
        }

        // 标准 8 颗物品碎屑粒子：在命中点直接爆开
        serverLevel.sendParticles(this.getParticle(), px, py, pz, 8, 0.05D, 0.05D, 0.05D, 0.12D);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity entity = result.getEntity();
        // 对所有生物（包括烈焰人）统一造成 0 点伤害，仅保留击退
        entity.hurt(this.damageSources().thrown(this, this.getOwner()), 0.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.GRAVEL_BREAK, SoundSource.NEUTRAL,
                    1.0F, 0.8F);
            this.spawnHitParticles(serverLevel, result);
            this.discard();
        }
    }
}
