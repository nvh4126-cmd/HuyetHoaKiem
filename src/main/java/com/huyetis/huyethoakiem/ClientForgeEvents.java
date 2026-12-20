package com.huyetis.huyethoakiem;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Bat phim X / Z o phia client roi bao server tung ky nang. */
@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID, value = Dist.CLIENT)
public class ClientForgeEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        while (ModKeys.SKILL.consumeClick()) {
            if (canUse(mc)) {
                ModNetwork.CHANNEL.sendToServer(new SkillPacket(SkillPacket.SLASH_SKILL));
            }
        }
        while (ModKeys.GATE_SKILL.consumeClick()) {
            if (canUse(mc)) {
                ModNetwork.CHANNEL.sendToServer(new SkillPacket(SkillPacket.GATE_SKILL));
            }
        }
    }

    private static boolean canUse(Minecraft mc) {
        return mc.player != null && mc.screen == null
                && mc.player.getMainHandItem().getItem() instanceof HuyetHoaKiemItem;
    }
}
