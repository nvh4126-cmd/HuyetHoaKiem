package com.huyetis.huyethoakiem;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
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
 * Ky nang "Cong Bi Ngan" (phim Z): mo mot vong phep thuc duoi chan ke dich, re cay anh dao
 * moc len troi va siet chat muc tieu, hoa bi ngan do moc quanh vong, la anh dao roi.
 */
@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID)
public final class GateSkill {
    /** Thoi gian ton tai cua cong (tick). 70 tick = 3,5 giay. */
    public static final int DURATION = 70;
    /** Ban kinh vong phep thuc (block). */
    public static final double RADIUS = 6.0D;
    /** Sat thuong moi nhip siet cua re. */
    public static final float PULSE_DAMAGE = 100.0F;

    private static final int OPEN_TICKS = 12;     // cong mo xong thi re bat dau troi
    private static final int PULSE_INTERVAL = 10; // 10 tick = 0,5 giay moi nhip
    private static final int LAST_PULSE_TICK = 60;
    private static final double FIND_RANGE = 30.0D;
    private static final int LILY_COUNT = 10;

    private static final List<Gate> GATES = new ArrayList<>();

    private GateSkill() {
    }

    public static void cast(ServerLevel level, ServerPlayer player) {
        Vec3 center = findCenter(level, player);
        Gate gate = new Gate(level, player, center);
        GATES.add(gate);
        gate.spawnOpening(player);
        level.playSound(null, center.x, center.y, center.z,
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.6F, 0.5F);
    }

    /** Uu tien ke dich dang nam trong tam ngam, neu khong co thi lay diem dang nhin. */
    private static Vec3 findCenter(ServerLevel level, ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestDot = 0.9D;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(FIND_RANGE))) {
            if (!isEnemy(player, e)) {
                continue;
            }
            Vec3 to = e.getEyePosition().subtract(eye);
            double dist = to.length();
            if (dist < 0.5D || dist > FIND_RANGE) {
                continue;
            }
            double dot = to.normalize().dot(look);
            if (dot > bestDot && player.hasLineOfSight(e)) {
                bestDot = dot;
                best = e;
            }
        }
        if (best != null) {
            return best.position();
        }
        HitResult hit = player.pick(FIND_RANGE, 1.0F, false);
        if (hit.getType() != HitResult.Type.MISS) {
            return hit.getLocation();
        }
        return player.position().add(look.x * 8.0D, 0.0D, look.z * 8.0D);
    }

    private static boolean isEnemy(ServerPlayer owner, LivingEntity e) {
        if (e == owner || !e.isAlive() || e instanceof ArmorStand) {
            return false;
        }
        if (e instanceof TamableAnimal pet && pet.isOwnedBy(owner)) {
            return false;
        }
        if (e instanceof Player other) {
            return owner.canHarmPlayer(other);
        }
        return e instanceof Enemy;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || GATES.isEmpty()) {
            return;
        }
        Iterator<Gate> it = GATES.iterator();
        while (it.hasNext()) {
            if (!it.next().tick()) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        GATES.clear();
    }

    private static final class Gate {
        private final ServerLevel level;
        private final ServerPlayer owner;
        private final Vec3 center;
        private final Set<Integer> held = new HashSet<>();
        private int age;

        private Gate(ServerLevel level, ServerPlayer owner, Vec3 center) {
            this.level = level;
            this.owner = owner;
            this.center = center;
        }

        /** Vong phep thuc, re o giua, hoa bi ngan xung quanh. */
        private void spawnOpening(ServerPlayer caster) {
            double yaw = Math.toRadians(caster.getYRot());
            level.sendParticles(ModParticles.GATE.get(), center.x, center.y + 0.03D, center.z,
                    0, RADIUS, yaw, 0.0D, 1.0D);
            level.sendParticles(ModParticles.ROOT.get(), center.x, center.y, center.z,
                    0, 4.2D, DURATION, 0.0D, 1.0D);
            for (int i = 0; i < LILY_COUNT; i++) {
                double ang = (Math.PI * 2.0D) * i / LILY_COUNT + (level.random.nextDouble() - 0.5D) * 0.3D;
                double r = RADIUS * (0.88D + level.random.nextDouble() * 0.12D);
                double size = 0.9D + level.random.nextDouble() * 0.5D;
                level.sendParticles(ModParticles.LILY.get(),
                        center.x + Math.cos(ang) * r, center.y, center.z + Math.sin(ang) * r,
                        0, size, DURATION, 0.0D, 1.0D);
            }
        }

        /** @return true neu cong con ton tai. */
        private boolean tick() {
            if (owner.isRemoved()) {
                return false;
            }
            age++;

            // La anh dao roi
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, center.x, center.y + 3.5D, center.z,
                    3, RADIUS * 0.6D, 1.2D, RADIUS * 0.6D, 0.0D);

            if (age >= OPEN_TICKS) {
                AABB box = new AABB(center.x - RADIUS, center.y - 2.0D, center.z - RADIUS,
                        center.x + RADIUS, center.y + 4.0D, center.z + RADIUS);
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
                    if (!isEnemy(owner, target)) {
                        continue;
                    }
                    double dx = target.getX() - center.x;
                    double dz = target.getZ() - center.z;
                    if (dx * dx + dz * dz > RADIUS * RADIUS) {
                        continue;
                    }
                    if (held.add(target.getId())) {
                        level.sendParticles(ModParticles.ROOT.get(), target.getX(), target.getY(), target.getZ(),
                                0, 2.8D, DURATION - age, 0.0D, 1.0D);
                    }
                    // Re troi chat: khong cho di chuyen, chi cho roi xuong
                    Vec3 motion = target.getDeltaMovement();
                    target.setDeltaMovement(0.0D, Math.min(motion.y, 0.0D), 0.0D);
                    target.hurtMarked = true;

                    if (age % PULSE_INTERVAL == 0 && age <= LAST_PULSE_TICK) {
                        target.invulnerableTime = 0;
                        target.hurt(level.damageSources().playerAttack(owner), PULSE_DAMAGE);
                        level.sendParticles(ParticleTypes.CHERRY_LEAVES, target.getX(), target.getY(0.5D), target.getZ(),
                                12, 0.4D, 0.6D, 0.4D, 0.05D);
                        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.8F, 0.7F);
                    }
                }
            }
            return age < DURATION;
        }
    }
}
