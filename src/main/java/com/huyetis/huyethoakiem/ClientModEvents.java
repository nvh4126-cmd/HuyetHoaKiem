package com.huyetis.huyethoakiem;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SLASH.get(), SlashParticle.Provider::new);
        event.registerSpriteSet(ModParticles.WAVE.get(), WaveParticle.Provider::new);
        event.registerSpriteSet(ModParticles.GATE.get(), GateParticle.Provider::new);
        event.registerSpriteSet(ModParticles.ROOT.get(), sprites -> new StandingParticle.Provider(sprites, true));
        event.registerSpriteSet(ModParticles.LILY.get(), sprites -> new StandingParticle.Provider(sprites, false));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SLASH_WAVE.get(), SlashWaveRenderer::new);
        event.registerEntityRenderer(ModEntities.GATE.get(), GateRenderer::new);
        event.registerEntityRenderer(ModEntities.ROOTS.get(), RootsRenderer::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ModKeys.SKILL);
        event.register(ModKeys.GATE_SKILL);
        event.register(ModKeys.DOMAIN_SKILL);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("skill_panel", SkillPanelOverlay.INSTANCE);
    }
}
