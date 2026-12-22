package com.huyetis.huyethoakiem;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Bat phim X (giu de gong, tha de ban) / Z / V o phia client roi bao server. */
@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID, value = Dist.CLIENT)
public class ClientForgeEvents {
    private static boolean slashWasDown = false;
    private static boolean slashCharging = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();

        // Phim X: giu = gong, tha = ban
        while (ModKeys.SKILL.consumeClick()) {
            // bo qua: trang thai duoc theo doi bang isDown()
        }
        boolean down = ModKeys.SKILL.isDown();
        if (down && !slashWasDown) {
            if (canUse(mc) && ClientCooldowns.remainingSeconds(ClientCooldowns.SLASH) <= 0.0D) {
                ModNetwork.CHANNEL.sendToServer(new SkillPacket(SkillPacket.SLASH_START));
                slashCharging = true;
            }
        } else if (!down && slashWasDown && slashCharging) {
            ModNetwork.CHANNEL.sendToServer(new SkillPacket(SkillPacket.SLASH_RELEASE));
            slashCharging = false;
        }
        if (slashCharging && (mc.player == null
                || !(mc.player.getMainHandItem().getItem() instanceof HuyetHoaKiemItem))) {
            slashCharging = false; // da doi vat pham: server tu huy gong
        }
        slashWasDown = down;

        while (ModKeys.GATE_SKILL.consumeClick()) {
            send(mc, SkillPacket.GATE_SKILL);
        }
        while (ModKeys.DOMAIN_SKILL.consumeClick()) {
            send(mc, SkillPacket.DOMAIN_SKILL);
        }
    }

    private static boolean canUse(Minecraft mc) {
        return mc.player != null && mc.screen == null
                && mc.player.getMainHandItem().getItem() instanceof HuyetHoaKiemItem;
    }

    private static void send(Minecraft mc, int skill) {
        if (canUse(mc)) {
            ModNetwork.CHANNEL.sendToServer(new SkillPacket(skill));
        }
    }
}
