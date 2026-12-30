package Adventure;

import Game.Game;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class AdventurePanel {
    private final Game game;
    private final Color background = new Color(22, 29, 39);
    private final Color glass = new Color(22, 29, 39, 205);
    private final Color slotColor = new Color(38, 48, 63);
    private final Color line = new Color(84, 97, 117);
    private final Color dim = new Color(120, 129, 143);
    private final Color selected = new Color(221, 178, 178);
    private final Color shadow = new Color(8, 11, 16);
    private final Color red = new Color(208, 62, 62);
    private final Color gold = new Color(240, 200, 90);
    private final Color deadCover = new Color(10, 6, 10, 190);
    private final AlphaComposite faded = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f);
    private final Color sand = new Color(214, 190, 140);
    private final Color wall = new Color(104, 108, 116);
    private final Color orange = new Color(255, 128, 32);
    private final Color green = new Color(62, 190, 84);
    private final Color purple = new Color(164, 84, 226);
    private final Color heroColor = new Color(60, 230, 255);
    private final Font tinyFont;
    private BufferedImage mapImage;
    private boolean bagOpen;

    private final String[] difficulties = {"EASY", "MEDIUM", "HARD"};
    private final String[] equipmentNames = {"WEAPON", "ARMOR", "CHARM"};
    private final String[] typeNames = {"CONSUMABLE", "WEAPON", "ARMOR", "CHARM"};
    private final String[] rarityNames = {"COMMON", "RARE", "LEGENDARY"};

    public AdventurePanel(Game game) {
        this.game = game;
        tinyFont = game.creditFont.deriveFont(16f);
    }

    public void draw(Graphics2D g2d) {
        Adventure adventure = game.adventure;
        if (!adventure.inventoryState) bagOpen = false;
        if (adventure.endState) {
            drawEnding(g2d);
        } else if (adventure.deadState) {
            drawDeath(g2d);
        } else if (adventure.dialogue.active) {
            drawStatus(g2d);
            drawBoss(g2d, drawQuest(g2d));
            drawDialogue(g2d);
        } else if (adventure.inventoryState) {
            drawBag(g2d);
        } else if (adventure.shopState) {
            drawShop(g2d);
        } else {
            drawStatus(g2d);
            drawBoss(g2d, drawQuest(g2d));
            drawHotbar(g2d, game.HEIGHT - game.size * 6 / 5, -1);
            drawPrompt(g2d);
            drawMessage(g2d, game.HEIGHT - game.size * 43 / 20);
        }
    }

    private void drawStatus(Graphics2D g2d) {
        Adventure adventure = game.adventure;
        int icon = game.size * 9 / 20;
        int step = game.size / 2;
        int margin = game.size / 4;

        int max = adventure.hero.maxHealth();
        for (int i = 0; i < max; i++) {
            BufferedImage image = i < adventure.hero.health ? adventure.sprites.heart : adventure.sprites.heartEmpty;
            g2d.drawImage(image, margin + i % 10 * step, margin + i / 10 * step, icon, icon, null);
        }
        int rows = (max + 9) / 10;
        String name = difficulties[Math.max(1, Math.min(3, adventure.difficulty)) - 1];
        drawText(g2d, name, game.creditFont, Color.WHITE, margin, margin + rows * step + step / 4 + cap(game.creditFont));

        int x = game.WIDTH - margin - step * 3;
        for (int i = 0; i < 3; i++) {
            drawPicture(g2d, adventure.sprites.piece, x + i * step, margin, icon, i >= adventure.keyPieces);
        }
        x = drawCounter(g2d, adventure.sprites.key, adventure.hero.keys, x - margin, margin, icon);
        drawCounter(g2d, adventure.sprites.coin, adventure.hero.coins, x - margin, margin, icon);
    }

    private int drawCounter(Graphics2D g2d, BufferedImage image, int amount, int right, int y, int icon) {
        String text = String.valueOf(amount);
        int x = right - g2d.getFontMetrics(game.secondaryFont).stringWidth(text);
        drawText(g2d, text, game.secondaryFont, Color.WHITE, x, y + (icon + cap(game.secondaryFont)) / 2);
        x -= icon + game.size / 10;
        g2d.drawImage(image, x, y, icon, icon, null);
        return x;
    }

    private int drawQuest(Graphics2D g2d) {
        String quest = game.adventure.quest();
        int y = game.size / 4;
        if (quest == null || quest.isEmpty()) return y;
        return drawNote(g2d, quest, Color.WHITE, y, game.size * 11, false);
    }

    private int drawNote(Graphics2D g2d, String text, Color color, int y, int width, boolean above) {
        Font font = game.secondaryFont;
        ArrayList<String> lines = wrap(g2d, text, font, width);
        if (lines.size() > 2) {
            font = game.creditFont;
            lines = wrap(g2d, text, font, width);
        }
        FontMetrics fm = g2d.getFontMetrics(font);
        int padding = game.size / 6;
        int lineHeight = cap(font) * 2;
        int longest = 0;
        for (String part : lines) longest = Math.max(longest, fm.stringWidth(part));
        int height = lineHeight * (lines.size() - 1) + cap(font) + padding * 2;
        int top = above ? y - height : y;
        g2d.setColor(glass);
        g2d.fillRect((game.WIDTH - longest) / 2 - padding * 2, top, longest + padding * 4, height);
        for (int i = 0; i < lines.size(); i++) {
            drawCentered(g2d, lines.get(i), font, color, game.WIDTH / 2, top + padding + cap(font) + i * lineHeight);
        }
        return above ? top : top + height;
    }

    private void drawBoss(Graphics2D g2d, int top) {
        if (!game.adventure.bossMet || game.adventure.bossDead) return;
        for (Enemy enemy : game.adventure.enemies) {
            if (enemy.type == 14 && !enemy.dead) {
                int width = game.size * 9;
                int height = game.size / 4;
                int x = (game.WIDTH - width) / 2;
                int y = top + game.size / 3 + cap(game.creditFont);
                drawCentered(g2d, "THE ARCHITECT", game.creditFont, selected, game.WIDTH / 2, y);
                y += game.size / 7;
                g2d.setColor(shadow);
                g2d.fillRect(x - 4, y - 4, width + 8, height + 8);
                g2d.setColor(slotColor);
                g2d.fillRect(x, y, width, height);
                g2d.setColor(red);
                g2d.fillRect(x, y, width * Math.max(0, enemy.health) / Math.max(1, enemy.maxHealth), height);
                return;
            }
        }
    }

    private void drawPrompt(Graphics2D g2d) {
        String verb = null;
        Rectangle hero = new Rectangle(game.adventure.hero.x, game.adventure.hero.y, game.characterSize, game.characterSize);
        for (Loot loot : game.adventure.loots) {
            if (loot.id < 100 && hero.intersects(loot.x, loot.y, loot.size, loot.size)) verb = "TAKE";
        }
        if (verb == null) {
            Prop prop = game.adventure.map.nearProp();
            if (prop == null) return;
            verb = switch (prop.type) {
                case 8 -> "REST";
                case 9, 10 -> "TALK";
                default -> "OPEN";
            };
        }
        drawNote(g2d, game.controls.keyName(9) + " - " + verb, selected, game.HEIGHT - game.size * 27 / 20, game.size * 11, true);
    }

    private void drawMessage(Graphics2D g2d, int bottom) {
        String message = game.adventure.message;
        if (game.adventure.messageCounter <= 0 || message == null || message.isEmpty()) return;
        drawNote(g2d, message, Color.WHITE, bottom, game.size * 14, true);
    }

    private void drawHotbar(Graphics2D g2d, int y, int selectedId) {
        Inventory inventory = game.adventure.inventory;
        int box = game.size * 19 / 20;
        int step = box + game.size / 10;
        int x = (game.WIDTH - step * 7 - box) / 2;
        for (int i = 0; i < 8; i++) {
            int id = inventory.hotbar[i];
            boolean worn = id >= 0 && inventory.equipped(id);
            int count = id >= 0 ? inventory.count(id) : 0;
            drawBox(g2d, x, y, box, box, glass, worn ? gold : id >= 0 && id == selectedId ? selected : line);
            if (id >= 0) {
                int picture = box * 13 / 20;
                drawPicture(g2d, game.adventure.sprites.loot(id), x + (box - picture) / 2, y + (box - picture) * 2 / 3, picture, count == 0 && !worn);
                if (Item.TYPES[id] == 0) drawCount(g2d, count, x + box, y + box);
            }
            String key = game.controls.keyName(i);
            Font font = fit(g2d, key, game.creditFont, box - 12);
            drawText(g2d, cut(g2d, key, font, box - 12), font, Color.WHITE, x + 7, y + 7 + cap(font));
            x += step;
        }
    }

    private void drawCount(Graphics2D g2d, int count, int right, int bottom) {
        String text = String.valueOf(count);
        int x = right - 6 - g2d.getFontMetrics(game.creditFont).stringWidth(text);
        drawText(g2d, text, game.creditFont, count == 0 ? dim : Color.WHITE, x, bottom - 8);
    }

    private void drawBag(Graphics2D g2d) {
        Inventory inventory = game.adventure.inventory;
        if (!bagOpen) {
            buildMap();
            bagOpen = true;
        }
        g2d.setColor(background);
        g2d.fillRect(0, 0, game.WIDTH, game.HEIGHT);
        drawStatus(g2d);
        drawCentered(g2d, "BAG", game.titleFont, Color.WHITE, game.WIDTH / 2, game.size * 7 / 5);

        int cell = game.size * 3 / 2;
        int top = game.size * 5 / 2;
        int stepX = cell + game.size * 3 / 20;
        int stepY = cell + game.size * 7 / 20;
        int left = game.size * 7 / 10;
        for (int i = 0; i < 12; i++) {
            drawCell(g2d, inventory.slots[i], left + i % 4 * stepX, top + i / 4 * stepY, cell, inventory.cursor == i, line);
        }

        int x = left + stepX * 4 + game.size * 3 / 10;
        for (int i = 0; i < 3; i++) {
            int y = top + i * stepY;
            drawCentered(g2d, equipmentNames[i], game.creditFont, dim, x + cell / 2, y - game.size / 10);
            drawCell(g2d, inventory.equipment[i], x, y, cell, inventory.cursor == 12 + i, gold);
        }

        Item item = inventory.cursor < 12 ? inventory.slots[inventory.cursor] : inventory.equipment[inventory.cursor - 12];
        x += cell + game.size * 9 / 20;
        int mapX = game.WIDTH - game.size * 7 / 10 - mapImage.getWidth();
        drawDetails(g2d, item, x, top, mapX - game.size * 9 / 20 - x, stepY * 2 + cell);
        drawMap(g2d, mapX, top + (stepY * 2 + cell - mapImage.getHeight()) / 2);

        int y = game.size * 17 / 2;
        if (item != null) {
            drawFitted(g2d, "PRESS A SLOT KEY TO PUT THIS ITEM THERE", selected, y + game.size * 3 / 10, game.size * 20);
        } else {
            drawFitted(g2d, "SLOTS", dim, y + game.size * 3 / 10, game.size * 20);
        }
        drawHotbar(g2d, y + game.size * 3 / 5, item == null ? -1 : item.id);

        if (game.adventure.messageCounter > 0 && game.adventure.message != null) {
            drawFitted(g2d, game.adventure.message, gold, game.size * 107 / 10, game.size * 20);
        }

        String close = game.controls.keyName(10) + " - CLOSE";
        if (item != null) {
            String action = inventory.cursor > 11 ? "UNEQUIP" : Item.TYPES[item.id] == 0 ? "USE" : "EQUIP";
            close = "ENTER - " + action + "      X - DROP      " + close;
        }
        drawFitted(g2d, close, Color.WHITE, game.size * 57 / 5, game.size * 20);
        drawCentered(g2d, "ARROWS - MOVE", game.creditFont, dim, game.WIDTH / 2, game.size * 121 / 10);
    }

    private void buildMap() {
        AdventureMap map = game.adventure.map;
        int tile = mapTile();
        mapImage = new BufferedImage(map.maxColumn * tile, map.maxRow * tile, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = mapImage.createGraphics();
        g2d.setColor(shadow);
        g2d.fillRect(0, 0, mapImage.getWidth(), mapImage.getHeight());
        for (int col = 0; col < map.maxColumn; col++) {
            for (int row = 0; row < map.maxRow; row++) {
                if (map.explored[col][row]) {
                    g2d.setColor(map.map[col][row] == 1 ? wall : sand);
                    g2d.fillRect(col * tile, row * tile, tile, tile);
                }
            }
        }
        for (Prop prop : map.props) {
            boolean sealed = prop.type == 5 && !game.adventure.doorOpen;
            if (map.explored[prop.col][prop.row] && (prop.type == 8 || prop.type == 10 || sealed)) {
                g2d.setColor(prop.type == 8 ? orange : prop.type == 10 ? green : purple);
                g2d.fillRect((prop.col - 1) * tile, (prop.row - 1) * tile, tile * 3, tile * 3);
            }
        }
        g2d.dispose();
    }

    private int mapTile() {
        return Math.max(2, (game.size + 10) / 20);
    }

    private void drawMap(Graphics2D g2d, int x, int y) {
        int width = mapImage.getWidth();
        int tile = mapTile();
        drawBox(g2d, x - 4, y - 4, width + 8, mapImage.getHeight() + 8, shadow, line);
        g2d.drawImage(mapImage, x, y, null);
        drawCentered(g2d, "MAP", game.creditFont, dim, x + width / 2, y - game.size / 10 - 4);

        int heroX = x + game.adventure.hero.centerX() / game.size * tile;
        int heroY = y + game.adventure.hero.centerY() / game.size * tile;
        g2d.setColor(shadow);
        g2d.fillRect(heroX - tile - 2, heroY - tile - 2, tile * 3 + 4, tile * 3 + 4);
        g2d.setColor(heroColor);
        g2d.fillRect(heroX - tile, heroY - tile, tile * 3, tile * 3);

        int textY = y + mapImage.getHeight() + game.size / 5 + cap(game.creditFont);
        drawLegend(g2d, "YOU", heroColor, x, textY);
        drawLegend(g2d, "DOOR", purple, x, textY + game.size * 3 / 10);
        drawLegend(g2d, "CAMPFIRE", orange, x + width / 2, textY);
        drawLegend(g2d, "MERCHANT", green, x + width / 2, textY + game.size * 3 / 10);
    }

    private void drawLegend(Graphics2D g2d, String text, Color color, int x, int y) {
        int box = cap(game.creditFont);
        g2d.setColor(color);
        g2d.fillRect(x, y - box, box, box);
        drawText(g2d, text, game.creditFont, Color.WHITE, x + box * 2, y);
    }

    private void drawCell(Graphics2D g2d, Item item, int x, int y, int cell, boolean active, Color border) {
        drawBox(g2d, x, y, cell, cell, slotColor, active ? selected : item == null ? line : border);
        if (active) {
            g2d.setColor(selected);
            g2d.drawRect(x + 4, y + 4, cell - 9, cell - 9);
        }
        if (item == null) return;
        int picture = cell * 7 / 10;
        g2d.drawImage(game.adventure.sprites.loot(item.id), x + (cell - picture) / 2, y + (cell - picture) / 2, picture, picture, null);
        if (item.count > 1) drawCount(g2d, item.count, x + cell - 4, y + cell - 4);
    }

    private void drawDetails(Graphics2D g2d, Item item, int x, int y, int width, int height) {
        drawBox(g2d, x, y, width, height, background, line);
        int padding = game.size * 2 / 5;
        if (item == null) {
            drawCentered(g2d, "EMPTY", game.secondaryFont, dim, x + width / 2, y + height / 2);
            return;
        }
        int picture = game.size * 2;
        drawBox(g2d, x + padding, y + padding, picture, picture, slotColor, Item.rarityColor(Item.RARITY[item.id]));
        int inset = game.size / 5;
        g2d.drawImage(game.adventure.sprites.loot(item.id), x + padding + inset, y + padding + inset, picture - inset * 2, picture - inset * 2, null);

        int textX = x + padding * 2 + picture;
        int textY = y + padding + game.size / 5 + cap(game.secondaryFont);
        int textWidth = width - padding * 3 - picture;
        textY = drawLines(g2d, Item.NAMES[item.id], Item.rarityColor(Item.RARITY[item.id]), textX, textY, textWidth, 2);
        drawText(g2d, rarityNames[Item.RARITY[item.id]], game.creditFont, dim, textX, textY);
        textY += cap(game.creditFont) * 5 / 2;
        drawText(g2d, typeNames[Item.TYPES[item.id]], game.creditFont, dim, textX, textY);
        if (item.count > 1) {
            textY += cap(game.creditFont) * 5 / 2;
            drawText(g2d, "YOU HAVE " + item.count, game.creditFont, dim, textX, textY);
        }

        textY = Math.max(y + padding + picture, textY) + padding + cap(game.secondaryFont);
        int room = (y + height - padding - textY) / lineHeight(game.secondaryFont) + 1;
        drawLines(g2d, Item.DESCRIPTIONS[item.id], Color.WHITE, x + padding, textY, width - padding * 2, room);
    }

    private void drawShop(Graphics2D g2d) {
        Adventure adventure = game.adventure;
        g2d.setColor(background);
        g2d.fillRect(0, 0, game.WIDTH, game.HEIGHT);
        drawStatus(g2d);
        drawCentered(g2d, "MERCHANT", game.titleFont, Color.WHITE, game.WIDTH / 2, game.size * 7 / 5);
        drawCentered(g2d, "YOU HAVE " + adventure.hero.coins + " COINS", game.secondaryFont, gold, game.WIDTH / 2, game.size * 21 / 10);

        int width = game.size * 15;
        int height = game.size * 23 / 20;
        int x = (game.WIDTH - width) / 2;
        int icon = game.size * 4 / 5;
        for (int i = 0; i < adventure.shopItems.length; i++) {
            int id = adventure.shopItems[i];
            int y = game.size * 27 / 10 + i * game.size * 13 / 10;
            boolean active = adventure.shopChoice == i;
            boolean poor = adventure.hero.coins < adventure.shopPrices[i];
            Color color = poor ? dim : active ? selected : Color.WHITE;
            int middle = y + (height + cap(game.secondaryFont)) / 2;
            drawBox(g2d, x, y, width, height, slotColor, active ? selected : line);
            drawPicture(g2d, adventure.sprites.loot(id), x + game.size / 4, y + (height - icon) / 2, icon, poor);
            drawText(g2d, shopName(id), game.secondaryFont, color, x + game.size * 7 / 5, middle);

            String price = String.valueOf(adventure.shopPrices[i]);
            int priceX = x + width - game.size * 6 / 5 - g2d.getFontMetrics(game.secondaryFont).stringWidth(price);
            drawText(g2d, price, game.secondaryFont, poor ? red : color, priceX, middle);
            int coin = game.size * 9 / 20;
            drawPicture(g2d, adventure.sprites.coin, priceX - coin - game.size / 8, y + (height - coin) / 2, coin, poor);
            if (active) drawText(g2d, "<", game.secondaryFont, selected, x + width - game.size * 7 / 10, middle);

            int owned = id == 102 ? adventure.hero.keys : adventure.inventory.count(id) + (adventure.inventory.equipped(id) ? 1 : 0);
            if (owned > 0) {
                drawText(g2d, "OWNED " + owned, game.creditFont, dim, x + width - game.size * 13 / 2, y + (height + cap(game.creditFont)) / 2);
            }
        }

        int choice = Math.max(0, Math.min(adventure.shopItems.length - 1, adventure.shopChoice));
        int id = adventure.shopItems[choice];
        String description = id == 102 ? "OPENS ONE LOCKED CHEST" : Item.DESCRIPTIONS[id];
        drawNote(g2d, description, Color.WHITE, game.size * 47 / 5, game.size * 18, false);
        drawFitted(g2d, "ENTER - BUY      ESC - LEAVE", Color.WHITE, game.size * 119 / 10, game.size * 20);
        if (adventure.messageCounter > 0 && adventure.message != null && !adventure.message.isEmpty()) {
            drawFitted(g2d, adventure.message, selected, game.size * 56 / 5, game.size * 20);
        }
    }

    private String shopName(int id) {
        return id == 102 ? "CHEST KEY" : Item.NAMES[id];
    }

    private void drawDialogue(Graphics2D g2d) {
        Dialogue dialogue = game.adventure.dialogue;
        if (dialogue.text == null) return;
        Font font = game.secondaryFont;
        BufferedImage face = face(dialogue.speaker);
        int padding = game.size * 2 / 5;
        int picture = game.size * 5 / 2;
        int x = game.size * 3 / 2;
        int width = game.WIDTH - x * 2;
        int textX = x + padding + (face == null ? 0 : picture + padding);
        int textWidth = x + width - padding - textX;
        ArrayList<String> lines = wrap(g2d, dialogue.text, font, textWidth);
        if (lines.size() > 6) {
            font = game.creditFont;
            lines = wrap(g2d, dialogue.text, font, textWidth);
        }
        int first = cap(game.secondaryFont) * 3 + cap(font);
        int height = Math.max(picture + padding * 2, padding * 2 + first + lines.size() * lineHeight(font));
        int y = game.HEIGHT - game.size / 3 - height;

        drawBox(g2d, x, y, width, height, background, line);
        if (face != null) {
            int headWidth = face.getWidth() * 5 / 8;
            int headX = (face.getWidth() - headWidth) / 2;
            drawBox(g2d, x + padding, y + padding, picture, picture, slotColor, line);
            g2d.drawImage(face, x + padding + 4, y + padding + 4, x + padding + picture - 4, y + padding + picture - 4,
                    headX, 0, headX + headWidth, face.getHeight() * 5 / 8, null);
        }

        boolean memory = "MEMORY".equals(dialogue.speaker);
        if (dialogue.speaker != null) {
            drawText(g2d, dialogue.speaker, game.secondaryFont, selected, textX, y + padding + cap(game.secondaryFont));
        }
        int left = dialogue.shown;
        for (int i = 0; i < lines.size() && left > 0; i++) {
            String part = lines.get(i);
            drawText(g2d, part.substring(0, Math.min(left, part.length())), font, memory ? gold : Color.WHITE,
                    textX, y + padding + first + i * lineHeight(font));
            left -= part.length() + 1;
        }

        if (dialogue.choosing()) {
            drawChoices(g2d, dialogue, x + width, y - game.size / 5);
        } else {
            if (dialogue.shown >= dialogue.text.length() && System.currentTimeMillis() / 400 % 2 == 0) {
                drawText(g2d, ">", game.secondaryFont, selected, x + width - padding, y + height - padding / 2);
            }
            drawMessage(g2d, y - game.size / 5);
        }
    }

    private void drawChoices(Graphics2D g2d, Dialogue dialogue, int right, int bottom) {
        FontMetrics fm = g2d.getFontMetrics(game.secondaryFont);
        int padding = game.size * 2 / 5;
        int arrow = fm.stringWidth("<") + game.size / 4;
        int longest = 0;
        for (String choice : dialogue.choices) longest = Math.max(longest, fm.stringWidth(choice));
        int step = Math.max(game.size * 7 / 10, lineHeight(game.secondaryFont));
        int width = longest + arrow + padding * 2;
        int height = step * (dialogue.choices.length - 1) + cap(game.secondaryFont) + padding * 2;
        int x = right - width;
        int y = bottom - height;
        drawBox(g2d, x, y, width, height, background, line);
        for (int i = 0; i < dialogue.choices.length; i++) {
            boolean active = dialogue.choice == i;
            int textY = y + padding + cap(game.secondaryFont) + i * step;
            drawText(g2d, dialogue.choices[i], game.secondaryFont, active ? selected : Color.WHITE, x + padding, textY);
            if (active) {
                drawText(g2d, "<", game.secondaryFont, selected, x + padding + fm.stringWidth(dialogue.choices[i]) + game.size / 4, textY);
            }
        }
    }

    private BufferedImage face(String speaker) {
        if (speaker == null || speaker.contains("MEMORY")) return null;
        if (speaker.contains("PRISONER")) return game.adventure.sprites.prisoner;
        if (speaker.contains("MERCHANT")) return game.adventure.sprites.merchant;
        if (speaker.contains("ARCHITECT") || speaker.contains("BOSS")) return game.adventure.sprites.boss[1];
        if (speaker.contains("GUARDIAN")) return game.adventure.sprites.guardian[1];
        return game.player.playerDown1;
    }

    private void drawDeath(Graphics2D g2d) {
        g2d.setColor(deadCover);
        g2d.fillRect(0, 0, game.WIDTH, game.HEIGHT);
        drawCentered(g2d, "YOU DIED", game.titleFont, Color.RED, game.WIDTH / 2, game.size * 4);
        drawRow(g2d, game.adventure.hasSave ? "CONTINUE FROM CAMPFIRE" : "START AGAIN", game.adventure.deadChoice == 1, 7);
        drawRow(g2d, "BACK TO MENU", game.adventure.deadChoice == 2, 8);
    }

    private void drawEnding(Graphics2D g2d) {
        g2d.setColor(background);
        g2d.fillRect(0, 0, game.WIDTH, game.HEIGHT);
        drawCentered(g2d, "YOU ESCAPED", game.titleFont, selected, game.WIDTH / 2, game.size * 3);
        drawFitted(g2d, "THE MAZE IS BEHIND YOU.", Color.WHITE, game.size * 22 / 5, game.size * 20);
        drawFitted(g2d, "THIS TIME YOU REMEMBER THE WAY.", Color.WHITE, game.size * 51 / 10, game.size * 20);
        String name = difficulties[Math.max(1, Math.min(3, game.adventure.difficulty)) - 1];
        drawFitted(g2d, "DIFFICULTY - " + name, gold, game.size * 32 / 5, game.size * 20);
        drawFitted(g2d, "DEVELOPER - PRINCE", Color.WHITE, game.size * 8, game.size * 20);
        drawFitted(g2d, "CHARACTER DESIGN - JAKE", Color.WHITE, game.size * 87 / 10, game.size * 20);
        drawRow(g2d, "BACK TO MENU", true, 11);
    }

    private void drawRow(Graphics2D g2d, String title, boolean active, int y) {
        g2d.setFont(game.secondaryFont);
        FontMetrics fm = g2d.getFontMetrics();
        int x = (game.WIDTH - fm.stringWidth(title)) / 2;
        g2d.setColor(active ? selected : Color.WHITE);
        g2d.drawString(title, x, game.size * y);
        if (active) {
            g2d.drawString("<", x + fm.stringWidth(title) + 10, game.size * y);
            g2d.fillRect(x, game.size * y + 9, fm.stringWidth(title) - 10, 3);
        }
    }

    private void drawBox(Graphics2D g2d, int x, int y, int width, int height, Color inside, Color border) {
        g2d.setColor(inside);
        g2d.fillRect(x, y, width, height);
        g2d.setColor(border);
        g2d.fillRect(x, y, width, 3);
        g2d.fillRect(x, y + height - 3, width, 3);
        g2d.fillRect(x, y + 3, 3, height - 6);
        g2d.fillRect(x + width - 3, y + 3, 3, height - 6);
    }

    private void drawPicture(Graphics2D g2d, BufferedImage image, int x, int y, int size, boolean dark) {
        Composite old = g2d.getComposite();
        if (dark) g2d.setComposite(faded);
        g2d.drawImage(image, x, y, size, size, null);
        g2d.setComposite(old);
    }

    private void drawText(Graphics2D g2d, String text, Font font, Color color, int x, int y) {
        g2d.setFont(font);
        g2d.setColor(shadow);
        g2d.drawString(text, x + 2, y + 2);
        g2d.setColor(color);
        g2d.drawString(text, x, y);
    }

    private void drawCentered(Graphics2D g2d, String text, Font font, Color color, int middle, int y) {
        drawText(g2d, text, font, color, middle - g2d.getFontMetrics(font).stringWidth(text) / 2, y);
    }

    private void drawFitted(Graphics2D g2d, String text, Color color, int y, int width) {
        Font font = fit(g2d, text, game.secondaryFont, width);
        drawCentered(g2d, cut(g2d, text, font, width), font, color, game.WIDTH / 2, y);
    }

    private int drawLines(Graphics2D g2d, String text, Color color, int x, int y, int width, int maxLines) {
        Font font = game.secondaryFont;
        ArrayList<String> lines = wrap(g2d, text, font, width);
        if (lines.size() > maxLines) {
            font = game.creditFont;
            lines = wrap(g2d, text, font, width);
        }
        for (String part : lines) {
            drawText(g2d, part, font, color, x, y);
            y += lineHeight(font);
        }
        return y;
    }

    private ArrayList<String> wrap(Graphics2D g2d, String text, Font font, int width) {
        FontMetrics fm = g2d.getFontMetrics(font);
        ArrayList<String> lines = new ArrayList<>();
        String current = null;
        for (String word : text.split(" ", -1)) {
            if (current == null) {
                current = word;
            } else if (fm.stringWidth(current + " " + word) <= width) {
                current += " " + word;
            } else {
                lines.add(current);
                current = word;
            }
        }
        lines.add(current);
        return lines;
    }

    private Font fit(Graphics2D g2d, String text, Font font, int width) {
        if (g2d.getFontMetrics(font).stringWidth(text) <= width) return font;
        if (g2d.getFontMetrics(game.creditFont).stringWidth(text) <= width) return game.creditFont;
        return tinyFont;
    }

    private String cut(Graphics2D g2d, String text, Font font, int width) {
        FontMetrics fm = g2d.getFontMetrics(font);
        while (text.length() > 1 && fm.stringWidth(text) > width) text = text.substring(0, text.length() - 1);
        return text;
    }

    private int cap(Font font) {
        return font.getSize() * 5 / 16;
    }

    private int lineHeight(Font font) {
        return font.getSize() * 4 / 5;
    }
}
