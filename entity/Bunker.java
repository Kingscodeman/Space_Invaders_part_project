package entity;

public class Bunker extends Entity {
    public int hp;
    public int maxHp;

    public Bunker(int x, int y, int width, int height, int hp) {
        super(x, y, width, height);
        this.hp = hp;
        this.maxHp = hp;
    }
}
