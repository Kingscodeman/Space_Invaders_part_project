package entity;

import java.awt.Color;
import java.awt.Graphics;

public class Player extends Entity {
    private int speed = 5;
    public int lives = 3;

    public Player(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public void moveLeft() {
        x -= speed;
    }

    public void moveRight() {
        x += speed;
    }

    public void draw(Graphics g) {
        g.setColor(Color.GREEN);
        g.fillRect(x, y, width, height);
        // Draw a little cannon
        g.fillRect(x + width / 2 - 5, y - 10, 10, 10);
    }
}
