package dev.ddapa.rpg.auth;

import dev.ddapa.rpg.api.RpgServices;
import dev.ddapa.rpg.auth.network.AuthNetwork;
import dev.ddapa.rpg.auth.server.AuthEvents;
import net.minecraftforge.fml.common.Mod;

@Mod(RpgAuthMod.MOD_ID)
public final class RpgAuthMod {
    public static final String MOD_ID = "rpgauth";

    public RpgAuthMod() {
        RpgServices.registerAuthenticationService(AuthEvents::isAuthenticated);
        AuthNetwork.register();
    }
}
