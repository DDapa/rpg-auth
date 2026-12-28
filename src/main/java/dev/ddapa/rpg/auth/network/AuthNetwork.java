package dev.ddapa.rpg.auth.network;

import dev.ddapa.rpg.auth.RpgAuthMod;
import dev.ddapa.rpg.auth.client.ClientAuth;
import dev.ddapa.rpg.auth.server.AccountStore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class AuthNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(RpgAuthMod.MOD_ID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private AuthNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, OpenAuthS2C.class, OpenAuthS2C::encode, OpenAuthS2C::decode,
                OpenAuthS2C::handle);
        CHANNEL.registerMessage(1, SubmitAuthC2S.class, SubmitAuthC2S::encode, SubmitAuthC2S::decode,
                SubmitAuthC2S::handle);
        CHANNEL.registerMessage(2, AuthResultS2C.class, AuthResultS2C::encode, AuthResultS2C::decode,
                AuthResultS2C::handle);
    }

    public static void open(ServerPlayer player, boolean registration) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenAuthS2C(registration));
    }

    public static void result(ServerPlayer player, boolean success, String message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new AuthResultS2C(success, message));
    }

    public static class OpenAuthS2C {
        final boolean registration;
        OpenAuthS2C(boolean registration) { this.registration = registration; }
        static void encode(OpenAuthS2C msg, FriendlyByteBuf buf) { buf.writeBoolean(msg.registration); }
        static OpenAuthS2C decode(FriendlyByteBuf buf) { return new OpenAuthS2C(buf.readBoolean()); }
        static void handle(OpenAuthS2C msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientAuth.open(msg.registration));
            ctx.get().setPacketHandled(true);
        }
    }

    public static class SubmitAuthC2S {
        final String login;
        final String password;
        final boolean registration;
        public SubmitAuthC2S(String login, String password, boolean registration) {
            this.login = login; this.password = password; this.registration = registration;
        }
        static void encode(SubmitAuthC2S msg, FriendlyByteBuf buf) {
            buf.writeUtf(msg.login, 24); buf.writeUtf(msg.password, 128); buf.writeBoolean(msg.registration);
        }
        static SubmitAuthC2S decode(FriendlyByteBuf buf) {
            return new SubmitAuthC2S(buf.readUtf(24), buf.readUtf(128), buf.readBoolean());
        }
        static void handle(SubmitAuthC2S msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context context = ctx.get();
            ServerPlayer player = context.getSender();
            context.enqueueWork(() -> {
                if (player == null) return;
                char[] secret = msg.password.toCharArray();
                try {
                    AccountStore.Result result = msg.registration
                            ? AccountStore.register(player, msg.login, secret)
                            : AccountStore.login(player, msg.login, secret);
                    // Send the authentication result first so the client closes the
                    // login screen before the character module opens its next screen.
                    AuthNetwork.result(player, result.success, result.message);
                    if (result.success) {
                        dev.ddapa.rpg.auth.server.AuthEvents.authorize(player);
                    }
                } finally {
                    java.util.Arrays.fill(secret, '\0');
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static class AuthResultS2C {
        final boolean success;
        final String message;
        AuthResultS2C(boolean success, String message) { this.success = success; this.message = message; }
        static void encode(AuthResultS2C msg, FriendlyByteBuf buf) {
            buf.writeBoolean(msg.success); buf.writeUtf(msg.message, 160);
        }
        static AuthResultS2C decode(FriendlyByteBuf buf) {
            return new AuthResultS2C(buf.readBoolean(), buf.readUtf(160));
        }
        static void handle(AuthResultS2C msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientAuth.result(msg.success, msg.message));
            ctx.get().setPacketHandled(true);
        }
    }
}
