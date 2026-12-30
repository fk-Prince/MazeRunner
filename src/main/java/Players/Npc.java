package Players;

import Game.Game;

import javax.imageio.*;
import java.awt.*;
import java.awt.image.*;

public class Npc {
    private static BufferedImage npcRight, npcLeft, npcUp, npcDown;
    private BufferedImage npcImage;
    private final Game game;
    public Rectangle npcRect, npcHitRect;

    public int npcX;
    public int npcY;
    public boolean rightDirection, bottomDirection;
    public boolean isRight;
    private int counter;
    private int walkingCount = 0;

    public Npc(Game game, int x, int y, boolean right) {
        this.game = game;
        this.npcX = x;
        this.npcY = y;
        this.isRight = right;
        npcRect = new Rectangle();
        npcHitRect = new Rectangle();
        updateRect();
        if (npcDown == null) {
            loadImage();
        }
    }

    private void loadImage() {
        try {
            npcRight = ImageIO.read(getClass().getResourceAsStream("/Image/Npc/npcright1.png"));
            npcLeft = ImageIO.read(getClass().getResourceAsStream("/Image/Npc/npcleft1.png"));
            npcUp = ImageIO.read(getClass().getResourceAsStream("/Image/Npc/npcup1.png"));
            npcDown = ImageIO.read(getClass().getResourceAsStream("/Image/Npc/npcdown1.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void drawNpc(Graphics2D g2d) {
        if (isRight) {
            npcCollisionX(g2d);
        } else {
            npcCollisionY(g2d);
        }
    }

    private void npcCollisionY(Graphics2D g2d) {
        int oldY = npcY;

        if (counter >= 4) {
            npcY += bottomDirection ? 1 : -1;
            counter -= 4;
        }
        counter += 3;


        if (game.npcCollision.collision(npcX, npcY)) {
            bottomDirection = !bottomDirection;
            npcY = oldY;
        }
        updateRect();
        npcImage = bottomDirection ? npcDown : npcUp;
        g2d.drawImage(npcImage, npcX, npcY, game.characterSize, game.characterSize, null);
        walking();
    }

    public void npcCollisionX(Graphics2D g2d) {
        int oldX = npcX;

        if (counter >= 4) {
            npcX += rightDirection ? 1 : -1;
            counter -= 4;
        }
        counter += 3;


        if (game.npcCollision.collision(npcX, npcY)) {
            rightDirection = !rightDirection;
            npcX = oldX;
        }
        updateRect();
        npcImage = rightDirection ? npcRight : npcLeft;
        g2d.drawImage(npcImage, npcX, npcY, game.characterSize, game.characterSize, null);
        walking();
    }

    private void updateRect() {
        int side = game.characterSize / 8;
        npcRect.setRect(npcX, npcY, game.characterSize, game.characterSize);
        npcHitRect.setRect(npcX + side, npcY, game.characterSize - side * 2, game.characterSize);
    }

    public void walking() {
        if (walkingCount < 10) {
            walkingCount++;
        } else {
            walkingCount = 0;
        }
    }

    public void fogX() {
        int oldX = npcX;
        if (counter >= 4) {
            npcX += rightDirection ? 1 : -1;
            counter -= 4;
        }
        counter += 3;

        if (game.npcCollision.collision(npcX, npcY)) {
            rightDirection = !rightDirection;
            npcX = oldX;
            counter = 4;
        }
        updateRect();

        npcImage = rightDirection ? npcRight : npcLeft;
        walking();
    }

    public void fogY() {
        int oldY = npcY;
        if (counter >= 4) {
            npcY += bottomDirection ? 1 : -1;
            counter -= 4;
        }
        counter += 3;

        if (game.npcCollision.collision(npcX, npcY)) {
            bottomDirection = !bottomDirection;
            npcY = oldY;
            counter = 4;
        }
        updateRect();


        npcImage = bottomDirection ? npcDown : npcUp;
        walking();
    }
}
