package com.huyetis.huyethoakiem;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server bao cho client: mot lanh dia vua duoc mo. */
public class DomainPacket {
    private final double x;
    private final double y;
    private final double z;
    private final double radius;
    private final int duration;

    public DomainPacket(double x, double y, double z, double radius, int duration) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.radius = radius;
        this.duration = duration;
    }

    public static void encode(DomainPacket p, FriendlyByteBuf buf) {
        buf.writeDouble(p.x);
        buf.writeDouble(p.y);
        buf.writeDouble(p.z);
        buf.writeDouble(p.radius);
        buf.writeInt(p.duration);
    }

    public static DomainPacket decode(FriendlyByteBuf buf) {
        return new DomainPacket(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readInt());
    }

    public static void handle(DomainPacket p, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientDomains.add(p.x, p.y, p.z, p.radius, p.duration)));
        context.setPacketHandled(true);
    }
}
