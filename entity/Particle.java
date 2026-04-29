package entity;

import java.awt.Color;

public class Particle {
    public double x, y;
    public double vx, vy;
    public int life;
    public int maxLife;
    public Color color;
    
    public Particle(double x, double y, double vx, double vy, int life, Color color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.color = color;
    }
}
