package Adventure;

import Game.Game;

public class Dialogue {

    private final Game game;
    public boolean active;
    public String speaker = "";
    public String text = "";
    public int shown;
    public String[] choices;
    public int choice, action;
    private String[] lines = {};
    private int line, counter;

    public Dialogue(Game game) {
        this.game = game;
    }

    public void show(String[] lines, String[] choices, int action) {
        this.lines = lines;
        this.choices = choices;
        this.action = action;
        choice = 0;
        line = 0;
        loadLine();
        active = true;
    }

    private void loadLine() {
        int split = lines[line].indexOf('|');
        speaker = split < 0 ? "" : lines[line].substring(0, split);
        text = lines[line].substring(split + 1);
        shown = 0;
        counter = 0;
    }

    public void update() {
        if (!active || shown >= text.length()) {
            return;
        }
        counter++;
        if (counter >= 2) {
            counter = 0;
            shown++;
        }
    }

    public void next() {
        if (!active) {
            return;
        }
        if (shown < text.length()) {
            shown = text.length();
        } else if (line < lines.length - 1) {
            line++;
            loadLine();
        } else {
            active = false;
            game.adventure.dialogueDone(action, choice);
        }
    }

    public void moveChoice(int d) {
        if (choosing()) {
            choice = (choice + d + choices.length) % choices.length;
        }
    }

    public boolean choosing() {
        return active && choices != null && line == lines.length - 1 && shown >= text.length();
    }
}
