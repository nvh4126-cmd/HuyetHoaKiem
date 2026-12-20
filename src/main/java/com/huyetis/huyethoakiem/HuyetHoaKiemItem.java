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
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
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
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class HuyetHoaKiemItem extends SwordItem {
    private static final UUID REACH_MODIFIER_UUID = UUID.fromString("5b6e7c1a-3f2d-4a8e-9c41-7d2f0b8a6e13");

    /** Tam danh mac dinh 3 block + 2 = 5 block (che do sinh ton). */
    private static final double EXTRA_REACH = 2.0D;

    /** Thoi gian hoi chieu ky nang: 100 tick = 5 giay. */
    private static final int SKILL_COOLDOWN_TICKS = 100;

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

    /** Chuot phai: tung ky nang Tam Tram Khi (3 vet chem khi, moi vet 500 sat thuong, bay 40 block). */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            SlashSkill.cast(server, serverPlayer);
            server.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.4F, 0.6F);
        }
        player.getCooldowns().addCooldown(this, SKILL_COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Moi lan vung kiem: mot vet chem do xuat hien truoc mat nguoi choi. */
    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (entity.level() instanceof ServerLevel server) {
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
                .withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
