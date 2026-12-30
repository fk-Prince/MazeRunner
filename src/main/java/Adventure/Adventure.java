package Adventure;

import Game.Game;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Adventure {

    private final Game game;
    public Sprites sprites;
    public AdventureMap map;
    public Hero hero;
    public Inventory inventory;
    public Dialogue dialogue;
    public AdventurePanel panel;
    public SaveGame save;

    public ArrayList<Enemy> enemies = new ArrayList<>();
    public ArrayList<Fireball> fireballs = new ArrayList<>();
    public ArrayList<Loot> loots = new ArrayList<>();

    public boolean inventoryState, shopState, deadState, endState;
    public boolean doorOpen, metPrisoner, helpedPrisoner, bossMet, bossDead, hasSave;
    public boolean[] guardianDead = new boolean[3];
    public int keyPieces, shopChoice, tick;
    public int deadChoice = 1;
    public int difficulty = 1;
    public String message = "";
    public int messageCounter;

    public final String[] DIFFICULTY = {"EASY", "MEDIUM", "HARD"};
    public final int[] shopItems = {0, 102, 4, 6, 5};
    public final int[] shopPrices = {10, 15, 30, 45, 90};

    private final int TALK = 0, PRISONER = 1, MERCHANT = 2, ENDING = 3;
    private final int MENU_MUSIC = 0, GAME_MUSIC = 1, DEAD_MUSIC = 2;

    private final int[][] chestLoot = {
            {100, 8, 0, 1}, {100, 10, 0, 1}, {100, 25}, {4, 1}, {100, 12},
            {102, 1}, {100, 15, 0, 2}, {5, 1, 100, 40}, {102, 1}, {100, 15},
            {7, 1}, {0, 2}, {100, 30}, {102, 1}, {0, 2},
            {100, 30}, {0, 2}, {2, 1}, {100, 25}, {102, 1},
            {100, 15, 0, 2}, {8, 1}, {102, 1}, {100, 20}, {3, 1, 0, 3},
            {0, 2}, {5, 1}, {102, 1}, {0, 2}, {6, 1},
            {8, 1}, {0, 3}, {102, 1}, {3, 1}
    };

    public Adventure(Game game) {
        this.game = game;
        sprites = new Sprites();
        map = new AdventureMap(game);
        hero = new Hero(game);
        inventory = new Inventory(game);
        dialogue = new Dialogue(game);
        panel = new AdventurePanel(game);
        save = new SaveGame(game);
        hasSave = save.exists();
    }

    public synchronized void reset() {
        inventoryState = false;
        shopState = false;
        deadState = false;
        endState = false;
        doorOpen = false;
        metPrisoner = false;
        helpedPrisoner = false;
        bossMet = false;
        bossDead = false;
        hasSave = false;
        guardianDead = new boolean[3];
        keyPieces = 0;
        shopChoice = 0;
        deadChoice = 1;
        tick = 0;
        dialogue.active = false;
        game.key.up = false;
        game.key.down = false;
        game.key.left = false;
        game.key.right = false;

        enemies.clear();
        fireballs.clear();
        loots.clear();
        map.load();
        inventory.reset();
        hero.reset(map.startX, map.startY);
        map.explore();
        message = "";
        messageCounter = 0;
    }

    public synchronized void newGame(int difficulty) {
        this.difficulty = difficulty;
        reset();
        dialogue.show(new String[]{
                "YOU|COLD STONE. NO DOOR BEHIND ME.",
                "YOU|I KNOW HOW TO WALK. I KNOW HOW TO FIGHT. I DO NOT KNOW MY NAME.",
                "YOU|SOMEONE CUT A MARK INTO MY PALM. THREE PARTS OF IT ARE MISSING.",
                "YOU|AN OLD MAN IS SITTING CLOSE BY. HE MAY KNOW WHERE I AM."
        }, null, TALK);
        play();
    }

    public synchronized void continueGame() {
        reset();
        if (save.load()) {
            hasSave = true;
            play();
        } else {
            newGame(difficulty);
        }
    }

    private void play() {
        changeMusic(GAME_MUSIC);
        game.pauseState = false;
        game.menuState = false;
        game.adventureState = true;
    }

    public synchronized void toMenu() {
        changeMusic(MENU_MUSIC);
        inventoryState = false;
        shopState = false;
        deadState = false;
        endState = false;
        dialogue.active = false;
        hasSave = save.exists();
        game.menu.choice = 1;
        game.pauseState = false;
        game.menuState = true;
        game.adventureState = false;
    }

    private void changeMusic(int track) {
        try {
            if (track != MENU_MUSIC) game.music.stopMenuMusic();
            if (track != GAME_MUSIC) game.music.stopGameMusic();
            game.music.stopGameOverMusic();
            if (track == MENU_MUSIC) {
                game.music.startMenuMusic();
            } else if (track == GAME_MUSIC) {
                game.music.startGameMusic();
            } else {
                game.music.gameOverMusic.setFramePosition(0);
                game.music.startGameOverMusic();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public synchronized void update() {
        tick++;
        if (messageCounter > 0) {
            messageCounter--;
        }
        if (deadState || endState) {
            return;
        }
        if (dialogue.active) {
            dialogue.update();
            return;
        }
        if (inventoryState || shopState) {
            return;
        }

        hero.update();
        for (int i = 0; i < enemies.size() && !deadState && !dialogue.active; i++) {
            if (!enemies.get(i).dead) enemies.get(i).update();
        }
        for (int i = 0; i < fireballs.size() && !deadState && !dialogue.active; i++) {
            if (!fireballs.get(i).dead) fireballs.get(i).update();
        }
        if (deadState) {
            return;
        }

        touchLoot();
        map.explore();
        enemies.removeIf(enemy -> enemy.dead);
        fireballs.removeIf(fireball -> fireball.dead);
        if (dialogue.active) {
            return;
        }

        if (!bossMet && !bossDead && map.bossRoom.contains(hero.centerX(), hero.centerY())) {
            bossMet = true;
            dialogue.show(new String[]{
                    "ARCHITECT|YOU CAME BACK. I PRAYED YOU WOULD NOT.",
                    "YOU|YOU TOOK MY MEMORY. WHY?",
                    "ARCHITECT|BECAUSE YOU ASKED ME TO. TWO OF US BUILT THIS MAZE. THE OTHER WAS YOU.",
                    "ARCHITECT|A MIND THAT KNOWS THE WAY OUT CAN BE ROBBED. SO YOU EMPTIED YOURS.",
                    "YOU|THE GUARDIANS ARE DEAD. IT IS OVER. LET ME PASS.",
                    "ARCHITECT|I GAVE YOU MY WORD. NOBODY LEAVES. NOT EVEN YOU."
            }, null, TALK);
        } else if (bossDead && map.map[hero.centerX() / game.size][hero.centerY() / game.size] == 4) {
            dialogue.show(new String[]{
                    "YOU|I BUILT THIS PLACE AND MADE MYSELF FORGET IT.",
                    "YOU|THIS TIME I WILL REMEMBER THE WAY."
            }, null, ENDING);
        }
    }

    private Rectangle heroBox() {
        return new Rectangle(hero.x, hero.y, game.characterSize, game.characterSize);
    }

    private void touchLoot() {
        for (int i = loots.size() - 1; i >= 0; i--) {
            Loot loot = loots.get(i);
            if (loot.id < 100 || !heroBox().intersects(loot.x, loot.y, loot.size, loot.size)) {
                continue;
            }
            if (loot.id == 101 && hero.health >= hero.maxHealth()) {
                continue;
            }
            give(loot.id, loot.count);
            if (loot.id != 101) showMessage("FOUND " + lootName(loot.id, loot.count));
            loots.remove(i);
        }
    }

    private int give(int id, int count) {
        if (id == 100) {
            hero.coins += count;
        } else if (id == 101) {
            hero.heal(count);
        } else if (id == 102) {
            hero.keys += count;
        } else {
            int left = count;
            while (left > 0 && inventory.add(id, 1)) {
                left--;
            }
            return left;
        }
        return 0;
    }

    private String lootName(int id, int count) {
        if (id == 100) return count + (count == 1 ? " COIN" : " COINS");
        if (id == 101) return "A HEART";
        if (id == 102) return "CHEST KEY";
        return Item.NAMES[id] + (count > 1 ? " X" + count : "");
    }

    private void dropLoot(int id, int count, int x, int y) {
        int size = game.size / 2;
        int X = x;
        int Y = y;
        for (int i = 1; i <= 20 && map.collision(X - size / 2, Y - size / 2, size, size); i++) {
            X = x + (hero.centerX() - x) * i / 20;
            Y = y + (hero.centerY() - y) * i / 20;
        }
        loots.add(new Loot(game, id, count, X - size / 2, Y - size / 2));
    }

    public synchronized void draw(Graphics2D g2d) {
        map.draw(g2d);
        panel.draw(g2d);
    }

    public synchronized void keyPressed(KeyEvent e) {
        if (deadState) {
            keyDead(e);
        } else if (endState) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) toMenu();
        } else if (dialogue.active) {
            keyDialogue(e);
        } else if (shopState) {
            keyShop(e);
        } else if (inventoryState) {
            keyInventory(e);
        } else {
            keyPlay(e);
        }
    }

    private void keyDead(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN)
            deadChoice = deadChoice == 1 ? 2 : 1;
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            if (deadChoice == 2) {
                toMenu();
            } else if (hasSave) {
                continueGame();
            } else {
                newGame(difficulty);
            }
        }
    }

    private void keyDialogue(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) game.pauseState = true;
        if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_LEFT) dialogue.moveChoice(-1);
        if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_RIGHT) dialogue.moveChoice(1);
        if (e.getKeyCode() == KeyEvent.VK_ENTER || game.controls.action(e.getKeyCode()) == game.controls.INTERACT)
            dialogue.next();
    }

    private void keyShop(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) shopState = false;
        if (e.getKeyCode() == KeyEvent.VK_UP)
            shopChoice = shopChoice == 0 ? shopItems.length - 1 : shopChoice - 1;
        if (e.getKeyCode() == KeyEvent.VK_DOWN)
            shopChoice = shopChoice == shopItems.length - 1 ? 0 : shopChoice + 1;
        if (e.getKeyCode() == KeyEvent.VK_ENTER) buy();
    }

    private void keyInventory(KeyEvent e) {
        int action = game.controls.action(e.getKeyCode());
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE || action == game.controls.BAG) inventoryState = false;
        if (e.getKeyCode() == KeyEvent.VK_UP) inventory.moveCursor(0, -1);
        if (e.getKeyCode() == KeyEvent.VK_DOWN) inventory.moveCursor(0, 1);
        if (e.getKeyCode() == KeyEvent.VK_LEFT) inventory.moveCursor(-1, 0);
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) inventory.moveCursor(1, 0);
        if (e.getKeyCode() == KeyEvent.VK_ENTER) inventory.use(inventory.cursor);
        if (e.getKeyCode() == KeyEvent.VK_X) inventory.drop();
        if (action >= 0 && action < 8) inventory.assignHotbar(action);
    }

    private void keyPlay(KeyEvent e) {
        int action = game.controls.action(e.getKeyCode());
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) game.pauseState = true;
        if (e.getKeyCode() == KeyEvent.VK_UP) game.key.up = true;
        if (e.getKeyCode() == KeyEvent.VK_DOWN) game.key.down = true;
        if (e.getKeyCode() == KeyEvent.VK_LEFT) game.key.left = true;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) game.key.right = true;
        if (action >= 0 && action < 8) inventory.useHotbar(action);
        if (action == game.controls.ATTACK) hero.attack();
        if (action == game.controls.INTERACT) interact();
        if (action == game.controls.BAG) inventoryState = true;
    }

    public void interact() {
        boolean full = false;
        for (int i = loots.size() - 1; i >= 0; i--) {
            Loot loot = loots.get(i);
            if (loot.id >= 100 || !heroBox().intersects(loot.x, loot.y, loot.size, loot.size)) {
                continue;
            }
            int left = give(loot.id, loot.count);
            if (left < loot.count) {
                showMessage("FOUND " + lootName(loot.id, loot.count - left));
                loot.count = left;
                if (left == 0) loots.remove(i);
                return;
            }
            full = true;
        }

        Prop prop = map.nearProp();
        if (prop == null) {
            if (full) showMessage("YOUR BAG IS FULL");
        } else if (prop.type == 5) {
            openDoor();
        } else if (prop.type == 6 || prop.type == 7) {
            openChest(prop);
        } else if (prop.type == 8) {
            rest();
        } else if (prop.type == 9) {
            talkPrisoner();
        } else if (prop.type == 10) {
            talkMerchant();
        }
    }

    private void openDoor() {
        if (keyPieces < 3) {
            showMessage("SEALED. KEY PIECES " + keyPieces + "/3");
            return;
        }
        doorOpen = true;
        showMessage("THE SEAL BREAKS. THE DOOR IS OPEN");
    }

    private void openChest(Prop prop) {
        if (prop.opened) {
            return;
        }
        if (prop.type == 7) {
            if (hero.keys <= 0) {
                showMessage("LOCKED. YOU NEED A CHEST KEY");
                return;
            }
            hero.keys--;
        }
        prop.opened = true;

        int[] loot = chestLoot[prop.index];
        String found = "";
        boolean full = false;
        for (int i = 0; i < loot.length; i += 2) {
            int left = give(loot[i], loot[i + 1]);
            if (left > 0) {
                dropLoot(loot[i], left, hero.centerX(), hero.centerY());
                full = true;
            }
            found += (i == 0 ? "" : " AND ") + lootName(loot[i], loot[i + 1]);
        }
        showMessage(full ? "BAG FULL. " + found + " LEFT ON THE GROUND" : "FOUND " + found);
    }

    private void rest() {
        hero.heal(hero.maxHealth());
        if (save.save()) {
            hasSave = true;
            showMessage("GAME SAVED");
        } else {
            showMessage("RESTED, BUT THE GAME COULD NOT BE SAVED");
        }
    }

    private void talkPrisoner() {
        String[] choices = {"HELP HIM", "LEAVE"};
        if (bossDead) {
            dialogue.show(new String[]{"OLD PRISONER|THE WALLS ARE QUIET. GO. I WILL BE RIGHT BEHIND YOU."}, null, TALK);
        } else if (!metPrisoner) {
            metPrisoner = true;
            dialogue.show(new String[]{
                    "OLD PRISONER|YOU ARE AWAKE. GOOD. MOST OF US STAY ASLEEP.",
                    "YOU|WHERE IS THE WAY OUT?",
                    "OLD PRISONER|FAR SOUTH EAST, BEHIND A SEALED DOOR. IT NEEDS THREE KEY PIECES.",
                    "OLD PRISONER|THREE GUARDIANS CARRY THEM. THE ARCHITECT WAITS BEHIND THE DOOR.",
                    "YOU|WHO IS THE ARCHITECT?",
                    "OLD PRISONER|ONE OF THE TWO WHO BUILT THIS PLACE. NOBODY KNOWS WHERE THE OTHER WENT.",
                    "OLD PRISONER|REST AT THE CAMPFIRES. MONSTERS STAY AWAY FROM THEM.",
                    "OLD PRISONER|I AM HURT. ONE POTION WOULD SAVE ME. WILL YOU HELP?"
            }, choices, PRISONER);
        } else if (!helpedPrisoner) {
            dialogue.show(new String[]{"OLD PRISONER|YOU CAME BACK. DO YOU HAVE A POTION FOR ME?"}, choices, PRISONER);
        } else if (keyPieces == 0) {
            dialogue.show(new String[]{"OLD PRISONER|START WITH THE GUARDIAN IN THE MIDDLE. REST AT A FIRE BEFORE YOU FIGHT."}, null, TALK);
        } else if (keyPieces < 3) {
            dialogue.show(new String[]{
                    "OLD PRISONER|YOU REMEMBERED SOMETHING. I CAN SEE IT IN YOUR FACE.",
                    "OLD PRISONER|LOOK FOR THE NEXT GUARDIAN HERE: " + guardianPlace() + "."
            }, null, TALK);
        } else {
            dialogue.show(new String[]{"OLD PRISONER|ALL THREE PIECES. THE DOOR WILL KNOW YOUR HAND."}, null, TALK);
        }
    }

    private void helpPrisoner() {
        int slot = -1;
        for (int i = 0; i < inventory.slots.length; i++) {
            if (inventory.slots[i] != null && inventory.slots[i].id == 0) slot = i;
        }
        if (slot == -1) {
            dialogue.show(new String[]{
                    "YOU|I HAVE NO POTION LEFT.",
                    "OLD PRISONER|THEN COME BACK WHEN YOU FIND ONE. I AM GOOD AT WAITING."
            }, null, TALK);
            return;
        }
        inventory.slots[slot].count--;
        if (inventory.slots[slot].count <= 0) inventory.slots[slot] = null;
        helpedPrisoner = true;
        hero.keys++;
        showMessage("FOUND CHEST KEY");
        dialogue.show(new String[]{
                "OLD PRISONER|THANK YOU. TAKE THIS CHEST KEY. THE BEST THINGS HERE ARE LOCKED AWAY.",
                "OLD PRISONER|ONE GUARDIAN IS IN THE MIDDLE. ONE FAR NORTH EAST. ONE FAR SOUTH WEST.",
                "OLD PRISONER|THE ARCHITECT THROWS A RING OF FIRE. STAND BETWEEN THE FLAMES.",
                "OLD PRISONER|THAT MARK ON YOUR HAND... THE SEALED DOOR HAS THE SAME ONE."
        }, null, TALK);
    }

    private void talkMerchant() {
        String text = "COINS FOR COMFORT. NOBODY ELSE DOWN HERE OFFERS EITHER.";
        if (keyPieces > 0) text = "HAVE WE MET? YOU LOOK LIKE SOMEONE WHO OWES ME MONEY.";
        if (keyPieces == 3) text = "I SOLD STONE TO THE TWO BUILDERS. ONE OF THEM HAD YOUR VOICE.";
        if (bossDead) text = "SO THE DOOR IS OPEN. LAST CHANCE TO SPEND YOUR COINS.";
        dialogue.show(new String[]{"MERCHANT|" + text}, new String[]{"BUY", "LEAVE"}, MERCHANT);
    }

    public void dialogueDone(int action, int choice) {
        if (action == PRISONER) {
            if (choice == 0) {
                helpPrisoner();
            } else {
                dialogue.show(new String[]{"OLD PRISONER|I UNDERSTAND. I WILL BE HERE."}, null, TALK);
            }
        } else if (action == MERCHANT && choice == 0) {
            shopChoice = 0;
            shopState = true;
        } else if (action == ENDING) {
            endState = true;
            changeMusic(MENU_MUSIC);
        }
    }

    public void enemyDied(Enemy e) {
        if (e.type == 13) {
            if (guardianDead[e.index]) {
                return;
            }
            guardianDead[e.index] = true;
            keyPieces++;
            dropCoins(20, e.centerX(), e.centerY());
            dropLoot(0, 1, e.centerX() + game.size / 2, e.centerY());
            showMessage("KEY PIECE " + keyPieces + "/3");
            showMemory();
        } else if (e.type == 14) {
            if (bossDead) {
                return;
            }
            bossDead = true;
            fireballs.clear();
            for (int i = 0; i < enemies.size(); i++) {
                Enemy enemy = enemies.get(i);
                if (map.bossRoom.contains(enemy.centerX(), enemy.centerY())) enemy.dead = true;
            }
            dialogue.show(new String[]{
                    "ARCHITECT|GOOD. I WAS SO TIRED OF KEEPING THAT PROMISE.",
                    "ARCHITECT|YOU USED TO SAY A MAZE IS ONLY A LONG WAY HOME.",
                    "MEMORY|A NAME IS CUT INTO THE FIRST STONE, NEXT TO THE MARK. IT IS MY NAME.",
                    "YOU|THE EXIT IS OPEN. THERE IS LIGHT ON THE FLOOR."
            }, null, TALK);
        } else {
            if (e.type == 11) {
                dropCoins(2 + (int) (Math.random() * 3), e.centerX(), e.centerY());
            } else if (Math.random() < 0.6) {
                dropCoins(1 + (int) (Math.random() * 2), e.centerX(), e.centerY());
            }
            double luck = Math.random();
            if (luck < 0.2) {
                dropLoot(101, 1, e.centerX() + game.size / 2, e.centerY());
            } else if (luck < 0.27) {
                dropLoot(0, 1, e.centerX() + game.size / 2, e.centerY());
            }
        }
    }

    private void dropCoins(int count, int x, int y) {
        dropLoot(100, difficulty == 1 ? count * 2 : count, x, y);
    }

    private void showMemory() {
        if (keyPieces == 1) {
            dialogue.show(new String[]{
                    "YOU|THE PIECE IS WARM. IT FITS THE MARK ON MY HAND.",
                    "MEMORY|TWO PEOPLE SIT AT A TABLE AND DRAW WALLS BY CANDLELIGHT.",
                    "MEMORY|ONE IS THE ARCHITECT. I CANNOT SEE THE OTHER FACE."
            }, null, TALK);
        } else if (keyPieces == 2) {
            dialogue.show(new String[]{
                    "MEMORY|THE GUARDIANS WALK FREE, AND A CITY BURNS BEHIND THEM.",
                    "MEMORY|THE MAZE IS BUILT AROUND THEM, STONE BY STONE.",
                    "YOU|SO IT WAS MADE TO KEEP THEM IN. THEN WHY AM I HERE?"
            }, null, TALK);
        } else {
            dialogue.show(new String[]{
                    "MEMORY|SOMEONE SITS IN A CHAIR. THE ARCHITECT IS CRYING.",
                    "MEMORY|A VOICE SAYS: TAKE ALL OF IT. LEAVE ME NOTHING.",
                    "YOU|I KNOW THAT VOICE. THE ANSWER IS BEHIND THE SEALED DOOR."
            }, null, TALK);
        }
    }

    public void die() {
        if (deadState || endState) {
            return;
        }
        deadState = true;
        deadChoice = 1;
        inventoryState = false;
        shopState = false;
        dialogue.active = false;
        changeMusic(DEAD_MUSIC);
    }

    public void showMessage(String text) {
        message = text;
        messageCounter = 150;
    }

    public String quest() {
        if (bossDead) return "STEP INTO THE LIGHT";
        if (doorOpen) return "DEFEAT THE ARCHITECT";
        if (keyPieces == 3) return "OPEN THE SEALED DOOR - SOUTH EAST";
        if (!metPrisoner && keyPieces == 0) return "TALK TO THE OLD PRISONER";
        return "FIND THE KEY PIECES (" + keyPieces + "/3) - " + guardianPlace();
    }

    private String guardianPlace() {
        if (!guardianDead[1]) return "MIDDLE";
        if (!guardianDead[0]) return "FAR NORTH EAST";
        return "FAR SOUTH WEST";
    }

    public void buy() {
        int id = shopItems[shopChoice];
        if (hero.coins < shopPrices[shopChoice]) {
            showMessage("NOT ENOUGH COINS");
            return;
        }
        if (id != 0 && id < 100 && (inventory.count(id) > 0 || inventory.equipped(id))) {
            showMessage("YOU ALREADY HAVE THIS");
            return;
        }
        if (give(id, 1) > 0) {
            showMessage("YOUR BAG IS FULL");
            return;
        }
        hero.coins -= shopPrices[shopChoice];
        showMessage("BOUGHT " + lootName(id, 1));
    }
}
