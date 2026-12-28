package dev.ddapa.rpg.auth.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ClientAuth {
    private static boolean registration;
    private ClientAuth() {}

    public static void open(boolean isRegistration) {
        registration = isRegistration;
        Minecraft.getInstance().setScreen(new RpgAuthScreen(
                Minecraft.getInstance().getUser().getName(), isRegistration));
    }

    public static void result(boolean success, String message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof RpgAuthScreen screen) {
            screen.setServerMessage(message, success);
            if (success) screen.closeAfterSuccess();
        }
    }
}
