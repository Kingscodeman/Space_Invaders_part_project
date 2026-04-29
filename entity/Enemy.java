package entity;

public class Enemy extends Entity {
    public int hp;
    public int maxHp;
    public int points;
    public boolean alive = true;
    public int originalCol;

    public Enemy(int x, int y, int width, int height, int hp, int points, int originalCol) {
        super(x, y, width, height);
        this.hp = hp;
        this.maxHp = hp;
        this.points = points;
        this.originalCol = originalCol;
    }
}
