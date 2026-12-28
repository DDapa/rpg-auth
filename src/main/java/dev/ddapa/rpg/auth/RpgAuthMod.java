package dev.ddapa.rpg.auth;

import dev.ddapa.rpg.auth.network.AuthNetwork;
import net.minecraftforge.fml.common.Mod;

@Mod(RpgAuthMod.MOD_ID)
public final class RpgAuthMod {
    public static final String MOD_ID = "rpgauth";

    public RpgAuthMod() {
        AuthNetwork.register();
    }
}
