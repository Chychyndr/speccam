# Third-party notices

## MinecraftFreecam/Freecam

- Project: `MinecraftFreecam/Freecam`
- Source: https://github.com/MinecraftFreecam/Freecam
- License: MIT
- Reference revision inspected: `1efdae9506b35da17d705876045b33fdc0aec9d0`

SpecCam uses ideas and small adapted implementation patterns from Freecam for:

- switching and restoring `Minecraft` camera entities;
- preserving and restoring camera perspective;
- replacing local keyboard input while the alternate camera is active;
- preventing attacks and interactions;
- hiding first-person hand rendering;
- clearing camera state on disconnect;
- immediately synchronizing camera eye height when its entity changes.

SpecCam does not include Freecam's additional camera entity, movement system, configuration UI, saved camera positions, rendering options, or multi-loader build system.

The original MIT license text and copyright notice are reproduced in `licenses/FREECAM-LICENSE.txt`.

