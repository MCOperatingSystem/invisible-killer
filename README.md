# Invisible Killer

Kill someone while you're invisible and nobody is told.

Server-side Fabric mod: it goes on the server only, players join with a normal game.

Minecraft 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4. Requires Fabric API.

When a player or mob with the Invisibility effect kills a player:

- there's no death message in chat, for anyone
- the victim's death screen says "You died!" and nothing else
- other mods that ask how the player died only get "Steve died"
- the server console still logs who did it

It also counts for arrows and other projectiles, and for falling, burning or drowning while fighting
someone invisible. The killer has to have the effect at the moment the player dies.

## Building

`./gradlew build` builds a jar for every Minecraft version into `versions/<mc>/build/libs` (JDK 25).
`./smoketest.sh 26.3 1.21.11` starts a real server for each version and checks the mod in it.
Every merge to `main` publishes a release with all jars and `builds.json`.

## License

GPL-3.0-or-later
