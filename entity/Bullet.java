package entity;

import java.awt.Color;
import java.awt.Graphics;

public class Bullet extends Entity {
    private int speedY;

    public Bullet(int x, int y, int width, int height, int speedY) {
        super(x, y, width, height);
        this.speedY = speedY;
    }

    public void update() {
        y += speedY;
    }

    public void draw(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillRect(x, y, width, height);
    }
}
