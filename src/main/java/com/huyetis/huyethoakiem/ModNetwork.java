package com.huyetis.huyethoakiem;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HuyetHoaKiemMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    public static void register() {
        CHANNEL.registerMessage(0, SkillPacket.class,
                SkillPacket::encode, SkillPacket::decode, SkillPacket::handle);
        CHANNEL.registerMessage(1, DomainPacket.class,
                DomainPacket::encode, DomainPacket::decode, DomainPacket::handle);
        CHANNEL.registerMessage(2, CooldownPacket.class,
                CooldownPacket::encode, CooldownPacket::decode, CooldownPacket::handle);
    }
}
