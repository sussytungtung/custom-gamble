# Custom Gamble — Fabric Minecraft 26.x

A client-side Minecraft Java mod project with separate Fabric build targets for the currently listed 26.x releases.

## Version targets

GitHub Actions builds separate artifacts for:
- Minecraft 26.1.2
- Minecraft 26.2
- Minecraft 26.3
- Minecraft 26.4.1

Each version has its own Minecraft, Fabric Loader, and Fabric API dependency set. This is intentionally **not one universal JAR**. As new 26.x releases appear, add a matching entry to `.github/workflows/build.yml` after checking Fabric's version selector at https://fabricmc.net/develop/.

## Included sections

- **Overview** — dashboard entry point and session summary placeholder.
- **Giveaways** — Twitch IRC connection, keyword entries, countdown, and random winner selection.
- **Blackjack** — Twitch player `!hit` / `!stand`, dealer controls, 2M/4M/6M/8M presets, and custom amounts.
- **HUD** — toggles for local giveaway, timer, winner, and session chips (HUD rendering is a follow-up implementation task).
- **Tools** — configurable parser for Minecraft auction chat, client-only podium blocks, and lead-change particle burst.
- **Themes** — ten selectable theme presets (theme persistence is wired; full palette styling is a follow-up task).
- **Settings** — local JSON config and Twitch connection settings.

## Important limitations

1. This is a **client-only mod**. The auction podium is local-only: only you see the locally rendered blocks/effects. It does not place server-authoritative blocks or affect other Donut SMP players.
2. The auction parser needs to match Donut SMP's actual auction chat wording. The regex is configurable in Tools and expects named groups `name`, `amount`, and optional `unit` (`k`, `m`, or `b`). If you paste a few real auction chat examples, the parser can be tuned.
3. Twitch requires an OAuth token for the account that connects to chat. Use a token with chat-read permission. The token is saved to `.minecraft/config/custom-gamble.json` in plain text; do not share that file or commit it to GitHub. A later version should use OS credential storage or a token prompt that doesn't persist.
4. Blackjack and giveaway amounts are tracked by the mod only. This mod does **not** issue `/pay`, move Donut SMP money, or verify balances.
5. The local podium currently places a small blackstone/amethyst plinth in replaceable space and emits particles when the leader changes. It does not yet render a full spinning player model or skin on the podium. That renderer should be added after confirming the exact 26.1.2 rendering pipeline in a live test client.

## Requirements

- JDK 25
- Gradle 9.4
- Fabric Loader 0.18.4 or newer
- Fabric API 0.155.5+26.1.2 or newer

## Build

From the project root:

```bash
gradle build
```

The output JAR will be in `build/libs/`.

## GitHub Actions

A workflow is included at `.github/workflows/build.yml`. Push the project to a GitHub repository and the workflow will compile it on each push.

## Open the mod

In Minecraft, press **Right Shift** to open Custom Gamble.
