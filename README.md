# Building Wand

Independent Minecraft mod that extracts the useful construction-wand behavior from HBM's Nuclear Tech Mod:

- Right-click one block, then another block to fill the enclosed rectangular area.
- Sneak + right-click a block to copy that block state for filling.
- Sneak + right-click air to clear the saved position and selected block.
- Right-click while holding the wand in the air to clear the saved position and selected block.
- Saved positions and block states are stored on the item stack.
- Maximum fill volume is capped at 32,768 blocks.

The implementation is standalone and does not require HBM's Nuclear Tech Mod.

## Loader layout

- `versions/1.20.1/forge`
- `versions/1.20.1/fabric`
- `versions/1.19.2/forge`
- `versions/1.19.2/fabric`
- `versions/1.16.2/forge`
- `versions/1.12.2/forge`

## Controls

| Action | Result |
|---|---|
| Right-click block | Set first corner / fill using second corner |
| Sneak + right-click block | Save block state |
| Sneak + right-click air | Clear saved position and selected block |
| Sneak + right-click air while no block is targeted | Clear selection |

## Source attribution

Behavior is based on HBM's `ItemWand` (`com.hbm.items.tool.ItemWand`) from
[Hbm-s-Nuclear-Tech-GIT](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT).
HBM is LGPL-3.0; preserve attribution and license notices in derived versions.

## Build status

The repository contains source projects for all requested Minecraft and loader variants.
At the time of this handoff, JAR compilation could not complete because this environment
could not resolve `maven.fabricmc.net`, `maven.minecraftforge.net`, and Gradle plugin hosts.
No JAR should be considered compiled or tested until the project is built with working
network/DNS access.

The attached pixel-art texture is not a file in this workspace. The modern projects contain
a temporary generated placeholder at `assets/building_wand/textures/item/building_wand.png`;
replace it with the separate final PNG before release.
