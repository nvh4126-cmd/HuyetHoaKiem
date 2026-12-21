package com.huyetis.huyethoakiem;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server bao cho client thoi gian hoi chieu cua mot ky nang (de hien thi tren bang). */
public class CooldownPacket {
    private final int skill;
    private final int ticks;

    public CooldownPacket(int skill, int ticks) {
        this.skill = skill;
        this.ticks = ticks;
    }

    public static void encode(CooldownPacket p, FriendlyByteBuf buf) {
        buf.writeByte(p.skill);
        buf.writeInt(p.ticks);
    }

    public static CooldownPacket decode(FriendlyByteBuf buf) {
        return new CooldownPacket(buf.readByte(), buf.readInt());
    }

    public static void handle(CooldownPacket p, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientCooldowns.set(p.skill, p.ticks)));
        context.setPacketHandled(true);
    }
}
