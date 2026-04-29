package entity;

import java.awt.Rectangle;

public abstract class Entity {
    public int x, y, width, height;

    public Entity(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public Rectangle bounds() {
        return new Rectangle(x, y, width, height);
    }
}
