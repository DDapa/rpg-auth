package dev.ddapa.rpg.auth.server;

import dev.ddapa.rpg.auth.network.AuthNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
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

        // RPG Characters is optional at the Auth module level. If installed,
        // begin character loading/creation after this session is authenticated.
        if (net.minecraftforge.fml.ModList.get().isLoaded("rpg_characters")) {
            try {
                Class<?> handler = Class.forName(
                        "dev.ddapa.rpg.characters.server.CharacterLoginHandler");
                handler.getMethod("onAuthenticated", ServerPlayer.class).invoke(null, player);
            } catch (ReflectiveOperationException ex) {
                player.sendMessage(new net.minecraft.network.chat.TextComponent(
                        "Не удалось запустить систему персонажей RPG. Подробности в консоли сервера."), player.getUUID());
                ex.printStackTrace();
            }
        }
    }

    /** Returns true only after this server session completed RPG authentication. */
    public static boolean isAuthenticated(ServerPlayer player) {
        return player != null && AUTHENTICATED.contains(player.getUUID());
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