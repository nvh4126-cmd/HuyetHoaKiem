package com.huyetis.huyethoakiem;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collection;
import java.util.List;

/**
 * /huyetkiem reset            - reset hoi chieu ky nang cua chinh minh
 * /huyetkiem reset <nguoi>    - reset hoi chieu cua nguoi choi khac
 * (can quyen OP, cap 2 tro len)
 */
@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID)
public final class ModCommands {
    private ModCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("huyetkiem")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("reset")
                        .executes(ctx -> reset(ctx.getSource(), List.of(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> reset(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"))))));
    }

    private static int reset(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            HuyetHoaKiemItem.resetCooldowns(player);
        }
        int count = players.size();
        source.sendSuccess(() -> Component.translatable("commands.huyethoakiem.reset", count), true);
        return count;
    }
}
