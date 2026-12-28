package dev.ddapa.rpg.auth.server;

import dev.ddapa.rpg.api.event.PlayerAuthenticatedEvent;
import dev.ddapa.rpg.auth.network.AuthNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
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
        MinecraftForge.EVENT_BUS.post(new PlayerAuthenticatedEvent(player));
    }

    /** Returns true only after this server session completed RPG authentication. */
    public static boolean isAuthenticated(ServerPlayer player) {
        return player != null && isAuthenticated(player.getUUID());
    }

    public static boolean isAuthenticated(UUID playerId) {
        return playerId != null && AUTHENTICATED.contains(playerId);
    }

    private static boolean blocked(Player player) {
        return player instanceof ServerPlayer serverPlayer
                && !AUTHENTICATED.contains(serverPlayer.getUUID());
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
        if (event.getEntity() instanceof Player player && blocked(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent event) {
        if (blocked(event.getPlayer())) event.setCanceled(true);
    }
}
