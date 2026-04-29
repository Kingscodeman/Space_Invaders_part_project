package entity;

import java.awt.Color;
import java.awt.Graphics;

public class Bullet extends Entity {
    private int speedY;
    public boolean isEnemy;

    public Bullet(int x, int y, int width, int height, int speedY, boolean isEnemy) {
        super(x, y, width, height);
        this.speedY = speedY;
        this.isEnemy = isEnemy;
    }

    public void update() {
        y += speedY;
    }

    public void draw(Graphics g) {
        g.setColor(isEnemy ? Color.RED : Color.YELLOW);
        g.fillRect(x, y, width, height);
    }
}
