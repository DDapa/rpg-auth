package dev.ddapa.rpg.auth.server;

import dev.ddapa.rpg.auth.network.AuthNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public final class AuthEvents {
    private AuthEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AuthNetwork.open(player, !AccountStore.exists(player.getUUID()));
    }
}
