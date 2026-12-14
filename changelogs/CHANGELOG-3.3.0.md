## Changes
- Added the ability to open the Wardrobe UI for any supported entity via the equip command, when executing the command with only the entity target
- Now supports Mannequins and other "Avatar" entities in 1.21.11, most easily accessed via the equip command
- Overhauled and Fixed Flashback support for Fabric
  - Replay playback and rewinding should now reliably use the correct Styles that were equipped at any moment during a recording
  - Added BounceStyles Keyframes - Allowing overriding styles for entities in a scene
    - Added Override action to Player context menu that allows editing and overriding Styles for a player at the current frame in a replay
- Made the 'name' field in Style jsons redundant (This field can safely be kept or removed in existing json files, either way it will have no impact anymore)

## Fixes
- Fixed Styles not equipping properly when defined using a name different to the file name in the 'name' field of the json
- Fixed Category, Presets, and Clear buttons in the Wardrobe UI not rendering properly in 1.21.1

## Known Issues
- First frame of a Flashback replay does not show any equipped Styles. Any frames after the first work fine.