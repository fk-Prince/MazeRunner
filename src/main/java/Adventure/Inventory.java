package Adventure;

import Game.Game;

public class Inventory {

    public final Game game;
    public Item[] slots = new Item[12];
    public Item[] equipment = new Item[3];
    public int[] hotbar = {-1, -1, -1, -1, -1, -1, -1, -1};
    public int cursor = 0;

    public Inventory(Game game) {
        this.game = game;
    }

    public void reset() {
        slots = new Item[12];
        equipment = new Item[3];
        hotbar = new int[]{-1, -1, -1, -1, -1, -1, -1, -1};
        cursor = 0;
        slots[0] = new Item(0, 4 - game.adventure.difficulty);
        equipment[0] = new Item(1, 1);
        addToHotbar(0);
        addToHotbar(1);
    }

    public int maxStack(int id) {
        return id == 0 ? 5 : 1;
    }

    public boolean add(int id, int count) {
        if (id < 0 || id >= Item.NAMES.length || count <= 0) return false;

        int left = count;
        for (int i = 0; i < slots.length && left > 0; i++) {
            if (slots[i] != null && slots[i].id == id && slots[i].count < maxStack(id)) {
                int moved = Math.min(left, maxStack(id) - slots[i].count);
                slots[i].count += moved;
                left -= moved;
            }
        }
        for (int i = 0; i < slots.length && left > 0; i++) {
            if (slots[i] == null) {
                int moved = Math.min(left, maxStack(id));
                slots[i] = new Item(id, moved);
                left -= moved;
            }
        }

        if (left == count) return false;

        addToHotbar(id);
        if (left > 0) {
            dropLoot(id, left);
            game.adventure.showMessage("BAG IS FULL");
        }
        return true;
    }

    private void addToHotbar(int id) {
        int empty = -1;
        for (int i = hotbar.length - 1; i >= 0; i--) {
            if (hotbar[i] == id) return;
            if (hotbar[i] == -1) empty = i;
        }
        if (empty != -1) hotbar[empty] = id;
    }

    private void dropLoot(int id, int count) {
        int x = game.adventure.hero.centerX() - game.size / 4;
        int y = game.adventure.hero.centerY() - game.size / 4;
        game.adventure.loots.add(new Loot(game, id, count, x, y));
    }

    public boolean equipped(int id) {
        for (int i = 0; i < equipment.length; i++) {
            if (equipment[i] != null && equipment[i].id == id) return true;
        }
        return false;
    }

    public int count(int id) {
        int total = 0;
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null && slots[i].id == id) total += slots[i].count;
        }
        return total;
    }

    public void use(int slot) {
        Item item = itemAt(slot);
        if (item == null) return;

        if (slot >= slots.length) {
            unequip(slot - slots.length);
        } else if (Item.TYPES[item.id] == 0) {
            consume(slot);
        } else {
            int place = Item.TYPES[item.id] - 1;
            slots[slot] = equipment[place];
            equipment[place] = item;
            clampHealth();
            game.adventure.showMessage(Item.NAMES[item.id] + " EQUIPPED");
        }
    }

    private void consume(int slot) {
        Item item = slots[slot];
        Hero hero = game.adventure.hero;
        if (item.id == 0) {
            if (hero.health >= hero.maxHealth()) {
                game.adventure.showMessage("HEALTH IS FULL");
                return;
            }
            hero.heal(2);
            game.adventure.showMessage("YOU DRINK A POTION");
        } else {
            hero.baseHealth++;
            hero.heal(1);
            game.adventure.showMessage("YOU FEEL STRONGER. 1 MORE HEART");
        }
        item.count--;
        if (item.count <= 0) slots[slot] = null;
    }

    private void unequip(int place) {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == null) {
                slots[i] = equipment[place];
                equipment[place] = null;
                clampHealth();
                game.adventure.showMessage(Item.NAMES[slots[i].id] + " TAKEN OFF");
                return;
            }
        }
        game.adventure.showMessage("BAG IS FULL");
    }

    private void clampHealth() {
        Hero hero = game.adventure.hero;
        hero.health = Math.min(hero.health, hero.maxHealth());
    }

    private Item itemAt(int slot) {
        return slot < slots.length ? slots[slot] : equipment[slot - slots.length];
    }

    public void useHotbar(int index) {
        int id = hotbar[index];
        if (id == -1) {
            game.adventure.showMessage("THIS SLOT IS EMPTY");
            return;
        }
        if (equipped(id)) {
            game.adventure.showMessage(Item.NAMES[id] + " IS ALREADY EQUIPPED");
            return;
        }
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null && slots[i].id == id) {
                use(i);
                return;
            }
        }
        game.adventure.showMessage("NO " + Item.NAMES[id] + " IN THE BAG");
    }

    public void assignHotbar(int index) {
        Item item = itemAt(cursor);
        if (item == null) return;

        if (hotbar[index] == item.id) {
            hotbar[index] = -1;
            return;
        }
        for (int i = 0; i < hotbar.length; i++) {
            if (hotbar[i] == item.id) hotbar[i] = hotbar[index];
        }
        hotbar[index] = item.id;
    }

    public void drop() {
        Item item = itemAt(cursor);
        if (item == null) return;

        if (cursor < slots.length) {
            slots[cursor] = null;
        } else {
            equipment[cursor - slots.length] = null;
            clampHealth();
        }
        dropLoot(item.id, item.count);
        game.adventure.showMessage(Item.NAMES[item.id] + " DROPPED");
    }

    public void moveCursor(int dx, int dy) {
        int column = cursor < slots.length ? cursor % 4 : 4;
        int row = cursor < slots.length ? cursor / 4 : cursor - slots.length;
        column = Math.floorMod(column + dx, 5);
        row = Math.floorMod(row + dy, 3);
        cursor = column == 4 ? slots.length + row : row * 4 + column;
    }
}
