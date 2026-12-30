package KeyHandler;

import java.awt.event.KeyEvent;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public class Controls {

    public final String[] NAMES = {"SLOT 1", "SLOT 2", "SLOT 3", "SLOT 4", "SLOT 5", "SLOT 6", "SLOT 7", "SLOT 8", "ATTACK", "TALK / OPEN", "BAG"};
    public final int ATTACK = 8, INTERACT = 9, BAG = 10;
    public int[] keys = new int[NAMES.length];
    public String folder = System.getProperty("user.home") + "/.mazerunner";

    public Controls() {
        load();
    }

    public int action(int keyCode) {
        for (int i = 0; i < keys.length; i++) {
            if (keys[i] == keyCode) return i;
        }
        return -1;
    }

    public boolean assign(int index, int keyCode) {
        if (reserved(keyCode)) return false;
        int other = action(keyCode);
        if (other != -1) keys[other] = keys[index];
        keys[index] = keyCode;
        return true;
    }

    private boolean reserved(int keyCode) {
        return keyCode <= KeyEvent.VK_UNDEFINED || keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_ESCAPE || keyCode == KeyEvent.VK_X
                || keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_RIGHT;
    }

    public void reset() {
        for (int i = 0; i < 8; i++) {
            keys[i] = KeyEvent.VK_1 + i;
        }
        keys[ATTACK] = KeyEvent.VK_SPACE;
        keys[INTERACT] = KeyEvent.VK_E;
        keys[BAG] = KeyEvent.VK_I;
    }

    public void save() {
        try {
            Properties properties = new Properties();
            for (int i = 0; i < keys.length; i++) {
                properties.setProperty("key" + i, String.valueOf(keys[i]));
            }
            new File(folder).mkdirs();
            File temp = new File(folder, "controls.tmp");
            try (OutputStream os = new FileOutputStream(temp)) {
                properties.store(os, null);
            }
            Files.move(temp.toPath(), new File(folder, "controls.save").toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void load() {
        reset();
        File file = new File(folder, "controls.save");
        if (!file.exists()) return;
        try (InputStream is = new FileInputStream(file)) {
            Properties properties = new Properties();
            properties.load(is);
            int[] loaded = new int[keys.length];
            for (int i = 0; i < loaded.length; i++) {
                loaded[i] = Integer.parseInt(properties.getProperty("key" + i));
                if (reserved(loaded[i])) return;
                for (int j = 0; j < i; j++) {
                    if (loaded[j] == loaded[i]) return;
                }
            }
            keys = loaded;
        } catch (Exception e) {
            reset();
        }
    }

    public String keyName(int index) {
        String name = KeyEvent.getKeyText(keys[index]).toUpperCase();
        if (name.startsWith("UNKNOWN")) return "KEY " + keys[index];
        return switch (keys[index]) {
            case KeyEvent.VK_BACK_QUOTE -> "`";
            case KeyEvent.VK_MINUS -> "-";
            case KeyEvent.VK_EQUALS -> "=";
            case KeyEvent.VK_OPEN_BRACKET -> "[";
            case KeyEvent.VK_CLOSE_BRACKET -> "]";
            case KeyEvent.VK_BACK_SLASH -> "\\";
            case KeyEvent.VK_SEMICOLON -> ";";
            case KeyEvent.VK_QUOTE -> "'";
            case KeyEvent.VK_COMMA -> ",";
            case KeyEvent.VK_PERIOD -> ".";
            case KeyEvent.VK_SLASH -> "/";
            case KeyEvent.VK_BACK_SPACE -> "BACK";
            case KeyEvent.VK_CAPS_LOCK -> "CAPS";
            case KeyEvent.VK_PAGE_UP -> "PGUP";
            case KeyEvent.VK_PAGE_DOWN -> "PGDN";
            case KeyEvent.VK_INSERT -> "INS";
            case KeyEvent.VK_DELETE -> "DEL";
            case KeyEvent.VK_WINDOWS -> "WIN";
            case KeyEvent.VK_CONTEXT_MENU -> "MENU";
            default -> name.replace("NUMPAD", "NUM").replace("NUM-", "NUM ");
        };
    }
}
