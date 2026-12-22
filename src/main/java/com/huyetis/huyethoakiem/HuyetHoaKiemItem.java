package com.huyetis.huyethoakiem;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class HuyetHoaKiemItem extends SwordItem {
    private static final UUID REACH_MODIFIER_UUID = UUID.fromString("5b6e7c1a-3f2d-4a8e-9c41-7d2f0b8a6e13");

    /** Tam danh mac dinh 3 block + 2 = 5 block (che do sinh ton). */
    private static final double EXTRA_REACH = 2.0D;

    /** Thoi gian hoi chieu ky nang: 100 tick = 5 giay. */
    private static final int SKILL_COOLDOWN_TICKS = 100;

    /** Hoi chieu ky nang Cong Bi Ngan (phim Z): 300 tick = 15 giay. */
    private static final int GATE_COOLDOWN_TICKS = 300;
    private static final String GATE_READY_TAG = "huyethoakiem_gate_ready";

    /** Hoi chieu ky nang Banh Truong Lanh Dia (phim V): 4000 tick = 200 giay. */
    private static final int DOMAIN_COOLDOWN_TICKS = 4000;
    private static final String DOMAIN_READY_TAG = "huyethoakiem_domain_ready";

    private static final String SKILL_SWING_TAG = "huyethoakiem_skill_swing";

    private static void syncCooldown(ServerPlayer player, int skill, int ticks) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CooldownPacket(skill, ticks));
    }

    public HuyetHoaKiemItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    /** Them thuoc tinh tam danh (entity reach) cho tay chinh. */
    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        Multimap<Attribute, AttributeModifier> base = super.getDefaultAttributeModifiers(slot);
        if (slot != EquipmentSlot.MAINHAND) {
            return base;
        }
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(base);
        builder.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(REACH_MODIFIER_UUID,
                "Weapon modifier", EXTRA_REACH, AttributeModifier.Operation.ADDITION));
        return builder.build();
    }

    /**
     * Ky nang Tam Tram Khi, kich hoat bang phim X (xem SkillPacket).
     * 3 vet chem khi, moi vet 500 sat thuong, bay xa 40 block.
     */
    public void castSkill(ServerPlayer player, double charge) {
        if (player.getCooldowns().isOnCooldown(this)) {
            player.displayClientMessage(Component.translatable("message.huyethoakiem.cooldown")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        ServerLevel level = player.serverLevel();
        SlashSkill.cast(level, player, charge);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.4F + (float) charge, 0.6F - 0.25F * (float) charge);
        player.getCooldowns().addCooldown(this, SKILL_COOLDOWN_TICKS);
        syncCooldown(player, ClientCooldowns.SLASH, SKILL_COOLDOWN_TICKS);
        // Danh dau de lan vung kiem nay khong tao vet chem tam gan (chi co 3 vet chem bay ra)
        player.getPersistentData().putLong(SKILL_SWING_TAG, level.getGameTime());
        player.swing(InteractionHand.MAIN_HAND, true);
    }

    /** Bat dau gong Tam Tram Khi (nguoi choi vua nhan giu phim X). */
    public void startSlashCharge(ServerPlayer player) {
        if (player.getCooldowns().isOnCooldown(this)) {
            player.displayClientMessage(Component.translatable("message.huyethoakiem.cooldown")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        SlashSkill.beginCharge(player);
    }

    /** Tha phim X: ban 3 vet chem, kich thuoc va sat thuong theo thoi gian da gong. */
    public void releaseSlashCharge(ServerPlayer player) {
        double charge = SlashSkill.endCharge(player);
        if (charge < 0.0D) {
            return; // khong o trang thai gong (vd. dang hoi chieu)
        }
        castSkill(player, charge);
    }

    /** Xoa het hoi chieu 3 ky nang (X, Z, V) va cap nhat bang ky nang tren client. */
    public static void resetCooldowns(ServerPlayer player) {
        player.getPersistentData().remove(GATE_READY_TAG);
        player.getPersistentData().remove(DOMAIN_READY_TAG);
        player.getCooldowns().removeCooldown(ModItems.HUYET_HOA_KIEM.get());
        syncCooldown(player, ClientCooldowns.SLASH, 0);
        syncCooldown(player, ClientCooldowns.GATE, 0);
        syncCooldown(player, ClientCooldowns.DOMAIN, 0);
    }

    /** Ky nang Cong Bi Ngan, kich hoat bang phim Z (xem GateSkill). */
    public void castGateSkill(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        if (now < player.getPersistentData().getLong(GATE_READY_TAG)) {
            player.displayClientMessage(Component.translatable("message.huyethoakiem.cooldown")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        GateSkill.cast(level, player);
        player.getPersistentData().putLong(GATE_READY_TAG, now + GATE_COOLDOWN_TICKS);
        syncCooldown(player, ClientCooldowns.GATE, GATE_COOLDOWN_TICKS);
        player.swing(InteractionHand.MAIN_HAND, true);
    }

    /** Ky nang Banh Truong Lanh Dia, kich hoat bang phim V (xem DomainSkill). */
    public void castDomainSkill(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        if (now < player.getPersistentData().getLong(DOMAIN_READY_TAG)) {
            player.displayClientMessage(Component.translatable("message.huyethoakiem.cooldown")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        DomainSkill.cast(level, player);
        player.getPersistentData().putLong(DOMAIN_READY_TAG, now + DOMAIN_COOLDOWN_TICKS);
        syncCooldown(player, ClientCooldowns.DOMAIN, DOMAIN_COOLDOWN_TICKS);
        player.swing(InteractionHand.MAIN_HAND, true);
    }

    /** Moi lan vung kiem: mot vet chem do xuat hien truoc mat nguoi choi. */
    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (entity.level() instanceof ServerLevel server
                && entity.getPersistentData().getLong(SKILL_SWING_TAG) != server.getGameTime()) {
            Vec3 pos = entity.getEyePosition()
                    .add(entity.getLookAngle().scale(2.4D))
                    .add(0.0D, -0.25D, 0.0D);
            double roll = (entity.getRandom().nextFloat() - 0.5F) * 1.8F;
            server.sendParticles(ModParticles.SLASH.get(), pos.x, pos.y, pos.z, 0, roll, 0.0D, 0.0D, 1.0D);
        }
        return false;
    }

    /** Trung muc tieu: hai vet chem cat cheo nhau nhu xe rach + hat mau. */
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.level() instanceof ServerLevel server) {
            double x = target.getX();
            double y = target.getY(0.5D);
            double z = target.getZ();
            server.sendParticles(ModParticles.SLASH.get(), x, y, z, 0, 0.85D, 0.0D, 0.0D, 1.0D);
            server.sendParticles(ModParticles.SLASH.get(), x, y, z, 0, -0.85D, 0.0D, 0.0D, 1.0D);
            server.sendParticles(ParticleTypes.CRIMSON_SPORE, x, y, z, 24, 0.35D, 0.45D, 0.35D, 0.02D);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huyethoakiem.huyet_hoa_kiem.lore1")
                .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable("item.huyethoakiem.huyet_hoa_kiem.lore2")
                .withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("item.huyethoakiem.huyet_hoa_kiem.skill")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.OBFUSCATED));
        tooltip.add(Component.translatable("item.huyethoakiem.huyet_hoa_kiem.skill2")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.OBFUSCATED));
        tooltip.add(Component.translatable("item.huyethoakiem.huyet_hoa_kiem.skill3")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.OBFUSCATED));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
