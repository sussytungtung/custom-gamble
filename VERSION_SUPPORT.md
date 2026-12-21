# Minecraft 26.x version support

This repository is configured to attempt separate builds for these release lines:

| Minecraft | Fabric Loader minimum | Fabric API |
|---|---:|---|
| 26.1.2 | 0.18.4 | 0.155.5+26.1.2 |
| 26.2 | 0.18.4 | 0.161.2+26.2 |
| 26.3 | 0.19.3 | 0.170.0+26.3 |
| 26.4.1 | 0.20.1 | 0.170.0+26.4.1 |

The versions are based on the Fabric development/version listings checked on 2026-12-21:
- https://fabricmc.net/develop/
- https://modrinth.com/mod/fabric-api/versions/

Each target produces a distinct JAR. The project is not claiming support for every future 26.x release automatically; add a new matrix entry when Fabric publishes compatible dependencies.

**Verification status:** workflow configuration and dependency coordinates are prepared, but a successful GitHub Actions run is still required to confirm source compatibility for each target. Minecraft/Fabric API changes can require code patches between releases.
