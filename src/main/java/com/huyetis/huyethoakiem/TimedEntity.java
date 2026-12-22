package com.huyetis.huyethoakiem;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

/** Vat the chi dung de hien thi hieu ung, tu bien mat sau mot thoi gian. */
public abstract class TimedEntity extends Entity {
    private static final EntityDataAccessor<Integer> LIFETIME =
            SynchedEntityData.defineId(TimedEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE =
            SynchedEntityData.defineId(TimedEntity.class, EntityDataSerializers.FLOAT);

    protected TimedEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setup(int lifetimeTicks, float size) {
        this.entityData.set(LIFETIME, lifetimeTicks);
        this.entityData.set(SIZE, size);
    }

    public int getLifetime() {
        return this.entityData.get(LIFETIME);
    }

    public float getSize() {
        return this.entityData.get(SIZE);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(LIFETIME, 60);
        this.entityData.define(SIZE, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount >= this.getLifetime()) {
            this.discard();
        }
    }

    /** Hop bao de loai bo (culling) du lon de khong bi mat hinh khi chi nhin thay mot phan. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(Math.max(1.0F, this.getSize()));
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
