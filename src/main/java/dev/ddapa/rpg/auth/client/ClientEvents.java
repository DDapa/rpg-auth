package dev.ddapa.rpg.auth.client;

import dev.ddapa.rpg.auth.RpgAuthMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ScreenEvent;

@Mod.EventBusSubscriber(modid = RpgAuthMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onScreenClose(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof RpgAuthScreen) {
            // The authentication screen can be reopened by the server on the next login.
        }
    }
}
