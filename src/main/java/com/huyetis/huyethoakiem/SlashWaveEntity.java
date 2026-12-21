package com.huyetis.huyethoakiem;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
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

    private UUID ownerId;
    private final Set<Integer> hit = new HashSet<>();
    private double traveled;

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

        AABB box = new AABB(start, next).inflate(1.8D);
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
            target.hurt(level.damageSources().playerAttack(player), DAMAGE);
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
