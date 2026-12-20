package com.huyetis.huyethoakiem;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Goi tin tu client len server: nguoi choi vua bam phim ky nang (X hoac Z). */
public class SkillPacket {
    public static final int SLASH_SKILL = 0; // phim X
    public static final int GATE_SKILL = 1;  // phim Z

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
                if (packet.skill == GATE_SKILL) {
                    sword.castGateSkill(player);
                } else {
                    sword.castSkill(player);
                }
            }
        });
        context.setPacketHandled(true);
    }
}
