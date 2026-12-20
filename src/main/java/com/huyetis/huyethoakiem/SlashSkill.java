package com.huyetis.huyethoakiem;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Ky nang "Tam Tram Khi": tung 3 vet chem khi tu kiem, bay xa toi da 40 block,
 * xuat phat cung mot cho roi tach ra dan (khong di song song). Moi vet 500 sat thuong
 * (tong 1500 neu ca ba cung trung mot muc tieu).
 */
@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID)
public final class SlashSkill {
    public static final int MAX_RANGE = 40;
    public static final float DAMAGE_PER_SLASH = 500.0F;

    private static final double SPEED = 2.0D;                       // block moi tick (40 block ~ 1 giay)
    private static final double[] YAW_OFFSETS_DEG = {-9.0D, 0.0D, 9.0D}; // goc tach cua 3 vet chem

    private static final List<Wave> WAVES = new ArrayList<>();

    private SlashSkill() {
    }

    public static void cast(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 origin = player.getEyePosition().add(look.scale(1.0D)).add(0.0D, -0.4D, 0.0D);
        for (double deg : YAW_OFFSETS_DEG) {
            Vec3 dir = look.yRot((float) Math.toRadians(deg)).normalize();
            WAVES.add(new Wave(level, player, origin, dir));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || WAVES.isEmpty()) {
            return;
        }
        Iterator<Wave> it = WAVES.iterator();
        while (it.hasNext()) {
            if (!it.next().tick()) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        WAVES.clear();
    }

    private static final class Wave {
        private final ServerLevel level;
        private final ServerPlayer owner;
        private final Vec3 dir;
        private final Set<Integer> hit = new HashSet<>();
        private Vec3 pos;
        private double traveled;

        private Wave(ServerLevel level, ServerPlayer owner, Vec3 pos, Vec3 dir) {
            this.level = level;
            this.owner = owner;
            this.pos = pos;
            this.dir = dir;
        }

        /** @return true neu vet chem con bay tiep. */
        private boolean tick() {
            if (owner.isRemoved() || owner.level() != level) {
                return false;
            }
            Vec3 next = pos.add(dir.scale(SPEED));
            boolean blocked = false;
            BlockHitResult clip = level.clip(new ClipContext(pos, next,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
            if (clip.getType() != HitResult.Type.MISS) {
                next = clip.getLocation();
                blocked = true;
            }

            AABB box = new AABB(pos, next).inflate(1.8D);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
                if (target == owner || !target.isAlive() || hit.contains(target.getId())) {
                    continue;
                }
                if (target instanceof Player other && !owner.canHarmPlayer(other)) {
                    continue;
                }
                if (target instanceof TamableAnimal pet && pet.isOwnedBy(owner)) {
                    continue;
                }
                hit.add(target.getId());
                target.invulnerableTime = 0; // de 3 vet chem deu gay du sat thuong
                target.hurt(level.damageSources().playerAttack(owner), DAMAGE_PER_SLASH);
                double x = target.getX();
                double y = target.getY(0.5D);
                double z = target.getZ();
                level.sendParticles(ModParticles.SLASH.get(), x, y, z, 0, 0.85D, 0.0D, 0.0D, 1.0D);
                level.sendParticles(ModParticles.SLASH.get(), x, y, z, 0, -0.85D, 0.0D, 0.0D, 1.0D);
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, x, y, z, 16, 0.35D, 0.45D, 0.35D, 0.02D);
                level.playSound(null, x, y, z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.8F);
            }

            pos = next;
            traveled += SPEED;
            level.sendParticles(ModParticles.WAVE.get(), pos.x, pos.y, pos.z, 0, dir.x, dir.y, dir.z, 1.0D);
            return !blocked && traveled < MAX_RANGE;
        }
    }
}
