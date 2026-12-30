package Adventure;

import Game.Game;

import java.awt.*;

public class Fireball {
    private final Game game;
    private final double speedX, speedY;
    private int counter = 0;

    public double x, y;
    public int size;
    public boolean dead;

    public Fireball(Game game, double x, double y, double speedX, double speedY) {
        this.game = game;
        this.size = game.size / 3;
        this.x = x - size / 2.0;
        this.y = y - size / 2.0;
        this.speedX = speedX;
        this.speedY = speedY;
    }

    public void update() {
        if (dead) {
            return;
        }
        x += speedX;
        y += speedY;
        counter++;

        int side = size / 4;
        Rectangle rect = new Rectangle((int) x + side, (int) y + side, size - side * 2, size - side * 2);
        int centerX = (int) (x + size / 2.0);
        int centerY = (int) (y + size / 2.0);
        if (counter > 360 || game.adventure.map.collision(rect.x, rect.y, rect.width, rect.height)
                || game.adventure.map.safe(centerX, centerY)) {
            dead = true;
            return;
        }

        Hero hero = game.adventure.hero;
        if (rect.intersects(hero.hitRect())) {
            dead = true;
            if (!game.adventure.map.safe(hero.centerX(), hero.centerY())) {
                hero.hurt(1, (int) (centerX - speedX * 4), (int) (centerY - speedY * 4));
            }
        }
    }

    public void draw(Graphics2D g2d) {
        int glow = counter / 6 % 2 == 0 ? size / 6 : size / 3;
        g2d.setColor(new Color(255, 140, 40, 70));
        g2d.fillOval((int) x - glow, (int) y - glow, size + glow * 2, size + glow * 2);
        g2d.drawImage(game.adventure.sprites.fireball, (int) x, (int) y, size, size, null);
    }
}
