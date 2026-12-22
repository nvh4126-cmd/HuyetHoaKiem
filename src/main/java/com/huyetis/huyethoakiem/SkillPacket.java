package com.huyetis.huyethoakiem;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Goi tin tu client len server: nguoi choi vua bam phim ky nang (X, Z hoac V). */
public class SkillPacket {
    public static final int SLASH_SKILL = 0;  // phim X
    public static final int GATE_SKILL = 1;   // phim Z
    public static final int DOMAIN_SKILL = 2; // phim V
    public static final int SLASH_START = 3;   // bat dau giu phim X (gong)
    public static final int SLASH_RELEASE = 4; // tha phim X (ban)

    private final int skill;

    public SkillPacket(int skill) {
        this.skill = skill;
    }

    public static void encode(SkillPacket packet, FriendlyByteBuf buf) {
        buf.writeByte(packet.skill);
    }

    public static SkillPacket decode(FriendlyByteBuf buf) {
        return new SkillPacket(buf.readByte());
    }

    public static void handle(SkillPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            ItemStack held = player.getMainHandItem();
            if (held.getItem() instanceof HuyetHoaKiemItem sword) {
                switch (packet.skill) {
                    case GATE_SKILL -> sword.castGateSkill(player);
                    case DOMAIN_SKILL -> sword.castDomainSkill(player);
                    case SLASH_START -> sword.startSlashCharge(player);
                    case SLASH_RELEASE -> sword.releaseSlashCharge(player);
                    default -> sword.castSkill(player, 0.0D);
                }
            }
        });
        context.setPacketHandled(true);
    }
}
