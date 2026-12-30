package Adventure;

import Game.Game;

import java.awt.*;

public class Loot {

    public final Game game;
    public int id, count, x, y;
    public int size;

    public Loot(Game game, int id, int count, int x, int y) {
        this.game = game;
        this.id = id;
        this.count = count;
        this.x = x;
        this.y = y;
        size = game.size / 2;
    }

    public void draw(Graphics2D g2d) {
        int lift = (int) (Math.sin((game.adventure.tick + x) * 0.08) * size / 12);
        g2d.setColor(new Color(0, 0, 0, 90));
        g2d.fillOval(x + size / 6, y + size - size / 8, size * 2 / 3, size / 5);
        if (id < 100 && Item.RARITY[id] > 0) {
            Color color = Item.rarityColor(Item.RARITY[id]);
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 70));
            g2d.fillOval(x - size / 8, y - size / 8 + lift, size + size / 4, size + size / 4);
        }
        g2d.drawImage(game.adventure.sprites.loot(id), x, y + lift, size, size, null);
    }
}
