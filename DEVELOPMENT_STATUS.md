# Development status

This archive is a first-pass Fabric client mod source project, not a finished production release.

## Implemented in this source drop
- Seven-tab native Minecraft screen.
- Twitch IRC WebSocket connection using a user-provided chat OAuth token.
- Giveaway keyword collection, timer, and winner draw.
- Blackjack deck, hand scoring, bust/stand settlement, Twitch `!hit` and `!stand`.
- Bet presets and custom K/M/B amount parsing.
- Configurable Minecraft chat auction regex.
- Client-local podium block placement/restoration and particle burst on leader changes.
- JSON settings file and GitHub Actions build workflow.

## Still needs in-game verification / next iteration
- Confirm the default Donut SMP auction chat regex against real chat lines.
- Add a full in-world rotating player-skin model above the podium.
- Add the visible in-game HUD rendering and make all theme palettes skin the UI.
- Populate Overview with actual session event history.
- Add payment integration only if the server/plugin exposes a permitted data source.
- Validate all GUI layout sizes and Fabric 26.1.2 API signatures with a real Gradle build.

## Safety / account notes
- Do not commit `.minecraft/config/custom-gamble.json`; it can contain a Twitch OAuth token.
- Revoke the Twitch token if it is accidentally shared.
- This client mod does not transfer in-game currency or automate `/pay`.
