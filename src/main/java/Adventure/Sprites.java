package Adventure;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class Sprites {
    public BufferedImage chest, chestLocked, chestOpen, fire1, fire2, heart, heartEmpty, coin, key, piece, door, fireball, prisoner, merchant;
    public BufferedImage[] items = new BufferedImage[9];
    public BufferedImage[] wizard, guardian, boss;
    public BufferedImage[] bat = new BufferedImage[2];

    public Sprites() {
        loadImage();
    }

    private void loadImage() {
        chest = load("Adventure/chest");
        chestLocked = load("Adventure/chestLocked");
        chestOpen = load("Adventure/chestOpen");
        fire1 = load("Adventure/fire1");
        fire2 = load("Adventure/fire2");
        heart = load("Adventure/heart");
        heartEmpty = load("Adventure/heartEmpty");
        coin = load("Adventure/coin");
        key = load("Adventure/key");
        piece = load("Adventure/piece");
        door = load("Adventure/door");
        fireball = load("Adventure/fireball");
        prisoner = load("Adventure/prisoner");
        merchant = load("Adventure/merchant");
        for (int i = 0; i < items.length; i++) {
            items[i] = load("Adventure/item" + i);
        }
        wizard = loadDirections("Npc/npc", "1");
        guardian = loadDirections("Adventure/guardian_", "");
        boss = loadDirections("Adventure/boss_", "");
        bat[0] = load("Npc/npcbat1");
        bat[1] = load("Npc/npcbat2");
    }

    private BufferedImage[] loadDirections(String start, String end) {
        return new BufferedImage[]{load(start + "up" + end), load(start + "down" + end), load(start + "left" + end), load(start + "right" + end)};
    }

    private BufferedImage load(String name) {
        try {
            return ImageIO.read(getClass().getResourceAsStream("/Image/" + name + ".png"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BufferedImage loot(int id) {
        if (id == 100) {
            return coin;
        } else if (id == 101) {
            return heart;
        } else if (id == 102) {
            return key;
        }
        return items[id];
    }
}
