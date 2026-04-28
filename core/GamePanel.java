package core;

import entity.Bullet;
import entity.Player;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel {
    private static final int WIDTH = 900;
    private static final int HEIGHT = 700;

    private Player player;
    private List<Bullet> bullets = new ArrayList<>();
    private Timer timer;

    private boolean leftPressed;
    private boolean rightPressed;
    private boolean spacePressed;
    private int shootCooldown = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);

        player = new Player(WIDTH / 2 - 35, HEIGHT - 50, 70, 22);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) leftPressed = true;
                if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) rightPressed = true;
                if (e.getKeyCode() == KeyEvent.VK_SPACE) spacePressed = true;
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) leftPressed = false;
                if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) rightPressed = false;
                if (e.getKeyCode() == KeyEvent.VK_SPACE) spacePressed = false;
            }
        });

        timer = new Timer(16, this::gameLoop);
        timer.start();
    }

    private void gameLoop(ActionEvent e) {
        update();
        repaint();
    }

    private void update() {
        // Player movement
        if (leftPressed && player.x > 0) player.moveLeft();
        if (rightPressed && player.x + player.width < WIDTH) player.moveRight();

        // Shooting
        if (shootCooldown > 0) shootCooldown--;
        if (spacePressed && shootCooldown <= 0) {
            bullets.add(new Bullet(player.x + player.width / 2 - 2, player.y - 14, 4, 14, -10));
            shootCooldown = 15;
        }

        // Bullets movement
        for (int i = 0; i < bullets.size(); i++) {
            Bullet b = bullets.get(i);
            b.update();
            if (b.y < 0) {
                bullets.remove(i);
                i--;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        player.draw(g);
        for (Bullet b : bullets) {
            b.draw(g);
        }
    }
}
