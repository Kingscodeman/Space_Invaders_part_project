package core;

import entity.Bullet;
import entity.Enemy;
import entity.Player;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel {
    private static final int WIDTH = 900;
    private static final int HEIGHT = 700;

    private Player player;
    private List<Bullet> bullets = new ArrayList<>();
    private List<Enemy> enemies = new ArrayList<>();
    private Timer timer;
    private Random random = new Random();

    private boolean leftPressed;
    private boolean rightPressed;
    private boolean spacePressed;
    private int shootCooldown = 0;

    private GameState state = GameState.MENU;
    private int score = 0;
    private int enemyDirection = 1;
    private int enemyMoveCounter = 0;
    private int enemyShootCounter = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) leftPressed = true;
                if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) rightPressed = true;
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    spacePressed = true;
                    if (state == GameState.MENU || state == GameState.GAME_OVER || state == GameState.VICTORY) {
                        startGame();
                    }
                }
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

    private void startGame() {
        player = new Player(WIDTH / 2 - 35, HEIGHT - 50, 70, 22);
        bullets.clear();
        enemies.clear();
        score = 0;
        enemyDirection = 1;
        enemyMoveCounter = 0;
        enemyShootCounter = 0;
        state = GameState.PLAYING;

        // Initialize Enemies (5 rows, 10 columns)
        int startY = 95;
        for (int row = 0; row < 5; ++row) {
            for (int col = 0; col < 10; ++col) {
                int pxE = 90 + col * (42 + 22);
                int pyE = startY + row * (30 + 18);
                int points = (5 - row) * 10;
                enemies.add(new Enemy(pxE, pyE, 42, 30, points));
            }
        }
    }

    private void gameLoop(ActionEvent e) {
        if (state == GameState.PLAYING) {
            update();
        }
        repaint();
    }

    private void update() {
        // Player movement
        if (leftPressed && player.x > 0) player.moveLeft();
        if (rightPressed && player.x + player.width < WIDTH) player.moveRight();

        // Player Shooting
        if (shootCooldown > 0) shootCooldown--;
        if (spacePressed && shootCooldown <= 0) {
            bullets.add(new Bullet(player.x + player.width / 2 - 2, player.y - 14, 4, 14, -10, false));
            shootCooldown = 15;
        }

        // Bullets movement (both player and enemy bullets)
        for (int i = 0; i < bullets.size(); i++) {
            Bullet b = bullets.get(i);
            b.update();
            if (b.y < 0 || b.y > HEIGHT) {
                bullets.remove(i);
                i--;
            }
        }

        updateEnemies();
        handleCollisions();
        checkGameState();
    }

    private void updateEnemies() {
        // Movement
        enemyMoveCounter++;
        if (enemyMoveCounter >= 30) {
            enemyMoveCounter = 0;
            boolean hitEdge = false;
            int step = 10;
            
            // Check edge collision first
            for (Enemy e : enemies) {
                if (e.alive) {
                    if (e.x + enemyDirection * step < 10 || e.x + e.width + enemyDirection * step > WIDTH - 10) {
                        hitEdge = true;
                        break;
                    }
                }
            }
            
            if (hitEdge) {
                enemyDirection *= -1;
                for (Enemy e : enemies) {
                    if (e.alive) e.moveVertical(18);
                }
            } else {
                for (Enemy e : enemies) {
                    if (e.alive) e.moveHorizontal(enemyDirection, step);
                }
            }
        }

        // Alien Shooting
        enemyShootCounter++;
        if (enemyShootCounter >= 45) { // Shoot frequency
            enemyShootCounter = 0;
            shootEnemyBullet();
        }
    }

    private void shootEnemyBullet() {
        // Find alive enemies
        List<Enemy> aliveEnemies = new ArrayList<>();
        for (Enemy e : enemies) {
            if (e.alive) aliveEnemies.add(e);
        }
        
        if (!aliveEnemies.isEmpty()) {
            Enemy shooter = aliveEnemies.get(random.nextInt(aliveEnemies.size()));
            bullets.add(new Bullet(shooter.x + shooter.width / 2 - 2, shooter.y + shooter.height, 4, 14, 6, true)); // Move down (speed 6), isEnemy true
        }
    }

    private void handleCollisions() {
        Iterator<Bullet> bIt = bullets.iterator();
        Rectangle playerBounds = player.getBounds();

        while (bIt.hasNext()) {
            Bullet b = bIt.next();
            Rectangle br = b.getBounds();
            boolean hit = false;

            if (b.isEnemy) {
                // Enemy bullet hits player
                if (br.intersects(playerBounds)) {
                    bIt.remove();
                    player.lives--;
                    if (player.lives <= 0) {
                        state = GameState.GAME_OVER;
                    }
                    continue; // Bullet consumed
                }
            } else {
                // Player bullet hits enemy
                for (Enemy e : enemies) {
                    if (e.alive && br.intersects(e.getBounds())) {
                        e.alive = false;
                        score += e.points;
                        hit = true;
                        break;
                    }
                }
                if (hit) {
                    bIt.remove();
                }
            }
        }
    }

    private void checkGameState() {
        boolean enemiesExist = false;
        for (Enemy e : enemies) {
            if (e.alive) {
                enemiesExist = true;
                // If enemy reaches player base
                if (e.y + e.height >= player.y - 10) {
                    state = GameState.GAME_OVER;
                    return;
                }
            }
        }
        if (!enemiesExist && enemies.size() > 0) {
            state = GameState.VICTORY;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (state == GameState.MENU) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("SPACE INVADERS", WIDTH / 2 - 200, HEIGHT / 2 - 50);
            g.setFont(new Font("Arial", Font.PLAIN, 24));
            g.drawString("Press SPACE to Start", WIDTH / 2 - 120, HEIGHT / 2 + 30);
        } else if (state == GameState.PLAYING || state == GameState.GAME_OVER || state == GameState.VICTORY) {
            
            // Draw HUD
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("SCORE: " + score, 20, 30);
            g.drawString("LIVES: " + player.lives, WIDTH - 120, 30);

            // Draw game entities
            player.draw(g);
            for (Bullet b : bullets) {
                b.draw(g);
            }
            for (Enemy e : enemies) {
                e.draw(g);
            }

            if (state == GameState.GAME_OVER) {
                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 48));
                g.drawString("GAME OVER", WIDTH / 2 - 150, HEIGHT / 2);
                g.setFont(new Font("Arial", Font.PLAIN, 24));
                g.setColor(Color.WHITE);
                g.drawString("Press SPACE to Restart", WIDTH / 2 - 130, HEIGHT / 2 + 50);
            } else if (state == GameState.VICTORY) {
                g.setColor(Color.GREEN);
                g.setFont(new Font("Arial", Font.BOLD, 48));
                g.drawString("VICTORY!", WIDTH / 2 - 120, HEIGHT / 2);
                g.setFont(new Font("Arial", Font.PLAIN, 24));
                g.setColor(Color.WHITE);
                g.drawString("Press SPACE to Play Again", WIDTH / 2 - 150, HEIGHT / 2 + 50);
            }
        }
    }
}
