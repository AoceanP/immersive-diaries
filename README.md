# Immersive Diaries

Achievement Diaries take a long time, and finishing one deserves a moment. Immersive Diaries gives every finished task and every finished tier a burst of light in that region's own style. Everything is drawn on your client only: nobody else sees it, and nothing changes how the game plays.

## What you'll see

![Each region's style at the Hard tier](docs/regions.png)
![Easy to Elite, and the reward handed over](docs/tiers-and-reward.png)

*These previews are drawn outside the game with the plugin's own particle and pop code, on a simple stand-in scene. The reward is shown as an icon; in the game it's the real 3D item flying from the person who hands it over.*


- **Task sparkle:** finish a diary task and a small glow in the region's colour sparkles around you, with a pop such as "Varrock easy task done".
- **Tier ceremony:** finish every task in a tier and a big glow swells around you, a ring spreads across the ground, and the region's particles burst out, with "Varrock Easy Diary complete!" rising over you. Harder tiers get a bigger ceremony: Easy is the smallest and Elite the biggest.
- **Your reward arrives:** when you claim your diary reward (Varrock armour, Explorer's ring, Karamja gloves and the rest), it flies from the person handing it over into your hands, with that region's particles and a pop. Rewards you take out of the bank don't fly.

## Each region's style

| Region | Look |
|---|---|
| Desert | Sandy gold, swirling dust and sun embers |
| Fremennik | Icy blue, drifting snow-like motes and droplets |
| Morytania | Ghostly green, smoke and magic |
| Wilderness | Fiery orange, embers and smoke |
| Kourend & Kebos | Crimson, glints and embers |
| Karamja, Kandarin, Western Provinces, Lumbridge & Draynor | Leafy green, leaves tossed up and drifting down |
| Ardougne | Royal purple, glints and magic |
| Falador | White, soft light and glints |
| Varrock and anywhere new | Gold, glints and sparks |

## How it works

The game posts a chat message whenever you finish a diary task ("You have completed an easy task in the Varrock area") or a whole tier ("You have completed all of the easy tasks in the Varrock area"). Immersive Diaries reads that message to know the tier and the region, and plays the matching effect where you stand.

## Sidebar panel

- **Effect size slider:** make every effect smaller or bigger, from 25% to 300%.
- **Preview a region:** plays a tier ceremony where you stand, a different region each click, so you can see every style without finishing a diary.
- **Report bug** and **Suggest:** open a new GitHub issue. Bug reports come with the plugin version and a couple of questions filled in.

## Settings

- **Tier ceremony** (on)
- **Task sparkle** (on)
- **Ground rings** (on): turn off to hide the ring on the ground
- **Sidebar panel** (on)
- **Effect size:** 25% to 300% (100% by default), also a slider in the sidebar panel
- **Scale with the tier** (on)
- **Reward arrives** (on)

## Fair play

Immersive Diaries only reacts to the game's own diary chat messages and the reward arriving in your inventory. It doesn't tell you how to do tasks, doesn't change your character, other players or NPCs, and doesn't automate anything.

## Feedback

Use the **Report bug** or **Suggest** buttons in the panel, or open an issue on GitHub.
