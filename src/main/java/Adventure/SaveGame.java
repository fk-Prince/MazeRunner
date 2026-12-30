package Adventure;

import Game.Game;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Properties;
import java.util.TreeSet;
import java.util.zip.CRC32;

public class SaveGame {

    public final Game game;
    public String folder = System.getProperty("user.home") + "/.mazerunner";

    public SaveGame(Game game) {
        this.game = game;
    }

    public boolean exists() {
        return new File(folder, "adventure.save").isFile();
    }

    public boolean save() {
        Adventure adventure = game.adventure;
        Hero hero = adventure.hero;
        if (hero.health <= 0) return false;

        try {
            Properties data = new Properties();
            data.setProperty("difficulty", "" + adventure.difficulty);
            data.setProperty("size", "" + game.size);
            data.setProperty("hero", hero.x + "," + hero.y + "," + hero.health + "," + hero.baseHealth + ","
                    + hero.coins + "," + hero.keys + "," + hero.direction);

            StringBuilder bag = new StringBuilder();
            for (int i = 0; i < 12; i++) {
                Item item = adventure.inventory.slots[i];
                bag.append(i == 0 ? "" : ",").append(item == null ? "-1,0" : item.id + "," + item.count);
            }
            data.setProperty("bag", bag.toString());

            StringBuilder equipment = new StringBuilder();
            for (int i = 0; i < 3; i++) {
                Item item = adventure.inventory.equipment[i];
                equipment.append(i == 0 ? "" : ",").append(item == null ? -1 : item.id);
            }
            data.setProperty("equipment", equipment.toString());

            StringBuilder hotbar = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                hotbar.append(i == 0 ? "" : ",").append(adventure.inventory.hotbar[i]);
            }
            data.setProperty("hotbar", hotbar.toString());

            boolean[] chests = new boolean[chestCount()];
            for (Prop prop : adventure.map.props) {
                if (prop.type == 6 || prop.type == 7) chests[prop.index] = prop.opened;
            }
            data.setProperty("chests", writeFlags(chests));
            data.setProperty("story", writeFlags(new boolean[]{adventure.doorOpen, adventure.metPrisoner,
                    adventure.helpedPrisoner, adventure.bossDead}));
            data.setProperty("guardians", writeFlags(adventure.guardianDead));
            data.setProperty("keyPieces", "" + adventure.keyPieces);

            StringBuilder loots = new StringBuilder();
            for (Loot loot : adventure.loots) {
                int x = Math.max(0, Math.min(loot.x, adventure.map.maxColumn * game.size - 1));
                int y = Math.max(0, Math.min(loot.y, adventure.map.maxRow * game.size - 1));
                loots.append(loots.length() == 0 ? "" : ";").append(loot.id + "," + loot.count + "," + x + "," + y);
            }
            data.setProperty("loots", loots.toString());

            byte[] explored = new byte[(adventure.map.maxColumn * adventure.map.maxRow + 7) / 8];
            for (int i = 0; i < adventure.map.maxColumn * adventure.map.maxRow; i++) {
                if (adventure.map.explored[i % adventure.map.maxColumn][i / adventure.map.maxColumn]) explored[i / 8] |= (byte) (1 << i % 8);
            }
            data.setProperty("explored", Base64.getEncoder().encodeToString(explored));
            data.setProperty("check", checksum(data));

            Files.createDirectories(new File(folder).toPath());
            File temp = new File(folder, "adventure.save.tmp");
            try (FileOutputStream out = new FileOutputStream(temp)) {
                data.store(out, null);
            }
            Files.move(temp.toPath(), new File(folder, "adventure.save").toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean load() {
        if (!exists()) return false;

        Adventure adventure = game.adventure;
        try {
            Properties data = new Properties();
            try (FileInputStream in = new FileInputStream(new File(folder, "adventure.save"))) {
                data.load(in);
            }
            check(checksum(data).equals(data.getProperty("check")));

            int difficulty = readNumbers(data, "difficulty", 1)[0];
            check(difficulty >= 1 && difficulty <= 3);
            int savedSize = readNumbers(data, "size", 1)[0];
            check(savedSize >= 10 && savedSize <= 1000);

            int[] bag = readNumbers(data, "bag", 24);
            for (int i = 0; i < 12; i++) {
                int id = bag[i * 2];
                int count = bag[i * 2 + 1];
                check(id == -1 && count == 0 || id >= 0 && id < Item.NAMES.length && count >= 1
                        && count <= adventure.inventory.maxStack(id));
            }
            int[] equipment = readNumbers(data, "equipment", 3);
            for (int i = 0; i < 3; i++) {
                check(equipment[i] == -1 || equipment[i] >= 0 && equipment[i] < Item.NAMES.length
                        && Item.TYPES[equipment[i]] == i + 1);
            }
            int[] hotbar = readNumbers(data, "hotbar", 8);
            for (int i = 0; i < 8; i++) {
                check(hotbar[i] >= -1 && hotbar[i] < Item.NAMES.length);
                for (int j = 0; j < i; j++) {
                    check(hotbar[i] == -1 || hotbar[i] != hotbar[j]);
                }
            }

            boolean[] chests = readFlags(data, "chests", chestCount());
            boolean[] story = readFlags(data, "story", 4);
            boolean[] guardians = readFlags(data, "guardians", 3);
            int keyPieces = readNumbers(data, "keyPieces", 1)[0];
            check(keyPieces >= 0 && keyPieces <= 3);
            byte[] explored = Base64.getDecoder().decode(data.getProperty("explored", ""));
            check(explored.length == (adventure.map.maxColumn * adventure.map.maxRow + 7) / 8);

            int[] hero = readNumbers(data, "hero", 7);
            int bonus = equipment[1] == 5 ? 2 : equipment[1] == 4 ? 1 : 0;
            check(hero[3] >= 1 && hero[3] <= 99 && hero[2] >= 1 && hero[2] <= hero[3] + bonus);
            check(hero[4] >= 0 && hero[5] >= 0 && hero[6] >= 0 && hero[6] <= 3);
            check(insideMap(hero[0], hero[1], savedSize));
            if (savedSize != game.size) {
                int savedCharacter = (int) ((savedSize * 0.8) - 5);
                int column = (hero[0] + savedCharacter / 2) / savedSize;
                int row = (hero[1] + savedCharacter / 2) / savedSize;
                hero[0] = column * game.size + (game.size - game.characterSize) / 2;
                hero[1] = row * game.size + (game.size - game.characterSize) / 2;
            }
            check(standingFree(hero[0], hero[1], story[0]));

            ArrayList<Loot> loots = new ArrayList<>();
            String text = data.getProperty("loots");
            check(text != null);
            for (String part : text.isEmpty() ? new String[0] : text.split(";", -1)) {
                int[] loot = numbers(part, 4);
                check(loot[0] >= 0 && loot[0] < Item.NAMES.length || loot[0] >= 100 && loot[0] <= 102);
                check(loot[1] >= 1 && insideMap(loot[2], loot[3], savedSize));
                loots.add(new Loot(game, loot[0], loot[1], loot[2] * game.size / savedSize,
                        loot[3] * game.size / savedSize));
            }

            adventure.difficulty = difficulty;
            adventure.reset();

            for (int i = 0; i < 12; i++) {
                adventure.inventory.slots[i] = bag[i * 2] == -1 ? null : new Item(bag[i * 2], bag[i * 2 + 1]);
            }
            for (int i = 0; i < 3; i++) {
                adventure.inventory.equipment[i] = equipment[i] == -1 ? null : new Item(equipment[i], 1);
            }
            for (int i = 0; i < 8; i++) {
                adventure.inventory.hotbar[i] = hotbar[i];
            }

            adventure.hero.x = hero[0];
            adventure.hero.y = hero[1];
            adventure.hero.health = hero[2];
            adventure.hero.baseHealth = hero[3];
            adventure.hero.coins = hero[4];
            adventure.hero.keys = hero[5];
            adventure.hero.direction = hero[6];

            adventure.doorOpen = story[0];
            adventure.metPrisoner = story[1];
            adventure.helpedPrisoner = story[2];
            adventure.bossDead = story[3];
            adventure.bossMet = false;
            adventure.keyPieces = keyPieces;
            for (Prop prop : adventure.map.props) {
                if (prop.type == 6 || prop.type == 7) prop.opened = chests[prop.index];
                if (prop.type == 5) prop.opened = story[0];
            }
            for (int i = 0; i < 3; i++) {
                adventure.guardianDead[i] = guardians[i];
            }
            for (int i = adventure.enemies.size() - 1; i >= 0; i--) {
                Enemy enemy = adventure.enemies.get(i);
                if (enemy.type == 13 && guardians[enemy.index] || enemy.type == 14 && story[3]) adventure.enemies.remove(i);
            }
            adventure.loots.clear();
            adventure.loots.addAll(loots);
            for (int i = 0; i < adventure.map.maxColumn * adventure.map.maxRow; i++) {
                adventure.map.explored[i % adventure.map.maxColumn][i / adventure.map.maxColumn] = (explored[i / 8] >> i % 8 & 1) == 1;
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private int chestCount() {
        int total = 0;
        for (Prop prop : game.adventure.map.props) {
            if (prop.type == 6 || prop.type == 7) total++;
        }
        return total;
    }

    private boolean insideMap(int x, int y, int tileSize) {
        return x >= 0 && y >= 0 && x < game.adventure.map.maxColumn * tileSize && y < game.adventure.map.maxRow * tileSize;
    }

    private boolean standingFree(int x, int y, boolean doorOpen) {
        boolean oldDoor = game.adventure.doorOpen;
        int inset = game.characterSize / 8;
        try {
            game.adventure.doorOpen = doorOpen;
            return !game.adventure.map.collision(x + inset, y + inset, game.characterSize - inset * 2, game.characterSize - inset * 2);
        } finally {
            game.adventure.doorOpen = oldDoor;
        }
    }

    private String checksum(Properties data) {
        CRC32 crc = new CRC32();
        for (String key : new TreeSet<>(data.stringPropertyNames())) {
            if (!key.equals("check")) crc.update((key + "=" + data.getProperty(key) + "\n").getBytes());
        }
        return Long.toHexString(crc.getValue());
    }

    private void check(boolean valid) throws IOException {
        if (!valid) throw new IOException("BROKEN SAVE FILE");
    }

    private int[] readNumbers(Properties data, String key, int length) throws IOException {
        check(data.getProperty(key) != null);
        return numbers(data.getProperty(key), length);
    }

    private int[] numbers(String text, int length) throws IOException {
        String[] parts = text.split(",", -1);
        check(parts.length == length);
        int[] values = new int[length];
        for (int i = 0; i < length; i++) {
            values[i] = Integer.parseInt(parts[i]);
        }
        return values;
    }

    private boolean[] readFlags(Properties data, String key, int length) throws IOException {
        String text = data.getProperty(key);
        check(text != null && text.length() == length);
        boolean[] flags = new boolean[length];
        for (int i = 0; i < length; i++) {
            check(text.charAt(i) == '0' || text.charAt(i) == '1');
            flags[i] = text.charAt(i) == '1';
        }
        return flags;
    }

    private String writeFlags(boolean[] flags) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < flags.length; i++) {
            text.append(flags[i] ? '1' : '0');
        }
        return text.toString();
    }
}
