package Adventure;

import Game.Game;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Enemy {
    private final Game game;
    private final Random random;

    public int type, index, health, maxHealth, size, hitCounter;
    public double x, y;
    public boolean dead;

    private final double speed;
    private double homeX, homeY, knockX, knockY;
    private boolean placed, called, turned;
    private int direction = 1;
    private int walking = 0;
    private int wanderDirection = -1;
    private int wanderCounter = 0;
    private int chaseCounter = 0;
    private int restCounter = 0;
    private int knockCounter = 0;
    private int pathCounter = 0;
    private int pathColumn = -1;
    private int pathRow = -1;
    private int fireCounter = 0;

    public Enemy(Game game, int type, int x, int y, int index) {
        this.game = game;
        this.type = type;
        this.x = x;
        this.y = y;
        this.index = index;
        random = new Random();

        size = type == 14 ? game.characterSize * 2 : type == 13 ? game.characterSize * 5 / 4 : game.characterSize;
        maxHealth = switch (type) {
            case 12 -> 1;
            case 13 -> 6;
            case 14 -> 48;
            default -> 2;
        };
        double base = switch (type) {
            case 12 -> 1.9;
            case 13 -> 1.7;
            default -> 1.5;
        };
        if (game.adventure.difficulty == 1) {
            base *= 0.85;
        }
        if (game.adventure.difficulty == 3) {
            base *= 1.2;
            maxHealth = (maxHealth * 3 + 1) / 2;
        }
        speed = base * (game.playerMovement + 2) / 5;
        health = maxHealth;
        fireCounter = type == 14 ? 150 : 90;
    }

    public int centerX() {
        return (int) x + size / 2;
    }

    public int centerY() {
        return (int) y + size / 2;
    }

    public Rectangle hitRect() {
        if (type == 12) {
            return new Rectangle((int) x + size * 2 / 16, (int) y + size * 5 / 16, size * 13 / 16, size * 7 / 16);
        }
        int side = size / 8;
        return new Rectangle((int) x + side, (int) y + side, size - side * 2, size - side * 2);
    }

    public void update() {
        Hero hero = game.adventure.hero;
        if (dead || Math.abs(hero.x - x) > game.size * 14 || Math.abs(hero.y - y) > game.size * 14) {
            return;
        }
        if (!placed) {
            place();
        }
        if (hitCounter > 0) hitCounter--;
        if (type == 14 && !game.adventure.bossMet) {
            return;
        }

        if (walking < 20) {
            walking++;
        } else {
            walking = 0;
        }
        if (restCounter > 0) restCounter--;

        double distance = Math.hypot(hero.centerX() - centerX(), hero.centerY() - centerY());
        boolean safe = game.adventure.map.safe(hero.centerX(), hero.centerY());
        if (type == 14) {
            updateBoss(hero);
        } else {
            look(hero, distance, safe);
            if (type == 13) {
                updateFire(hero, distance);
            }
            if (knockCounter > 0) {
                knockCounter--;
                step(knockX, 0);
                step(0, knockY);
            } else if (type == 12) {
                updateBat(hero);
            } else if (restCounter == 0 && (type != 13 || fireCounter >= 25)) {
                if (chaseCounter > 0) {
                    chase(hero);
                } else {
                    wander();
                }
            }
        }

        if (!safe && knockCounter == 0 && hero.hurtCounter == 0 && hitRect().intersects(hero.hitRect())) {
            hero.hurt(1, centerX(), centerY());
            restCounter = 40;
        }
    }

    private void place() {
        placed = true;
        if (blocked(x, y)) {
            double best = Double.MAX_VALUE;
            double bestX = x;
            double bestY = y;
            int column = centerX() / game.size;
            int line = centerY() / game.size;
            for (int col = column - 10; col <= column + 10; col++) {
                for (int row = line - 10; row <= line + 10; row++) {
                    int tileX = col * game.size + game.size / 2;
                    int tileY = row * game.size + game.size / 2;
                    double distance = Math.hypot(tileX - centerX(), tileY - centerY());
                    if (distance >= best || blocked(tileX - size / 2.0, tileY - size / 2.0)
                            || (type != 14 && game.adventure.map.collision(tileX, tileY, 1, 1))) {
                        continue;
                    }
                    if (!game.adventure.map.sight(centerX(), centerY(), tileX, tileY)) {
                        distance += game.size * 20;
                    }
                    if (distance < best) {
                        best = distance;
                        bestX = tileX - size / 2.0;
                        bestY = tileY - size / 2.0;
                    }
                }
            }
            x = bestX;
            y = bestY;
        }
        homeX = x;
        homeY = y;
    }

    private boolean blocked(double nextX, double nextY) {
        int left = (int) nextX;
        int top = (int) nextY;
        AdventureMap map = game.adventure.map;
        if (type == 12) {
            if (left < game.size || left + size > (map.maxColumn - 1) * game.size
                    || top < game.size || top + size > (map.maxRow - 1) * game.size) {
                return true;
            }
        } else if (map.collision(left, top, size, size)) {
            return true;
        }
        if (type == 14) {
            return !map.bossRoom.contains(left, top, size, size);
        }
        return map.safe(left, top) || map.safe(left + size, top)
                || map.safe(left, top + size) || map.safe(left + size, top + size);
    }

    private double step(double moveX, double moveY) {
        double left = Math.abs(moveX + moveY);
        double moved = 0;
        while (left > 0) {
            double part = Math.min(1, left);
            double nextX = x + Math.signum(moveX) * part;
            double nextY = y + Math.signum(moveY) * part;
            if (blocked(nextX, nextY)) {
                return moved;
            }
            x = nextX;
            y = nextY;
            moved += part;
            left -= part;
        }
        return moved;
    }

    private void moveTo(double targetX, double targetY, double pace) {
        double distanceX = targetX - (x + size / 2.0);
        double distanceY = targetY - (y + size / 2.0);
        double distance = Math.hypot(distanceX, distanceY);
        if (distance < 1) {
            return;
        }
        double oldX = x;
        double oldY = y;
        double length = Math.min(pace, distance);
        double moveX = distanceX / distance * length;
        double moveY = distanceY / distance * length;
        boolean blockedX = step(moveX, 0) < Math.abs(moveX);
        boolean blockedY = step(0, moveY) < Math.abs(moveY);
        if (blockedX && !blockedY) {
            step(0, Math.signum(moveY) * Math.min(length, Math.abs(distanceY)) - moveY);
        } else if (blockedY && !blockedX) {
            step(Math.signum(moveX) * Math.min(length, Math.abs(distanceX)) - moveX, 0);
        }
        face(x - oldX, y - oldY);
    }

    private void face(double moveX, double moveY) {
        double sizeX = Math.abs(moveX);
        double sizeY = Math.abs(moveY);
        if (sizeX + sizeY < 0.1) {
            return;
        }
        boolean sideways = direction == 2 || direction == 3;
        if (sideways ? sizeX * 1.4 >= sizeY : sizeX > sizeY * 1.4) {
            direction = moveX < 0 ? 2 : 3;
        } else {
            direction = moveY < 0 ? 0 : 1;
        }
    }

    private void look(Hero hero, double distance, boolean safe) {
        if (chaseCounter > 0) chaseCounter--;
        if (safe) {
            chaseCounter = 0;
            return;
        }
        double range = game.size * (type == 13 ? 6.5 : 5);
        if (distance < range && (type == 12
                || game.adventure.map.sight(centerX(), centerY(), hero.centerX(), hero.centerY()))) {
            chaseCounter = Math.max(chaseCounter, type == 12 ? 30 : 150);
        }
    }

    private void chase(Hero hero) {
        wanderDirection = -1;
        wanderCounter = 0;
        if (clear(hero)) {
            pathCounter = 0;
            moveTo(hero.centerX(), hero.centerY(), speed);
            return;
        }
        double tileX = pathColumn * game.size + game.size / 2.0;
        double tileY = pathRow * game.size + game.size / 2.0;
        if (pathCounter > 0) pathCounter--;
        if (pathCounter == 0 || Math.hypot(tileX - x - size / 2.0, tileY - y - size / 2.0) < 1) {
            findPath(hero);
            pathCounter = 15;
            tileX = pathColumn * game.size + game.size / 2.0;
            tileY = pathRow * game.size + game.size / 2.0;
        }
        if (pathColumn < 0) {
            moveTo(hero.centerX(), hero.centerY(), speed);
        } else {
            moveTo(tileX, tileY, speed);
        }
    }

    private boolean clear(Hero hero) {
        Rectangle heroRect = hero.hitRect();
        Rectangle rect = hitRect();
        double distanceX = hero.centerX() - centerX();
        double distanceY = hero.centerY() - centerY();
        int steps = (int) (Math.hypot(distanceX, distanceY) / (game.size / 8.0)) + 1;
        for (int i = 1; i <= steps; i++) {
            double moveX = distanceX * i / steps;
            double moveY = distanceY * i / steps;
            if (blocked(x + moveX, y + moveY)) {
                return false;
            }
            if (heroRect.intersects(rect.x + moveX, rect.y + moveY, rect.width, rect.height)) {
                return true;
            }
        }
        return true;
    }

    private void findPath(Hero hero) {
        AdventureMap map = game.adventure.map;
        int range = 10;
        int column = centerX() / game.size;
        int row = centerY() / game.size;
        int heroColumn = hero.centerX() / game.size;
        int heroRow = hero.centerY() / game.size;
        pathColumn = -1;
        pathRow = -1;

        boolean[][] seen = new boolean[map.maxColumn][map.maxRow];
        int[] queue = new int[map.maxColumn * map.maxRow];
        int[] moveColumn = {0, 0, -1, 1};
        int[] moveRow = {-1, 1, 0, 0};
        int first = 0;
        int last = 0;
        queue[last++] = heroColumn * map.maxRow + heroRow;
        seen[heroColumn][heroRow] = true;

        while (first < last) {
            int nowColumn = queue[first] / map.maxRow;
            int nowRow = queue[first] % map.maxRow;
            first++;
            for (int i = 0; i < 4; i++) {
                int nextColumn = nowColumn + moveColumn[i];
                int nextRow = nowRow + moveRow[i];
                if (nextColumn == column && nextRow == row) {
                    pathColumn = nowColumn;
                    pathRow = nowRow;
                    return;
                }
                if (nextColumn < 0 || nextColumn >= map.maxColumn || nextRow < 0 || nextRow >= map.maxRow
                        || Math.abs(nextColumn - column) > range || Math.abs(nextRow - row) > range
                        || seen[nextColumn][nextRow]) {
                    continue;
                }
                seen[nextColumn][nextRow] = true;
                if (!blocked(nextColumn * game.size + (game.size - size) / 2.0, nextRow * game.size + (game.size - size) / 2.0)) {
                    queue[last++] = nextColumn * map.maxRow + nextRow;
                }
            }
        }
    }

    private void wander() {
        if (wanderCounter > 0) {
            wanderCounter--;
        } else {
            chooseDirection(random.nextInt(4) == 0);
        }
        double pace = speed * 0.6;
        double moved = switch (wanderDirection) {
            case 0 -> step(0, -pace);
            case 1 -> step(0, pace);
            case 2 -> step(-pace, 0);
            case 3 -> step(pace, 0);
            default -> pace;
        };
        if (wanderDirection >= 0) {
            direction = wanderDirection;
        }
        if (moved < pace) {
            chooseDirection(false);
        }
    }

    private void chooseDirection(boolean wait) {
        wanderDirection = -1;
        wanderCounter = 40 + random.nextInt(40);
        if (wait) {
            return;
        }
        double awayX = x - homeX;
        double awayY = y - homeY;
        int start = random.nextInt(4);
        if (Math.hypot(awayX, awayY) > game.size * 4) {
            if (Math.abs(awayX) > Math.abs(awayY)) {
                start = awayX > 0 ? 2 : 3;
            } else {
                start = awayY > 0 ? 0 : 1;
            }
        }
        int turn = random.nextBoolean() ? 1 : 3;
        double check = game.size / 4.0;
        for (int i = 0; i < 4; i++) {
            int next = (start + i * turn) % 4;
            double nextX = x + (next == 2 ? -check : next == 3 ? check : 0);
            double nextY = y + (next == 0 ? -check : next == 1 ? check : 0);
            if (!blocked(nextX, nextY)) {
                wanderDirection = next;
                wanderCounter = 60 + random.nextInt(120);
                return;
            }
        }
    }

    private void updateBat(Hero hero) {
        if (chaseCounter == 0) {
            wander();
            return;
        }
        double distanceX = hero.centerX() - centerX();
        double distanceY = hero.centerY() - centerY();
        double distance = Math.max(1, Math.hypot(distanceX, distanceY));
        double pace = restCounter > 0 ? -speed : Math.min(speed, distance);
        double flutter = Math.sin((game.adventure.tick + index * 17) * 0.13) * speed * 0.8;
        step((distanceX * pace - distanceY * flutter) / distance, 0);
        step(0, (distanceY * pace + distanceX * flutter) / distance);
        wanderCounter = 0;
    }

    private void updateFire(Hero hero, double distance) {
        boolean sight = chaseCounter > 0 && distance < game.size * 8
                && game.adventure.map.sight(centerX(), centerY(), hero.centerX(), hero.centerY());
        if (fireCounter > 25 || sight) {
            fireCounter--;
        } else if (fireCounter < 25) {
            fireCounter = 40;
        }
        if (fireCounter < 25) {
            face(hero.centerX() - centerX(), hero.centerY() - centerY());
        }
        if (fireCounter <= 0) {
            fireCounter = 120;
            double pace = 4.5 * (game.playerMovement + 2) / 5;
            double length = Math.max(1, distance);
            game.adventure.fireballs.add(new Fireball(game, centerX(), centerY(),
                    (hero.centerX() - centerX()) / length * pace, (hero.centerY() - centerY()) / length * pace));
        }
    }

    private void updateBoss(Hero hero) {
        boolean angry = health * 2 < maxHealth;
        if (!game.adventure.map.bossRoom.contains(hero.centerX(), hero.centerY())) {
            fireCounter = 150;
            moveTo(homeX + size / 2.0, homeY + size / 2.0, speed);
            return;
        }

        if (angry && !called) {
            called = true;
            for (int i = 0; i < 2; i++) {
                int batX = centerX() - game.characterSize / 2 + (i == 0 ? -size : size);
                game.adventure.enemies.add(new Enemy(game, 12, batX, centerY() - game.characterSize / 2, i));
            }
        }

        fireCounter--;
        if (fireCounter <= 0) {
            fireCounter = angry ? 120 : 150;
            double pace = 3.2 * (game.playerMovement + 2) / 5;
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI / 4 * i + (turned ? Math.PI / 8 : 0);
                game.adventure.fireballs.add(new Fireball(game, centerX(), centerY(),
                        Math.cos(angle) * pace, Math.sin(angle) * pace));
            }
            turned = !turned;
        }
        if (fireCounter > 45 && restCounter == 0) {
            moveTo(hero.centerX(), hero.centerY(), angry ? speed * 1.5 : speed);
        }
    }

    public void hurt(int amount, int fromX, int fromY) {
        if (dead || (type == 14 && !game.adventure.bossMet)) {
            return;
        }
        health = Math.max(0, health - amount);
        hitCounter = 16;
        if (health == 0) {
            dead = true;
            game.adventure.enemyDied(this);
            return;
        }
        if (type == 14) {
            return;
        }

        chaseCounter = 180;
        double distanceX = centerX() - fromX;
        double distanceY = centerY() - fromY;
        double distance = Math.hypot(distanceX, distanceY);
        if (distance < 1) {
            distanceY = -1;
            distance = 1;
        }
        double power = game.size * (type == 13 ? 0.05 : 0.08);
        knockX = distanceX / distance * power;
        knockY = distanceY / distance * power;
        knockCounter = 10;
    }

    public void draw(Graphics2D g2d) {
        int drawX = (int) x;
        int drawY = (int) y;
        Sprites sprites = game.adventure.sprites;
        BufferedImage image = switch (type) {
            case 12 -> sprites.bat[walking % 14 < 7 ? 0 : 1];
            case 13 -> sprites.guardian[direction];
            case 14 -> sprites.boss[direction];
            default -> sprites.wizard[direction];
        };

        if (type == 14 && game.adventure.bossMet && fireCounter <= 45) {
            int radius = size / 2 + (45 - fireCounter) * game.size / 45;
            g2d.setColor(new Color(255, 120, 30, 70));
            g2d.fillOval(centerX() - radius, centerY() - radius, radius * 2, radius * 2);
            g2d.setColor(new Color(255, 190, 80, 200));
            g2d.drawOval(centerX() - radius, centerY() - radius, radius * 2, radius * 2);
        }

        if (hitCounter % 8 < 4) {
            g2d.drawImage(image, drawX, type != 12 && walking > 10 ? drawY - game.size / 40 : drawY, size, size, null);
        }

        if (type == 13 && fireCounter < 25) {
            int ball = game.size / 10 + (25 - fireCounter) * game.size / 100;
            g2d.drawImage(sprites.fireball, centerX() - ball / 2, drawY - ball, ball, ball, null);
        }

        if (health < maxHealth) {
            int height = Math.max(4, game.size / 14);
            int barY = drawY - height * 2;
            g2d.setColor(new Color(22, 29, 39));
            g2d.fillRect(drawX - 1, barY - 1, size + 2, height + 2);
            g2d.setColor(new Color(200, 60, 60));
            g2d.fillRect(drawX, barY, size * health / maxHealth, height);
        }
    }
}
