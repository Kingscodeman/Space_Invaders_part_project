package entity;

import java.awt.Color;
import java.awt.Graphics;

public class Enemy extends Entity {
    public boolean alive = true;
    public int points;

    public Enemy(int x, int y, int width, int height, int points) {
        super(x, y, width, height);
        this.points = points;
    }

    public void moveHorizontal(int direction, int step) {
        this.x += direction * step;
    }

    public void moveVertical(int step) {
        this.y += step;
    }

    public void draw(Graphics g) {
        if (!alive) return;
        g.setColor(new Color(255, 60, 100)); // Red alien
        g.fillRect(x, y, width, height);
        g.setColor(Color.BLACK); // Eyes
        g.fillRect(x + 8, y + 8, 6, 6);
        g.fillRect(x + width - 14, y + 8, 6, 6);
    }
}
