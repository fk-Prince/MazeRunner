package Adventure;

import Game.Game;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;

public class AdventureMap {
    private final Game game;
    public final int maxColumn = 100;
    public final int maxRow = 100;
    private final int darkness = 179;
    private final Color darkColor = new Color(0, 0, 0, darkness);
    public int[][] map;
    public boolean[][] explored;
    private boolean[][] solid;
    public ArrayList<Prop> props;
    private ArrayList<Prop> campfires;
    public int startX, startY;
    public Rectangle bossRoom;
    public int cameraX, cameraY;
    private final BufferedImage[] tile;
    private final BufferedImage[] darkTile;
    private final HashMap<Integer, BufferedImage> masks;
    private int lightX, lightY, light;

    public AdventureMap(Game game) {
        this.game = game;
        map = new int[maxColumn][maxRow];
        explored = new boolean[maxColumn][maxRow];
        solid = new boolean[maxColumn][maxRow];
        props = new ArrayList<>();
        campfires = new ArrayList<>();
        bossRoom = new Rectangle(82 * game.size, 85 * game.size, 14 * game.size, 11 * game.size);
        tile = new BufferedImage[6];
        darkTile = new BufferedImage[6];
        masks = new HashMap<>();
        loadImage();
    }

    private void loadImage() {
        try {
            loadTile(0, ImageIO.read(getClass().getResourceAsStream("/Image/Blocks/sand.png")));
            loadTile(1, ImageIO.read(getClass().getResourceAsStream("/Image/Blocks/wall.png")));
            loadTile(3, ImageIO.read(getClass().getResourceAsStream("/Image/Blocks/start.png")));
            loadTile(4, ImageIO.read(getClass().getResourceAsStream("/Image/Blocks/end.png")));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTile(int type, BufferedImage image) {
        tile[type] = new BufferedImage(game.size, game.size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = tile[type].createGraphics();
        if (type == 5) {
            g2d.drawImage(tile[0], 0, 0, null);
        }
        g2d.drawImage(image, 0, 0, game.size, game.size, null);
        g2d.dispose();

        darkTile[type] = new BufferedImage(game.size, game.size, BufferedImage.TYPE_INT_RGB);
        g2d = darkTile[type].createGraphics();
        g2d.drawImage(tile[type], 0, 0, null);
        g2d.setColor(darkColor);
        g2d.fillRect(0, 0, game.size, game.size);
        g2d.dispose();
    }

    public void load() {
        int chests = 0;
        int guardians = 0;
        int ordinary = 0;
        props.clear();
        campfires.clear();
        game.adventure.enemies.clear();
        map = new int[maxColumn][maxRow];
        explored = new boolean[maxColumn][maxRow];
        solid = new boolean[maxColumn][maxRow];

        try {
            InputStream is = getClass().getResourceAsStream("/MapAdventure/Map01A.txt");
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            int row = 0;

            while (row < maxRow && (line = br.readLine()) != null) {
                String[] mapCol = line.trim().split(" ");
                for (int col = 0; col < maxColumn && col < mapCol.length; col++) {
                    int type = Integer.parseInt(mapCol[col]);

                    if (type <= 5) {
                        map[col][row] = type;
                    }
                    if (type == 3) {
                        startX = col * game.size + (game.size - game.characterSize) / 2;
                        startY = row * game.size + (game.size - game.characterSize) / 2;
                    }
                    if (type >= 5 && type <= 10) {
                        Prop prop = new Prop(type, col, row, type == 6 || type == 7 ? chests++ : 0);
                        props.add(prop);
                        solid[col][row] = type != 5;
                        if (type == 8) {
                            campfires.add(prop);
                        }
                    }
                    if (type == 11 || type == 12) {
                        ordinary++;
                        if (game.adventure.difficulty != 1 || ordinary % 3 != 0) {
                            addEnemy(type, col, row, game.characterSize, 0);
                        }
                    }
                    if (type == 13) {
                        addEnemy(type, col, row, (int) (game.characterSize * 1.25), guardians++);
                    }
                    if (type == 14) {
                        addEnemy(type, col, row, game.characterSize * 2, 0);
                    }
                }
                row++;
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addEnemy(int type, int col, int row, int size, int index) {
        int x = col * game.size + (game.size - size) / 2;
        int y = row * game.size + (game.size - size) / 2;
        game.adventure.enemies.add(new Enemy(game, type, x, y, index));
    }

    public boolean collision(int x, int y, int width, int height) {
        if (x < 0 || x + width > maxColumn * game.size || y < 0 || y + height > maxRow * game.size) {
            return true;
        }

        for (int row = y / game.size; row <= (y + height - 1) / game.size; row++) {
            for (int col = x / game.size; col <= (x + width - 1) / game.size; col++) {
                if (solid[col][row] || blocked(col, row)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean blocked(int col, int row) {
        return map[col][row] == 1 || map[col][row] == 5 && !game.adventure.doorOpen;
    }

    public boolean safe(int x, int y) {
        for (Prop campfire : campfires) {
            int distanceX = Math.abs(x - centerX(campfire));
            int distanceY = Math.abs(y - centerY(campfire));
            if (distanceX <= game.size * 4 && distanceY <= game.size * 4) {
                return true;
            }
        }
        return false;
    }

    public boolean sight(int x1, int y1, int x2, int y2) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)) / Math.max(1, game.size / 12) + 1;

        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / steps;
            int y = y1 + (y2 - y1) * i / steps;
            if (x < 0 || x >= maxColumn * game.size || y < 0 || y >= maxRow * game.size) {
                return false;
            }
            if (blocked(x / game.size, y / game.size)) {
                return false;
            }
        }
        return true;
    }

    public int lightRadius() {
        double radius = game.adventure.inventory.equipped(6) ? 4.2 : 2.8;
        if (game.adventure.difficulty == 1) radius += 0.4;
        if (game.adventure.difficulty == 3) radius -= 0.3;
        return (int) (game.size * radius);
    }

    public void explore() {
        updateLight();
        int firstCol = Math.max(0, (lightX - light) / game.size);
        int firstRow = Math.max(0, (lightY - light) / game.size);
        int lastCol = Math.min(maxColumn - 1, (lightX + light) / game.size);
        int lastRow = Math.min(maxRow - 1, (lightY + light) / game.size);

        for (int row = firstRow; row <= lastRow; row++) {
            for (int col = firstCol; col <= lastCol; col++) {
                if (inLight(col * game.size, row * game.size, game.size, game.size)) {
                    explored[col][row] = true;
                }
            }
        }
    }

    private void updateLight() {
        lightX = game.adventure.hero.centerX();
        lightY = game.adventure.hero.centerY();
        light = lightRadius();
    }

    private boolean inLight(int x, int y, int width, int height) {
        int distanceX = lightX - Math.max(x, Math.min(lightX, x + width));
        int distanceY = lightY - Math.max(y, Math.min(lightY, y + height));
        return distanceX * distanceX + distanceY * distanceY < light * light;
    }

    private int centerX(Prop prop) {
        return prop.col * game.size + game.size / 2;
    }

    private int centerY(Prop prop) {
        return prop.row * game.size + game.size / 2;
    }

    public Prop nearProp() {
        Prop near = null;
        double nearDistance = game.size * 1.4;

        for (Prop prop : props) {
            if (prop.opened || prop.type == 5 && game.adventure.doorOpen) {
                continue;
            }
            double distance = Math.hypot(centerX(prop) - game.adventure.hero.centerX(), centerY(prop) - game.adventure.hero.centerY());
            if (distance <= nearDistance) {
                near = prop;
                nearDistance = distance;
            }
        }
        return near;
    }

    public void draw(Graphics2D g2d) {
        updateLight();
        cameraX = Math.max(0, Math.min(lightX - game.WIDTH / 2, maxColumn * game.size - game.WIDTH));
        cameraY = Math.max(0, Math.min(lightY - game.HEIGHT / 2, maxRow * game.size - game.HEIGHT));
        if (tile[5] == null) {
            loadTile(5, game.adventure.sprites.door);
        }

        Graphics2D world = (Graphics2D) g2d.create();
        world.clipRect(0, 0, game.WIDTH, game.HEIGHT);
        world.translate(-cameraX, -cameraY);

        Rectangle lit = litArea();
        drawTiles(world, lit);
        Graphics2D inside = (Graphics2D) world.create();
        inside.clipRect(lit.x, lit.y, lit.width, lit.height);
        drawEntities(inside);
        inside.dispose();
        drawDarkness(world, lit);
        world.dispose();
    }

    private Rectangle litArea() {
        int left = lightX - light;
        int top = lightY - light;
        int right = lightX + light;
        int bottom = lightY + light;
        int margin = game.size / 3;

        for (Enemy enemy : game.adventure.enemies) {
            int x = (int) enemy.x;
            int y = (int) enemy.y;
            if (inLight(x, y, enemy.size, enemy.size)) {
                left = Math.min(left, x - margin);
                top = Math.min(top, y - margin);
                right = Math.max(right, x + enemy.size + margin);
                bottom = Math.max(bottom, y + enemy.size + margin);
            }
        }

        int reach = light + game.size * 2;
        left = Math.max(0, Math.max(left, lightX - reach) / game.size);
        top = Math.max(0, Math.max(top, lightY - reach) / game.size);
        right = Math.min(maxColumn, Math.min(right, lightX + reach) / game.size + 1);
        bottom = Math.min(maxRow, Math.min(bottom, lightY + reach) / game.size + 1);
        return new Rectangle(left * game.size, top * game.size, (right - left) * game.size, (bottom - top) * game.size);
    }

    private void drawTiles(Graphics2D g2d, Rectangle lit) {
        int lastCol = Math.min(maxColumn - 1, (cameraX + game.WIDTH - 1) / game.size);
        int lastRow = Math.min(maxRow - 1, (cameraY + game.HEIGHT - 1) / game.size);

        for (int row = cameraY / game.size; row <= lastRow; row++) {
            for (int col = cameraX / game.size; col <= lastCol; col++) {
                if (!explored[col][row]) {
                    continue;
                }
                int x = col * game.size;
                int y = row * game.size;
                int type = map[col][row] == 5 && game.adventure.doorOpen ? 0 : map[col][row];
                g2d.drawImage(lit.contains(x, y) ? tile[type] : darkTile[type], x, y, null);
            }
        }
    }

    private void drawEntities(Graphics2D g2d) {
        for (Prop prop : props) {
            if (prop.type != 5 && inLight(prop.col * game.size, prop.row * game.size, game.size, game.size)) {
                drawProp(g2d, prop);
            }
        }
        for (Loot loot : game.adventure.loots) {
            if (inLight(loot.x, loot.y, loot.size, loot.size)) {
                loot.draw(g2d);
            }
        }
        for (Enemy enemy : game.adventure.enemies) {
            if (inLight((int) enemy.x, (int) enemy.y, enemy.size, enemy.size)) {
                enemy.draw(g2d);
            }
        }
        for (Fireball fireball : game.adventure.fireballs) {
            fireball.draw(g2d);
        }
        game.adventure.hero.draw(g2d);
    }

    private void drawProp(Graphics2D g2d, Prop prop) {
        Sprites sprites = game.adventure.sprites;
        int size = prop.type == 9 || prop.type == 10 ? game.characterSize : game.size;
        int x = prop.col * game.size + (game.size - size) / 2;
        int y = prop.row * game.size + (game.size - size) / 2;
        BufferedImage image = switch (prop.type) {
            case 6 -> prop.opened ? sprites.chestOpen : sprites.chest;
            case 7 -> prop.opened ? sprites.chestOpen : sprites.chestLocked;
            case 8 -> game.adventure.tick % 30 < 15 ? sprites.fire1 : sprites.fire2;
            case 9 -> sprites.prisoner;
            default -> sprites.merchant;
        };
        g2d.drawImage(image, x, y, size, size, null);
    }

    private void drawDarkness(Graphics2D g2d, Rectangle lit) {
        BufferedImage mask = darknessMask(light);
        Graphics2D dark = (Graphics2D) g2d.create();
        dark.clipRect(lit.x, lit.y, lit.width, lit.height);
        dark.drawImage(mask, lightX - mask.getWidth() / 2, lightY - mask.getHeight() / 2, null);
        dark.dispose();
    }

    private BufferedImage darknessMask(int radius) {
        BufferedImage mask = masks.get(radius);
        if (mask != null) {
            return mask;
        }

        double edge = game.size / 3.0;
        int margin = game.size * 3;
        int maskSize = (radius + margin) * 2;
        mask = new BufferedImage(maskSize, maskSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = mask.createGraphics();
        g2d.setColor(darkColor);
        g2d.fillRect(0, 0, maskSize, maskSize);
        g2d.dispose();
        for (int y = 0; y < radius * 2; y++) {
            for (int x = 0; x < radius * 2; x++) {
                double distance = Math.hypot(x + 0.5 - radius, y + 0.5 - radius);
                double amount = Math.max(0, Math.min(1, (distance - radius + edge) / edge));
                int alpha = (int) Math.round(darkness * amount * amount * (3 - 2 * amount));
                mask.setRGB(x + margin, y + margin, alpha << 24);
            }
        }
        masks.put(radius, mask);
        return mask;
    }
}
