package Adventure;

import Game.Game;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class Hero {
    private final Game game;
    private final int swing = 14;
    private final ArrayList<Enemy> struck;

    public int x, y, health, baseHealth, coins, keys, direction, attackCounter, cooldown, hurtCounter, walking;
    private int knockCounter;
    private double knockX, knockY;
    private boolean moving;

    public Hero(Game game) {
        this.game = game;
        struck = new ArrayList<>();
        direction = 1;
    }

    public void reset(int x, int y) {
        this.x = x;
        this.y = y;
        baseHealth = game.adventure.difficulty == 1 ? 5 : game.adventure.difficulty == 2 ? 4 : 3;
        health = baseHealth;
        coins = 0;
        keys = 0;
        direction = 1;
        attackCounter = 0;
        cooldown = 0;
        hurtCounter = 0;
        walking = 0;
        knockCounter = 0;
        moving = false;
        struck.clear();
    }

    public int maxHealth() {
        Item armor = game.adventure.inventory.equipment[1];
        if (armor == null) {
            return baseHealth;
        }
        return baseHealth + (armor.id == 5 ? 2 : 1);
    }

    public int damage() {
        Item weapon = game.adventure.inventory.equipment[0];
        if (weapon == null) {
            return 1;
        }
        return weapon.id == 3 ? 3 : weapon.id == 2 ? 2 : 1;
    }

    public int centerX() {
        return x + game.characterSize / 2;
    }

    public int centerY() {
        return y + game.characterSize / 2;
    }

    public Rectangle hitRect() {
        int side = game.characterSize / 8;
        return new Rectangle(x + side, y + side, game.characterSize - side * 2, game.characterSize - side * 2);
    }

    public void update() {
        if (hurtCounter > 0) hurtCounter--;
        if (cooldown > 0) cooldown--;

        moving = false;
        if (knockCounter > 0) {
            knockCounter--;
            move((int) Math.round(knockX), 0);
            move(0, (int) Math.round(knockY));
        } else {
            walk();
        }

        if (attackCounter > 0) {
            strike();
            attackCounter--;
        }
    }

    private void walk() {
        int speed = game.playerMovement + (game.adventure.inventory.equipped(7) ? 4 : 2);

        if (game.key.up) {
            direction = 0;
            moving = true;
            move(0, -speed);
        } else if (game.key.down) {
            direction = 1;
            moving = true;
            move(0, speed);
        } else if (game.key.left) {
            direction = 2;
            moving = true;
            move(-speed, 0);
        } else if (game.key.right) {
            direction = 3;
            moving = true;
            move(speed, 0);
        }

        if (walking < 20) {
            walking++;
        } else {
            walking = 0;
        }
    }

    private void move(int moveX, int moveY) {
        int X = x + moveX;
        int Y = y + moveY;
        while ((X != x || Y != y) && game.adventure.map.collision(X, Y, game.characterSize, game.characterSize)) {
            X -= Integer.compare(X, x);
            Y -= Integer.compare(Y, y);
        }
        x = X;
        y = Y;
    }

    public void attack() {
        if (cooldown > 0 || health <= 0) {
            return;
        }
        attackCounter = swing;
        cooldown = 24;
        struck.clear();
    }

    private Rectangle attackRect() {
        int reach = (int) (game.size * 0.8);
        int half = game.characterSize / 2;
        int side = game.size / 8;
        int width = game.characterSize + side * 2;
        return switch (direction) {
            case 0 -> new Rectangle(x - side, y - reach, width, reach + half);
            case 1 -> new Rectangle(x - side, y + game.characterSize - half, width, reach + half);
            case 2 -> new Rectangle(x - reach, y - side, reach + half, width);
            default -> new Rectangle(x + game.characterSize - half, y - side, reach + half, width);
        };
    }

    private void strike() {
        Rectangle area = attackRect();
        for (int i = 0; i < game.adventure.enemies.size(); i++) {
            Enemy enemy = game.adventure.enemies.get(i);
            if (enemy.dead || struck.contains(enemy) || !area.intersects(enemy.hitRect())) {
                continue;
            }
            if (reaches(area, enemy)) {
                struck.add(enemy);
                enemy.hurt(damage(), centerX(), centerY());
            }
        }
    }

    private boolean reaches(Rectangle area, Enemy enemy) {
        if (hitRect().intersects(enemy.hitRect())) {
            return true;
        }
        Rectangle part = area.intersection(enemy.hitRect());
        return game.adventure.map.sight(centerX(), centerY(), part.x + part.width / 2, part.y + part.height / 2)
                || game.adventure.map.sight(centerX(), centerY(), enemy.centerX(), enemy.centerY());
    }

    public void hurt(int amount, int fromX, int fromY) {
        if (hurtCounter > 0 || health <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
        hurtCounter = 90;

        if (health == 0) {
            game.adventure.die();
            return;
        }

        double distanceX = centerX() - fromX;
        double distanceY = centerY() - fromY;
        double distance = Math.hypot(distanceX, distanceY);
        if (distance < 1) {
            distanceX = direction == 2 ? 1 : direction == 3 ? -1 : 0;
            distanceY = direction == 0 ? 1 : direction == 1 ? -1 : 0;
            distance = 1;
        }
        knockX = distanceX / distance * game.size * 0.08;
        knockY = distanceY / distance * game.size * 0.08;
        knockCounter = 8;
    }

    public void heal(int amount) {
        health = Math.min(maxHealth(), health + amount);
    }

    public void draw(Graphics2D g2d) {
        if (hurtCounter > 0 && hurtCounter % 10 < 4) {
            return;
        }
        if (attackCounter > 0 && direction == 0) {
            drawSwing(g2d);
        }
        g2d.drawImage(image(), x, y, game.characterSize, game.characterSize, null);
        if (attackCounter > 0 && direction != 0) {
            drawSwing(g2d);
        }
    }

    private BufferedImage image() {
        boolean first = !moving || walking < 10;
        return switch (direction) {
            case 0 -> first ? game.player.playerUp1 : game.player.playerUp2;
            case 2 -> first ? game.player.playerLeft1 : game.player.playerLeft2;
            case 3 -> first ? game.player.playerRight1 : game.player.playerRight2;
            default -> first ? game.player.playerDown1 : game.player.playerDown2;
        };
    }

    private void drawSwing(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();
        double middle = switch (direction) {
            case 0 -> -90;
            case 1 -> 90;
            case 2 -> 180;
            default -> 0;
        };
        double sweep = 130.0 * (swing - attackCounter + 1) / swing;
        double radius = game.characterSize * 0.5 + game.size * 0.65;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(255, 255, 255, 90));
        g.setStroke(new BasicStroke(game.size / 12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(centerX() - radius, centerY() - radius, radius * 2, radius * 2, 65 - middle, -sweep, Arc2D.OPEN));

        Item weapon = game.adventure.inventory.equipment[0];
        if (weapon != null) {
            int length = (int) (game.size * 0.7);
            int offset = game.characterSize / 5;
            g.translate(centerX(), centerY());
            g.rotate(Math.toRadians(middle - 65 + sweep + 45));
            g.drawImage(game.adventure.sprites.items[weapon.id], offset, -offset - length, length, length, null);
        }
        g.dispose();
    }
}
