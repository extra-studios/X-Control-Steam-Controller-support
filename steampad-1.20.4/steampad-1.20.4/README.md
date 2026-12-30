# SteamPad

Steam Controller support for Minecraft Java 1.20.4 (Fabric), with a console-style layout.

## Controls

| Controller | In game | In menus |
|---|---|---|
| Left stick | Move (analogue) | Move cursor |
| Right stick | Look | Scroll |
| A | Jump (double-tap to fly in Creative) | Click / drag |
| B | Sneak toggle (hold when flying, swimming, riding) | Back |
| X | Inventory / crafting | Right click (split stack) |
| Y | Inventory | Quick move |
| LT / RT | Use, place / Attack, mine | |
| LB / RB | Previous / next hotbar slot | |
| Left stick click | Sprint | |
| Right stick click | Sneak / fly down (hold) | |
| D-pad up / down | Change view / drop item | |
| D-pad left / right | Emote (see below) / chat | |
| Start / Back | Pause / player list (hold) | Start closes |

## Setup

1. Install Fabric Loader for 1.20.4 and put the jar in your `mods` folder. Fabric API is not needed.
2. In Steam, choose **Games > Add a Non-Steam Game** and add your launcher.
3. In that entry's controller settings, pick the **Gamepad** template (not "Keyboard and Mouse").
4. Optional: set the right trackpad to **Mouse** for aiming, and bind the rear buttons.
5. Start the launcher from Steam, then start the game.

Settings are in `config/steampad.properties`.

Controller buttons are separate from your keyboard controls. The mod does not change your key bindings or other mods' bindings.

Minecraft Java has no emotes. To use D-pad left, add `emoteKey=<binding id>` to the settings file, using the id of an emote mod's key binding.
For example, `emoteKey=key.swapHands` makes it swap off-hand. Look in `options.txt` for ids (the text after `key_`).

## Building

Push to GitHub and download the jar from the **Actions** tab, or run `gradle build` with JDK 17 and Gradle 8.8.
The jar is written to `build/libs/` (use the one without `-sources`).
