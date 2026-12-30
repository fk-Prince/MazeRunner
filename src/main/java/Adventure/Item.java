package Adventure;

import java.awt.*;

public class Item {

    public static final String[] NAMES = {"POTION", "RUSTY SWORD", "KNIGHT'S SWORD", "DAWNBLADE", "LEATHER ARMOR",
            "IRON ARMOR", "LANTERN", "SWIFT BOOTS", "HEART CRYSTAL"};
    public static final String[] DESCRIPTIONS = {"HEALS 2 HEARTS", "OLD BUT SHARP. DAMAGE 1", "A FINE BLADE. DAMAGE 2",
            "IT GLOWS LIKE MORNING. DAMAGE 3", "ADDS 1 HEART WHILE WORN", "ADDS 2 HEARTS WHILE WORN",
            "LIGHTS UP MORE OF THE MAZE", "YOU WALK FASTER", "ADDS 1 HEART FOREVER"};
    public static final int[] TYPES = {0, 1, 1, 1, 2, 2, 3, 3, 0};
    public static final int[] RARITY = {0, 0, 1, 2, 0, 1, 1, 1, 2};

    public int id, count;

    public Item(int id, int count) {
        this.id = id;
        this.count = count;
    }

    public static Color rarityColor(int rarity) {
        return rarity == 2 ? new Color(255, 196, 64) : rarity == 1 ? new Color(96, 165, 250) : new Color(190, 196, 206);
    }
}
