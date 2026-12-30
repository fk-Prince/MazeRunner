<p align="center">
  <img src="docs/banner.png" alt="Maze Runner" width="100%">
</p>

<p align="center">
  A top-down pixel adventure about escaping a huge, dark maze.<br>
  Made with plain Java and Swing. No game engine.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-22%2B-c99e51?style=for-the-badge" alt="Java 22 or newer">
  <img src="https://img.shields.io/badge/Map-100%20x%20100-4b4b4b?style=for-the-badge" alt="Map size 100 by 100">
  <img src="https://img.shields.io/badge/Difficulty-Easy%20%7C%20Medium%20%7C%20Hard-24528a?style=for-the-badge" alt="Easy, Medium and Hard">
</p>

<p align="center">
  <img src="docs/gameplay.gif" alt="Fighting monsters in the maze" width="720">
</p>

## The story

You wake up on cold stone with no memory and a strange mark on your hand. An old prisoner tells you the only way out is a sealed door. Three guardians carry the pieces of its key, and someone called the Architect is waiting behind it.

Every piece you win gives back a memory. Not all of them are good.

## What you can do

- **Explore** a 100 x 100 maze with only a circle of light around you
- **Fight** wizards, bats, three guardians and a final boss
- **Loot** 34 chests for potions, swords, armor, a lantern and speed boots
- **Set up your bar** with 8 item slots, and choose the key for each one
- **Talk** to the people you meet, and decide who to help
- **Trade** your coins with merchants
- **Rest** at campfires to heal and save your game

## Screenshots

| Meet the old prisoner | Manage your bag |
|:---:|:---:|
| <img src="docs/dialogue.png" alt="Talking to the old prisoner"> | <img src="docs/bag.png" alt="The bag, equipment and item bar"> |
| **Face the Architect** | **Spend your coins** |
| <img src="docs/boss.png" alt="The boss fight"> | <img src="docs/shop.png" alt="The merchant's shop"> |

## Controls

| Key | Action |
|:---:|---|
| Arrow keys | Move |
| `Space` | Attack |
| `E` | Talk, open, rest, pick up |
| `I` | Open the bag |
| `1` to `8` | Use the item in that slot |
| `Esc` | Pause |

Attack, talk, bag and all 8 slot keys can be changed in **Settings > Controls**. To put an item in a slot, open the bag, select the item and press the slot's key.

## Play the game

1. Install [Java 22 or newer](https://www.oracle.com/java/technologies/downloads/).
2. Download [**MazeRunner.jar**](https://github.com/fk-Prince/mazerunner/raw/main/out/artifacts/MazeRunner_jar/MazeRunner.jar).
3. Double-click it, or run it from a terminal:

```bash
java -jar MazeRunner.jar
```

## Run from source

You need JDK 22 or newer.

```bash
git clone https://github.com/fk-Prince/mazerunner.git
cd mazerunner
javac -encoding UTF-8 -d target/classes -sourcepath src/main/java src/main/java/Game/Main.java
```

Then start the game.

Windows:

```bash
java -cp "target/classes;src/main/resources" Game.Main
```

macOS and Linux:

```bash
java -cp "target/classes:src/main/resources" Game.Main
```

## Credits

| | |
|---|---|
| **Developer** | Prince |
| **Character design** | Jake |
