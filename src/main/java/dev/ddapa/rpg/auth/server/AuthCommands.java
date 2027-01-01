package dev.ddapa.rpg.auth.server;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TextComponent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;

@Mod.EventBusSubscriber
public final class AuthCommands {
    private AuthCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("rpg")
                .then(Commands.literal("password")
                    .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", StringArgumentType.word())
                            .then(Commands.argument("new_password", StringArgumentType.word())
                                .executes(context -> {
                                    String playerName = StringArgumentType.getString(context, "player");
                                    char[] password = StringArgumentType.getString(context, "new_password").toCharArray();
                                    try {
                                        AccountStore.Result result = AccountStore.setPassword(playerName, password);
                                        context.getSource().sendSuccess(new TextComponent(result.message), result.success);
                                        return result.success ? 1 : 0;
                                    } finally {
                                        Arrays.fill(password, '\\0');
                                    }
                                }))))));
    }
}
