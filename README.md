# RPG Auth

Minecraft Forge 1.18.2 / Forge 40.3.12 / Java 17.

This module is responsible for RPG account registration and authentication.
The Minecraft profile name is read from the authenticated server-side player profile;
players do not choose or edit that name in the RPG registration form.

## Security decisions
- One authenticated Minecraft UUID may own one RPG account.
- Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes, never as plaintext.
- Registration and password verification must run on the logical server.
- Do not trust a client-supplied UUID or player name.
- A public server must use secure Minecraft account authentication. Offline mode does
  not prove ownership of a Minecraft UUID and is unsafe as the identity boundary.

## Current status
Initial project skeleton and password-hashing utility. The registration/login screens,
persistent account repository, session gate, rate limiting, and integration with
rpg-api/rpg-core are not implemented yet. Do not treat this build as a playable
registration system.
