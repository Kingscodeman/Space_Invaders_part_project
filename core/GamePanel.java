package core;

import entity.*;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel {
    private static final int WIDTH = 900;
    private static final int HEIGHT = 700;
    private static final int PLAYER_WIDTH = 70;
    private static final int PLAYER_HEIGHT = 22;

    private final Timer timer;
    private final Random random = new Random();
    private Player player;
    private final List<Bullet> playerBullets = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bullet> enemyBullets = new ArrayList<>();
    private final List<Bunker> bunkers = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();

    private boolean leftPressed;
    private boolean rightPressed;
    private boolean spacePressed;
    
    private int autoFireCounter;
    private int score;
    private int lives;
    private int level;
    private int maxScore = 0;
    
    private int enemyDirection = 1;
    private int enemyMoveCounter;
    private int enemyMoveDelay = 28;
    private int enemyShootCounter;
    
    private GameState state = GameState.MENU;

    public GamePanel() {
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        setupKeys();
        setupGlobalKeyFallback();
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
            }
        });
        this.timer = new Timer(16, this::gameLoop);
        this.timer.start();
    }

    private void setupGlobalKeyFallback() {
         KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher((var1) -> {
            int var2 = var1.getKeyCode();
            boolean var3 = var1.getID() == 401;
            boolean var4 = var1.getID() == 402;
            if (var3) {
               if (var2 != 37 && var2 != 65) {
                  if (var2 != 39 && var2 != 68) {
                     if (var2 == 32) {
                        this.spacePressed = true;
                        if (this.state == GameState.PLAYING && this.autoFireCounter <= 0) {
                              shootPlayerBullet();
                              this.autoFireCounter = 8;
                        } else if (this.state != GameState.PLAYING) {
                           startNewGame();
                        }
                     } else if (var2 == 10 || var2 == 82) {
                        if (this.state != GameState.PLAYING) startNewGame();
                     }
                  } else {
                     this.rightPressed = true;
                  }
               } else {
                  this.leftPressed = true;
               }
            } else if (var4) {
               if (var2 == 37 || var2 == 65) this.leftPressed = false;
               if (var2 == 39 || var2 == 68) this.rightPressed = false;
               if (var2 == 32) this.spacePressed = false;
            }
            return false;
         });
    }

    private void setupKeys() {
    }

    private void startNewGame() {
        this.score = 0;
        this.lives = 3;
        this.level = 1;
        this.leftPressed = false;
        this.rightPressed = false;
        this.spacePressed = false;
        this.autoFireCounter = 0;
        this.state = GameState.PLAYING;
        initLevel();
    }

    private void initLevel() {
        playerBullets.clear();
        enemyBullets.clear();
        enemies.clear();
        bunkers.clear();
        particles.clear();
        powerUps.clear();
        int px = player == null ? 415 : player.x;
        int ms = player == null ? 1 : player.multiShot;
        player = new Player(px, 643, PLAYER_WIDTH, PLAYER_HEIGHT);
        player.multiShot = ms;

        int startY = 95;
        for (int row = 0; row < 5; ++row) {
            for (int col = 0; col < 10; ++col) {
                int pxE = 90 + col * (42 + 22);
                int pyE = startY + row * (30 + 18);
                int hp = (row == 0) ? 2 : 1;
                hp += level / 3;
                int pts = (5 - row) * 10 * level;
                enemies.add(new Enemy(pxE, pyE, 42, 30, hp, pts, col));
            }
        }

        short startX = 480;
        int spacing = (WIDTH - startX) / 5;
        for (int i = 0; i < 4; ++i) {
            bunkers.add(new Bunker(spacing + i * (120 + spacing), 510, 120, 55, 20 + level * 5));
        }

        enemyDirection = 1;
        enemyMoveCounter = 0;
        enemyMoveDelay = Math.max(5, 28 - (level - 1) * 3);
    }

    private void gameLoop(ActionEvent e) {
        if (state == GameState.PLAYING) {
            updateAutoFire();
            updatePlayer();
            updateBullets();
            updateEnemies();
            updateParticles();
            updatePowerUps();
            handleCollisions();
            checkGameState();
        }
        repaint();
    }

    private void updatePlayer() {
        if (leftPressed && !rightPressed) player.x -= player.speed;
        if (rightPressed && !leftPressed) player.x += player.speed;
        if (player.x < 0) player.x = 0;
        if (player.x + player.width > WIDTH) player.x = WIDTH - player.width;
    }

    private void updateAutoFire() {
        if (autoFireCounter > 0) autoFireCounter--;
        if (spacePressed && autoFireCounter <= 0) {
            shootPlayerBullet();
            autoFireCounter = 10;
        }
    }

    private void shootPlayerBullet() {
        if (playerBullets.size() < 3 + player.multiShot) {
            int cx = player.x + player.width / 2 - 2;
            int y = player.y - 14;
            playerBullets.add(new Bullet(cx, y, 4, 14, 0, -10));
            if (player.multiShot > 1) {
                playerBullets.add(new Bullet(cx - 15, y + 5, 4, 14, -2, -10));
                playerBullets.add(new Bullet(cx + 15, y + 5, 4, 14, 2, -10));
            }
        }
    }

    private void updateBullets() {
        playerBullets.removeIf(b -> { b.y += b.vy; b.x += b.vx; return b.y + b.height < 0; });
        enemyBullets.removeIf(b -> { b.y += b.vy; b.x += b.vx; return b.y > HEIGHT; });
    }

    private void updateEnemies() {
        enemyMoveCounter++;
        if (enemyMoveCounter >= enemyMoveDelay) {
            enemyMoveCounter = 0;
            boolean hitEdge = false;
            int step = 8 + level;
            for (Enemy e : enemies) {
                if (e.alive) {
                    if (e.x + enemyDirection * step < 10 || e.x + e.width + enemyDirection * step > 890) {
                        hitEdge = true; break;
                    }
                }
            }
            if (hitEdge) {
                enemyDirection *= -1;
                for (Enemy e : enemies) if (e.alive) e.y += 18;
            } else {
                for (Enemy e : enemies) if (e.alive) e.x += enemyDirection * step;
            }
        }
        
        enemyShootCounter++;
        if (enemyShootCounter >= Math.max(15, 60 - level * 5)) {
            enemyShootCounter = 0;
            shootEnemyBullet();
        }
    }

    private void shootEnemyBullet() {
        ArrayList<Enemy> bottomEnemies = new ArrayList<>();
        for (int c = 0; c < 10; c++) {
            Enemy lowest = null;
            for (Enemy e : enemies) {
                if (e.alive && e.originalCol == c && (lowest == null || e.y > lowest.y)) lowest = e;
            }
            if (lowest != null) bottomEnemies.add(lowest);
        }
        if (!bottomEnemies.isEmpty()) {
            Enemy shooter = bottomEnemies.get(random.nextInt(bottomEnemies.size()));
            enemyBullets.add(new Bullet(shooter.x + shooter.width/2 - 2, shooter.y + shooter.height, 4, 12, 0, 5 + Math.min(6, level/2)));
        }
    }

    private void updateParticles() {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x += p.vx; p.y += p.vy;
            p.life--;
            if (p.life <= 0) it.remove();
        }
    }

    private void updatePowerUps() {
        Iterator<PowerUp> it = powerUps.iterator();
        while (it.hasNext()) {
            PowerUp p = it.next();
            p.y += p.vy;
            if (p.bounds().intersects(player.bounds())) {
                if (p.type == 0) lives++;
                else if (p.type == 1) player.multiShot = 2;
                else if (p.type == 2) player.speed = 10;
                score += 50;
                it.remove();
            } else if (p.y > HEIGHT) {
                it.remove();
            }
        }
    }

    private void spawnExplosion(int x, int y, Color color) {
        for (int i = 0; i < 15; i++) {
            particles.add(new Particle(x, y, (random.nextDouble() - 0.5) * 8, (random.nextDouble() - 0.5) * 8, 20 + random.nextInt(15), color));
        }
    }

    private void handleCollisions() {
        Iterator<Bullet> pbIt = playerBullets.iterator();
        while (pbIt.hasNext()) {
            Bullet b = pbIt.next();
            Rectangle br = b.bounds();
            boolean hit = false;
            for (Enemy e : enemies) {
                if (e.alive && br.intersects(e.bounds())) {
                    e.hp--;
                    if (e.hp <= 0) {
                        e.alive = false;
                        score += e.points;
                        spawnExplosion(e.x + e.width/2, e.y + e.height/2, new Color(255, 60, 100));
                        if (random.nextInt(100) < 5) {
                            powerUps.add(new PowerUp(e.x + e.width/2, e.y, 16, 16, random.nextInt(3)));
                        }
                    } else {
                        spawnExplosion(e.x + e.width/2, e.y + e.height/2, Color.WHITE);
                    }
                    hit = true; break;
                }
            }
            if (hit) pbIt.remove();
        }

        playerBullets.removeIf(pb -> {
            boolean hit = enemyBullets.removeIf(eb -> eb.bounds().intersects(pb.bounds()));
            return hit;
        });

        for (Bunker bunker : bunkers) {
            if (bunker.hp > 0) {
                Rectangle bkR = bunker.bounds();
                playerBullets.removeIf(pb -> {
                    if (pb.bounds().intersects(bkR)) { bunker.hp--; spawnExplosion(pb.x, pb.y, Color.GRAY); return true; }
                    return false;
                });
                enemyBullets.removeIf(eb -> {
                    if (eb.bounds().intersects(bkR)) { bunker.hp--; spawnExplosion(eb.x, eb.y + eb.height, Color.GRAY); return true; }
                    return false;
                });
            }
        }

        Rectangle pr = player.bounds();
        Iterator<Bullet> ebIt = enemyBullets.iterator();
        while (ebIt.hasNext()) {
            Bullet eb = ebIt.next();
            if (eb.bounds().intersects(pr)) {
                ebIt.remove();
                spawnExplosion(player.x + player.width/2, player.y + player.height/2, Color.CYAN);
                lives--;
                player.x = 415;
                player.multiShot = 1;
                player.speed = 7;
                if (lives <= 0) {
                    if (score > maxScore) maxScore = score;
                    state = GameState.LOST;
                }
                break;
            }
        }
    }

    private void checkGameState() {
        boolean enemiesExist = false;
        for (Enemy e : enemies) {
            if (e.alive) {
                enemiesExist = true;
                if (e.y + e.height >= player.y - 10) {
                    if (score > maxScore) maxScore = score;
                    state = GameState.LOST;
                    return;
                }
            }
        }
        if (!enemiesExist) {
            level++;
            initLevel();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        drawBackground(g2);
        drawHud(g2);
        
        if (state == GameState.MENU) {
            drawMenu(g2);
        } else {
            drawGame(g2);
            if (state == GameState.WON || state == GameState.LOST) {
                drawEnd(g2, state == GameState.WON ? "YOU WIN" : "GAME OVER");
            }
        }
        g2.dispose();
    }
    
    private void drawBackground(Graphics2D g) {
        g.setColor(new Color(20, 20, 30));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(Color.WHITE);
        for (int i = 0; i < 100; i++) {
            g.fillRect((i*87)%WIDTH, (i*31)%HEIGHT, i%2 + 1, i%2 + 1);
        }
    }
    
    private void drawHud(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, WIDTH, 60);
        g.setColor(new Color(0, 255, 120));
        g.setFont(new Font("Consolas", Font.BOLD, 20));
        g.drawString("Score: " + score, 20, 35);
        g.drawString("High Score: " + maxScore, 180, 35);
        g.drawString("Lives: " + lives, 400, 35);
        g.drawString("Level: " + level, 520, 35);
        g.setFont(new Font("Consolas", Font.PLAIN, 14));
        g.drawString("Move: A/D    Shoot: Space", 680, 35);
    }
    
    private void drawMenu(Graphics2D g) {
        g.setColor(new Color(0, 255, 140));
        g.setFont(new Font("Consolas", Font.BOLD, 64));
        String t = "SPACE INVADERS";
        g.drawString(t, (WIDTH - g.getFontMetrics().stringWidth(t)) / 2, 280);
        
        g.setFont(new Font("Consolas", Font.PLAIN, 28));
        g.setColor(Color.WHITE);
        String s = "Press ENTER to Start";
        g.drawString(s, (WIDTH - g.getFontMetrics().stringWidth(s)) / 2, 380);
    }
    
    private void drawGame(Graphics2D g) {
        g.setColor(new Color(40, 180, 255));
        g.fillRoundRect(player.x, player.y, player.width, player.height, 10, 10);
        g.fillRect(player.x + player.width/2 - 8, player.y - 10, 16, 12);
        
        for (Enemy e : enemies) {
            if (e.alive) {
                g.setColor(e.hp > 1 ? new Color(255, 160, 60) : new Color(255, 60, 100));
                g.fillRoundRect(e.x, e.y, e.width, e.height, 8, 8);
                g.setColor(Color.BLACK);
                g.fillRect(e.x + 8, e.y + 8, 6, 6);
                g.fillRect(e.x + e.width - 14, e.y + 8, 6, 6);
            }
        }
        
        g.setColor(new Color(255, 255, 100));
        for (Bullet b : playerBullets) g.fillRect(b.x, b.y, b.width, b.height);
        g.setColor(new Color(255, 90, 90));
        for (Bullet b : enemyBullets) g.fillRect(b.x, b.y, b.width, b.height);
        
        for (Bunker b : bunkers) {
            if (b.hp > 0) {
                float ratio = (float)b.hp / b.maxHp;
                g.setColor(new Color((int)(200 * (1-ratio)), (int)(80 + ratio*150), 80));
                g.fillRoundRect(b.x, b.y, b.width, b.height, 15, 15);
            }
        }
        
        for (Particle p : particles) {
            g.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), (int)(255 * ((double)p.life/p.maxLife))));
            g.fillRect((int)p.x, (int)p.y, 4, 4);
        }
        
        for (PowerUp p : powerUps) {
            if (p.type == 0) g.setColor(Color.GREEN);
            else if (p.type == 1) g.setColor(Color.YELLOW);
            else g.setColor(Color.CYAN);
            g.fillOval(p.x, p.y, p.width, p.height);
            g.setColor(Color.WHITE);
            g.drawOval(p.x, p.y, p.width, p.height);
        }
    }
    
    private void drawEnd(Graphics2D g, String title) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(title.equals("YOU WIN") ? Color.GREEN : Color.RED);
        g.setFont(new Font("Consolas", Font.BOLD, 70));
        g.drawString(title, (WIDTH - g.getFontMetrics().stringWidth(title))/2, 300);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Consolas", Font.PLAIN, 30));
        String s = "Final Score: " + score;
        g.drawString(s, (WIDTH - g.getFontMetrics().stringWidth(s))/2, 380);
        String s2 = "Press ENTER to Play Again";
        g.drawString(s2, (WIDTH - g.getFontMetrics().stringWidth(s2))/2, 450);
    }
}
