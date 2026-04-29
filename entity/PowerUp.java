package entity;

public class PowerUp extends Entity {
    public int type; // 0 for life, 1 for multishot, 2 for speed
    public double vy;

    public PowerUp(int x, int y, int width, int height, int type) {
        super(x, y, width, height);
        this.type = type;
        this.vy = 2.0;
    }
}
