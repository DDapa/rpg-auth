package dev.ddapa.rpg.auth.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.ddapa.rpg.auth.security.PasswordHasher;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class AccountStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Account>>() {}.getType();
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("rpg-auth/accounts.json");
    private static final Map<String, Account> ACCOUNTS = new HashMap<>();
    private static boolean loaded;

    private AccountStore() {}

    public static synchronized boolean exists(UUID uuid) {
        load();
        return ACCOUNTS.containsKey(uuid.toString());
    }

    public static synchronized Result register(ServerPlayer player, String login, char[] password) {
        load();
        String normalized = login.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("[a-zA-Z0-9_]{3,24}"))
            return Result.fail("Логин: 3–24 символа (латиница, цифры, _).");
        if (password.length < 8) return Result.fail("Пароль должен содержать минимум 8 символов.");
        String key = player.getUUID().toString();
        if (ACCOUNTS.containsKey(key)) return Result.fail("Для этого Minecraft-аккаунта регистрация уже создана.");
        for (Account account : ACCOUNTS.values())
            if (account.login.equalsIgnoreCase(normalized)) return Result.fail("Этот логин уже занят.");

        ACCOUNTS.put(key, new Account(normalized, player.getGameProfile().getName(), PasswordHasher.hash(password)));
        if (!save()) {
            ACCOUNTS.remove(key);
            return Result.fail("Не удалось сохранить аккаунт. Попробуйте позже.");
        }
        return Result.ok("Аккаунт создан. Добро пожаловать!");
    }

    public static synchronized Result login(ServerPlayer player, String login, char[] password) {
        load();
        String key = player.getUUID().toString();
        Account account = ACCOUNTS.get(key);
        if (account == null) return Result.fail("RPG-аккаунт не найден. Зарегистрируйтесь.");
        if (!account.login.equalsIgnoreCase(login.trim()) || !PasswordHasher.verify(password, account.passwordHash))
            return Result.fail("Неверный логин или пароль.");
        return Result.ok("Вход выполнен. Добро пожаловать!");
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) {
                Map<String, Account> data = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), MAP_TYPE);
                if (data != null) ACCOUNTS.putAll(data);
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot load RPG auth accounts", ex);
        }
    }

    private static boolean save() {
        try {
            Files.createDirectories(FILE.getParent());
            Path temp = FILE.resolveSibling("accounts.json.tmp");
            Files.writeString(temp, GSON.toJson(ACCOUNTS), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            try {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    public static final class Result {
        public final boolean success;
        public final String message;
        private Result(boolean success, String message) { this.success = success; this.message = message; }
        static Result ok(String message) { return new Result(true, message); }
        static Result fail(String message) { return new Result(false, message); }
    }

    private static final class Account {
        String login;
        String minecraftName;
        String passwordHash;
        Account(String login, String minecraftName, String passwordHash) {
            this.login = login; this.minecraftName = minecraftName; this.passwordHash = passwordHash;
        }
    }
}
