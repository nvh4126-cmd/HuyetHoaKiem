package com.huyetis.huyethoakiem;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Ky nang "Banh Truong Lanh Dia" (phim V): mo mot lanh dia hinh cau ban kinh 20 block (duong kinh 40 block).
 * Ke dich ben trong bi soi day do troi chat va chiu sat thuong lien tuc.
 * Phan hinh anh (cay anh dao, thien ha, hoa bi ngan, day do) duoc ve o phia client.
 */
@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID)
public final class DomainSkill {
    /** Thoi gian lanh dia ton tai (tick). 400 tick = 20 giay. */
    public static final int DURATION = 400;
    /** Ban kinh lanh dia (block). */
    public static final double RADIUS = 20.0D;
    /** Sat thuong moi nhip. */
    public static final float PULSE_DAMAGE = 100.0F;
    /** 20 tick = 1 giay moi nhip. */
    private static final int PULSE_INTERVAL = 20;

    private static final List<Domain> DOMAINS = new ArrayList<>();

    private DomainSkill() {
    }

    public static void cast(ServerLevel level, ServerPlayer player) {
        Vec3 center = player.position();
        DOMAINS.add(new Domain(level, player, center));
        ModNetwork.CHANNEL.send(PacketDistributor.DIMENSION.with(level::dimension),
                new DomainPacket(center.x, center.y, center.z, RADIUS, DURATION));
        level.playSound(null, center.x, center.y, center.z,
                SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 2.0F, 0.6F);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || DOMAINS.isEmpty()) {
            return;
        }
        Iterator<Domain> it = DOMAINS.iterator();
        while (it.hasNext()) {
            if (!it.next().tick()) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        DOMAINS.clear();
    }

    private static final class Domain {
        private final ServerLevel level;
        private final ServerPlayer owner;
        private final Vec3 center;
        private int age;

        private Domain(ServerLevel level, ServerPlayer owner, Vec3 center) {
            this.level = level;
            this.owner = owner;
            this.center = center;
        }

        private boolean tick() {
            if (owner.isRemoved()) {
                return false;
            }
            age++;
            AABB box = new AABB(center.x - RADIUS, center.y - RADIUS, center.z - RADIUS,
                    center.x + RADIUS, center.y + RADIUS, center.z + RADIUS);
            double radiusSqr = RADIUS * RADIUS;
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
                if (!GateSkill.isEnemy(owner, target)) {
                    continue;
                }
                Vec3 mid = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
                if (mid.distanceToSqr(center) > radiusSqr) {
                    continue;
                }
                // Day do troi chat: khong di chuyen duoc, chi roi xuong
                Vec3 motion = target.getDeltaMovement();
                target.setDeltaMovement(0.0D, Math.min(motion.y, 0.0D), 0.0D);
                target.hurtMarked = true;

                if (age % PULSE_INTERVAL == 0) {
                    target.invulnerableTime = 0;
                    target.hurt(level.damageSources().playerAttack(owner), PULSE_DAMAGE);
                }
            }
            return age < DURATION;
        }
    }
}
