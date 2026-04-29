package entity;

public class Bullet extends Entity {
    public int vx;
    public int vy;

    public Bullet(int x, int y, int width, int height, int vy) {
        super(x, y, width, height);
        this.vx = 0;
        this.vy = vy;
    }

    public Bullet(int x, int y, int width, int height, int vx, int vy) {
        super(x, y, width, height);
        this.vx = vx;
        this.vy = vy;
    }
}
