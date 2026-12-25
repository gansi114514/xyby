package com.xyby.moreballs;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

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
        // 使用泥土球本身的贴图作为 4×4 随机碎屑粒子
        return new ItemParticleOption(ParticleTypes.ITEM, this.getItem());
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            ParticleOptions particle = this.getParticle();
            for (int i = 0; i < 8; ++i) {
                double dx = this.random.nextDouble() * 2.0D - 1.0D; // -1.0 ~ 1.0
                double dy = this.random.nextDouble();               //  0.0 ~ 1.0
                double dz = this.random.nextDouble() * 2.0D - 1.0D; // -1.0 ~ 1.0
                double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (len < 1.0E-4D) {
                    dy = 1.0D;
                    len = 1.0D;
                }
                // 对应基岩版 Math.random(1, 4) 格/秒 → 除以 20 转为格/tick
                double speed = (1.0D + this.random.nextDouble() * 3.0D) / 20.0D;
                this.level().addParticle(particle,
                        this.getX(), this.getY(), this.getZ(),
                        dx / len * speed,
                        dy / len * speed,
                        dz / len * speed);
            }
        }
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
        if (!this.level().isClientSide) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.GRAVEL_BREAK, SoundSource.NEUTRAL,
                    1.0F, 0.8F);
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}



