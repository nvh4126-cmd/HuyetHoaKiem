package com.huyetis.huyethoakiem;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Mot vet chem khi bay thang ra khoi kiem (ky nang Tam Tram Khi).
 * Bay xa toi da 40 block, xuyen qua ke dich, moi muc tieu chi bi trung mot lan, gay 500 sat thuong.
 */
public class SlashWaveEntity extends Entity {
    public static final float DAMAGE = 500.0F;
    public static final double SPEED = 2.2D;   // block moi tick
    public static final int MAX_RANGE = 40;    // block
    public static final float LIFE_TICKS = (float) (MAX_RANGE / SPEED);

    /** He so kich thuoc / sat thuong toi da khi gong day 20 giay. */
    public static final float MAX_SCALE = 3.0F;
    public static final float MAX_DAMAGE_MULTIPLIER = 5.0F;

    private static final EntityDataAccessor<Float> WAVE_SCALE =
            SynchedEntityData.defineId(SlashWaveEntity.class, EntityDataSerializers.FLOAT);

    private UUID ownerId;
    private final Set<Integer> hit = new HashSet<>();
    private double traveled;
    private float damage = DAMAGE;

    /** Kich thuoc vet chem (1 = binh thuong, toi da MAX_SCALE). */
    public void setWaveScale(float scale) {
        this.entityData.set(WAVE_SCALE, scale);
    }

    public float getWaveScale() {
        return this.entityData.get(WAVE_SCALE);
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public SlashWaveEntity(EntityType<? extends SlashWaveEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setOwner(ServerPlayer owner) {
        this.ownerId = owner.getUUID();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level)) {
            return; // vi tri duoc server dong bo xuong client
        }
        Player owner = this.ownerId == null ? null : level.getPlayerByUUID(this.ownerId);
        if (!(owner instanceof ServerPlayer player) || owner.isRemoved()) {
            this.discard();
            return;
        }

        Vec3 motion = this.getDeltaMovement();
        Vec3 start = this.position();
        Vec3 next = start.add(motion);
        boolean blocked = false;
        BlockHitResult clip = level.clip(new ClipContext(start, next,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (clip.getType() != HitResult.Type.MISS) {
            next = clip.getLocation();
            blocked = true;
        }

        AABB box = new AABB(start, next).inflate(1.8D * this.getWaveScale());
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (target == player || !target.isAlive() || this.hit.contains(target.getId())) {
                continue;
            }
            if (target instanceof Player other && !player.canHarmPlayer(other)) {
                continue;
            }
            if (target instanceof TamableAnimal pet && pet.isOwnedBy(player)) {
                continue;
            }
            this.hit.add(target.getId());
            target.invulnerableTime = 0; // de ca 3 vet chem deu gay du sat thuong
            target.hurt(level.damageSources().playerAttack(player), this.damage);
            double x = target.getX();
            double y = target.getY(0.5D);
            double z = target.getZ();
            level.sendParticles(ModParticles.SLASH.get(), x, y, z, 0, 0.85D, 0.0D, 0.0D, 1.0D);
            level.sendParticles(ModParticles.SLASH.get(), x, y, z, 0, -0.85D, 0.0D, 0.0D, 1.0D);
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, x, y, z, 16, 0.35D, 0.45D, 0.35D, 0.02D);
            level.playSound(null, x, y, z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.8F);
        }

        this.setPos(next);
        this.traveled += motion.length();
        if (blocked || this.traveled >= MAX_RANGE) {
            this.discard();
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(WAVE_SCALE, 1.0F);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(3.0D * this.getWaveScale());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
