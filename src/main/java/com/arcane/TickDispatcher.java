package com.arcane;

import com.arcane.ambient.AmbientFieldResolver;
import com.arcane.ambient.ManaPoisoningService;
import com.arcane.execution.EnvironmentalSnapshot;
import com.arcane.execution.scheduler.SpellTickScheduler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class TickDispatcher {
    private static final int AMBIENT_INTERVAL_TICKS = 20;
    private static final int INSCRIPTION_INTERVAL_TICKS = 10;

    private TickDispatcher() {}

    public static void onServerTick(MinecraftServer server) {
        SpellTickScheduler.tick(server);
        com.arcane.execution.Telekinesis.tick(server);
        com.arcane.execution.CastChannels.tick(server);
        com.arcane.execution.Phase4Service.tick(server);
        com.arcane.execution.ChorusService.tick(server);
        if (server.getTickCount() % AMBIENT_INTERVAL_TICKS == 0) {
            tickAmbient(server);
        }
        if (server.getTickCount() % INSCRIPTION_INTERVAL_TICKS == 0) {
            boolean particles = server.getTickCount() % AMBIENT_INTERVAL_TICKS == 0;
            for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
                com.arcane.inscribing.InscribingService.tickWorld(level, particles);
            }
        }
    }

    private static void tickAmbient(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            com.arcane.ambient.CrystalFragments.tick(player);
            EnvironmentalSnapshot environment = com.arcane.ambient.CrystalFragments.forCaster(player,
                    AmbientFieldResolver.resolve(player.serverLevel(), player.blockPosition()));
            com.arcane.network.ArcaneSync.setEnvironment(player, environment);
            ManaPoisoningService.tick(player, environment);
            ManaPoisoningService.wildCast(player, environment);
            com.arcane.inscribing.InscribingService.syncDecals(player);
        }
    }
}
