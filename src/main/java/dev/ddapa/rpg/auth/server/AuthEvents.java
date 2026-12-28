package dev.ddapa.rpg.auth.server;

import dev.ddapa.rpg.auth.network.AuthNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber
public final class AuthEvents {
    private static final Set<UUID> AUTHENTICATED = ConcurrentHashMap.newKeySet();
    private AuthEvents() {}

    public static void authorize(ServerPlayer player) {
        AUTHENTICATED.add(player.getUUID());
    }

    private static boolean blocked(net.minecraft.world.entity.player.Player player) {
        return player instanceof ServerPlayer serverPlayer && !AUTHENTICATED.contains(serverPlayer.getUUID());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AUTHENTICATED.remove(player.getUUID());
        AuthNetwork.open(player, !AccountStore.exists(player.getUUID()));
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        AUTHENTICATED.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (blocked(event.getPlayer())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (blocked(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent event) {
        if (blocked(event.getPlayer())) event.setCanceled(true);
    }
}
