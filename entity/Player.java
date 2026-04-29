package entity;

public class Player extends Entity {
    public int speed = 7;
    public int multiShot = 1;
    public Player(int x, int y, int width, int height) {
        super(x, y, width, height);
    }
}
