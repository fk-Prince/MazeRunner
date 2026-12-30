package GameStates;

import Game.Game;

import java.awt.*;

public class ControlPanel {
    private final Game game;
    public int controlButton = 1;
    public boolean waiting = false;
    public String message = "";

    public ControlPanel(Game game) {
        this.game = game;
    }

    public void draw(Graphics2D g2d) {
        for (int i = 0; i < game.controls.NAMES.length; i++) {
            drawKey(g2d, i + 1, game.size * 4 + game.size * i * 6 / 10, game.controls.NAMES[i], game.controls.keyName(i));
        }
        drawControls(g2d, 12, game.size * 11, "RESET TO DEFAULT");
        drawControls(g2d, 13, game.size * 117 / 10, "BACK");

        g2d.setFont(game.creditFont);
        FontMetrics fmC = g2d.getFontMetrics();
        g2d.setColor(new Color(117, 111, 225));
        g2d.drawString(message, (game.WIDTH - fmC.stringWidth(message)) / 2, game.size * 125 / 10);
    }

    private void drawKey(Graphics2D g2d, int level, int y, String title, String key) {
        g2d.setFont(game.creditFont);
        FontMetrics fmC = g2d.getFontMetrics();
        String text = waiting && controlButton == level ? "PRESS A KEY..." : key;
        int right = game.WIDTH / 2 + 220;
        g2d.setColor(controlButton == level ? new Color(221, 178, 178) : Color.WHITE);
        g2d.drawString(title, game.WIDTH / 2 - 220, y);
        g2d.drawString(text, right - fmC.stringWidth(text), y);
        if (controlButton == level) {
            g2d.drawString("<", right + 15, y);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(game.WIDTH / 2 - 220, y + 6, right, y + 6);
        }
    }

    private void drawControls(Graphics2D g2d, int level, int y, String title) {
        g2d.setFont(game.creditFont);
        FontMetrics fmC = g2d.getFontMetrics();
        g2d.setColor(controlButton == level ? new Color(221, 178, 178) : Color.WHITE);
        g2d.drawString(title, (game.WIDTH - fmC.stringWidth(title)) / 2, y);
        if (controlButton == level) {
            g2d.drawString("<", (game.WIDTH + fmC.stringWidth(title)) / 2 + 15, y);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine((game.WIDTH - fmC.stringWidth(title)) / 2, y + 6, (game.WIDTH + fmC.stringWidth(title)) / 2, y + 6);
        }
    }
}
