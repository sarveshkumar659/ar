# Crease & Crowd — Android Match-Day Cricket

A native Android 3D cricket match-day game built with Kotlin, Jetpack Compose, OpenGL ES 2.0, Android `AudioTrack`, and Jetpack DataStore.

## Features
- **10 Selectable IPL Franchises**: MI, CSK, RCB, KKR, SRH, RR, GT, DC, PBKS, and LSG, each with custom squad colors, captain portraits, batting lineups, Impact Player substitutions, and bowling attacks.
- **Real-Time 3D Floodlit Stadium**: OpenGL ES stadium featuring concentric mowed outfield, 22-yard clay pitch, team-synced LED perimeter boards and Jumbotrons, animated spectators, articulated bowler/batter/fielders, stump scatter physics, sparks, and boundary fireworks.
- **Live Batting Timing Meter & Controls**: 60fps Canvas timing track with sweet-spot/good zones, directional aim (`Pull`, `Straight`, `Drive`), shot elevation (`Ground`, `Loft`), `Hit 4`/`Hit 6` & tap-to-swing controls, `Auto Bat` mode, and 3 camera presets (`Broadcast`, `Aerial 3D`, `Stump Cam`).
- **Procedural Stadium Audio**: Synthesized ambient crowd swell, bat-on-ball impact, pitch bounce, stump timber clacks, and boundary cheers/horns via `AudioTrack`.
- **Saved High-Score Board**: Persistent on-device honors board via Jetpack DataStore with format filters (`All`, `2`, `5`, `20` overs).
