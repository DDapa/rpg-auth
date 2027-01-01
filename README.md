# RPG Auth

Minecraft Forge 1.18.2 / Forge 40.3.12 / Java 17.

This module handles RPG account registration, login and password storage.

## Admin password reset

Server operators with permission level 2 can change an existing player's RPG password:

```
/rpg password set <player> <new_password>
```

The player may be offline. Passwords must contain at least 8 characters and are stored as salted PBKDF2-HMAC-SHA256 hashes.

**Security note:** Minecraft command arguments may be written to server logs and console history. Do not use this command with a password that is also used anywhere else. A future private admin interface should replace plaintext command arguments.

## Account storage

Account data is stored in `config/rpg-auth/accounts.json`. The text report at `config/rpg-auth/accounts.txt` contains password hashes, not plaintext passwords.
