package game;

import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.KeyStroke;
import javax.swing.AbstractAction;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Set;
import java.util.Random;
import java.util.prefs.Preferences;
import java.util.prefs.BackingStoreException;

import objects.*;

public class GamePanel extends JPanel {

    private final int SCREEN_WIDTH = 800;
    private final int SCREEN_HEIGHT = 600;

    private Player player;
    private Boss boss;

    private ArrayList<Enemy> enemies = new ArrayList<>();
    private ArrayList<Bullet> bullets = new ArrayList<>();
    private ArrayList<Bullet> pendingBullets = new ArrayList<>();

    private Set<String> keys = new HashSet<>();
    private Set<Integer> bossLevelsStarted = new HashSet<>();

    private Timer timer;
    private Random random = new Random();

    // Score System
    private int score = 0;
    private int bestScore = 0;

    private Preferences preferences =
            Preferences.userNodeForPackage(GamePanel.class);

    // Collision and Bullet Hit System
    private int enemyTouchCount = 0;
    private int enemyBulletHitCount = 0;

    private final int MAX_ENEMY_TOUCH = 3;
    private final int MAX_BULLET_HITS = 5;

    // Level System
    private int level = 1;
    private int enemySpawnTimer = 0;
    private int levelUpTimer = 0;
    private boolean gameWon = false;

    private boolean started = false;
    private boolean paused = false;
    private boolean gameOver = false;

    private String gameOverReason = "";

    public GamePanel() {

        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);

        bestScore = preferences.getInt("bestScore", 0);

        setupKeyBindings();

        player = new Player(375, 500);

        timer = new Timer(16, e -> gameLoop());
        timer.start();
    }

    // Keyboard Controls
    private void setupKeyBindings() {

        bindKey("pressed W", "wPressed", () -> keys.add("W"));
        bindKey("released W", "wReleased", () -> keys.remove("W"));

        bindKey("pressed A", "aPressed", () -> keys.add("A"));
        bindKey("released A", "aReleased", () -> keys.remove("A"));

        bindKey("pressed S", "sPressed", () -> keys.add("S"));
        bindKey("released S", "sReleased", () -> keys.remove("S"));

        bindKey("pressed D", "dPressed", () -> keys.add("D"));
        bindKey("released D", "dReleased", () -> keys.remove("D"));

        bindKey("pressed SPACE", "spacePressed", () -> keys.add("SPACE"));
        bindKey("released SPACE", "spaceReleased", () -> keys.remove("SPACE"));

        bindKey("pressed ENTER", "enter", () -> {
            if (!started) {
                startGame();
            }
        });

        bindKey("pressed P", "pause", () -> {
            if (started && !gameOver && !gameWon) {
                paused = !paused;
            }
        });

        bindKey("pressed R", "restart", () -> {
            if (gameOver || gameWon) {
                startGame();
            }
        });
    }

    private void bindKey(String keyStroke, String name, Runnable action) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyStroke), name);

        getActionMap().put(name, new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    public boolean isKeyPressed(String key) {
        return keys.contains(key);
    }

    public void addBullet(Bullet bullet) {
        pendingBullets.add(bullet);
    }

    // Score System
    private void addScore(int points) {

        score += points;

        if (score > bestScore) {

            bestScore = score;

            preferences.putInt("bestScore", bestScore);

            try {
                preferences.flush();
            } catch (BackingStoreException e) {
                e.printStackTrace();
            }
        }
    }

    // Game Over Method
    private void endGame(String reason) {

        gameOver = true;
        gameOverReason = reason;
        keys.clear();
    }

    // Start / Restart
    private void startGame() {

        player = new Player(375, 500);

        enemies.clear();
        bullets.clear();
        pendingBullets.clear();

        boss = null;
        bossLevelsStarted.clear();

        score = 0;
        level = 1;
        enemySpawnTimer = 0;
        levelUpTimer = 0;

        enemyTouchCount = 0;
        enemyBulletHitCount = 0;

        gameOverReason = "";

        started = true;
        paused = false;
        gameOver = false;
        gameWon = false;

        keys.clear();
    }

    // Main Game Loop
    private void gameLoop() {

        if (!started || paused || gameOver || gameWon) {
            repaint();
            return;
        }

        updateGame();
        checkCollisions();
        cleanup();

        repaint();
    }

    // Update Game
    private void updateGame() {

        player.update(this);

        for (Enemy enemy : enemies) {
            enemy.update(this);
        }

        if (boss != null && boss.isActive()) {
            boss.update(this);
        }

        for (Bullet bullet : bullets) {
            bullet.update();
        }

        bullets.addAll(pendingBullets);
        pendingBullets.clear();

        updateLevel();

        handleBoss();

        spawnEnemies();

        if (levelUpTimer > 0) {
            levelUpTimer--;
        }

        if (!player.isActive()) {
            endGame("PLAYER DESTROYED!");
        }
    }

    // Level System
    private void updateLevel() {

        int newLevel = Math.min(10, (score / 100) + 1);

        if (newLevel > level) {

            level = newLevel;

            levelUpTimer = 100;
        }
    }

    // Boss System
    private void handleBoss() {

        // Boss Defeated
        if (boss != null && !boss.isActive()) {

            int defeatedBossLevel = level;

            boss = null;

            addScore(100);

            updateLevel();

            if (defeatedBossLevel == 10) {

                gameWon = true;

                keys.clear();
            }

            return;
        }

        if (boss != null) {
            return;
        }

        // Boss at Level 3, 6 and 10
        if ((level == 3 || level == 6 || level == 10)
                && !bossLevelsStarted.contains(level)) {

            bossLevelsStarted.add(level);

            enemies.clear();

            boss = new Boss(350, 50);
        }
    }

    // Enemy Spawning
    private void spawnEnemies() {

        if (boss != null) {
            return;
        }

        enemySpawnTimer++;

        int spawnDelay = Math.max(25, 90 - ((level - 1) * 6));

        if (enemySpawnTimer >= spawnDelay) {

            int enemyCount = Math.min(4, 1 + ((level - 1) / 3));

            for (int i = 0; i < enemyCount; i++) {

                int x = random.nextInt(SCREEN_WIDTH - 40);

                enemies.add(new Enemy(x, -40 - (i * 45)));
            }

            enemySpawnTimer = 0;
        }
    }

    // Collision Detection
    private void checkCollisions() {

        for (Bullet bullet : bullets) {

            if (!bullet.isActive()) {
                continue;
            }

            if (bullet.isPlayerBullet()) {

                // Player Bullet Hits Enemy
                for (Enemy enemy : enemies) {

                    if (enemy.isActive()
                            && bullet.getBounds().intersects(enemy.getBounds())) {

                        enemy.takeDamage(bullet.getDamage());

                        bullet.deactivate();

                        if (!enemy.isActive()) {
                            addScore(10);
                        }

                        break;
                    }
                }

                // Player Bullet Hits Boss
                if (boss != null && boss.isActive()
                        && bullet.isActive()
                        && bullet.getBounds().intersects(boss.getBounds())) {

                    boss.takeDamage(bullet.getDamage());

                    bullet.deactivate();
                }

            } else {

                // Enemy Bullet Hits Player
                if (player.isActive()
                        && bullet.getBounds().intersects(player.getBounds())) {

                    enemyBulletHitCount++;

                    bullet.deactivate();

                    if (enemyBulletHitCount >= MAX_BULLET_HITS) {

                        endGame("HIT BY 5 ENEMY BULLETS!");

                        return;
                    }
                }
            }
        }

        // Red Enemy Collision
        for (Enemy enemy : enemies) {

            if (enemy.isActive()
                    && player.isActive()
                    && enemy.getBounds().intersects(player.getBounds())) {

                enemyTouchCount++;

                enemy.deactivate();

                if (enemyTouchCount >= MAX_ENEMY_TOUCH) {

                    endGame("TOUCHED 3 ENEMIES!");

                    return;
                }
            }
        }

        // Boss Body Collision
        if (boss != null && boss.isActive()
                && player.isActive()
                && boss.getBounds().intersects(player.getBounds())) {

            player.takeDamage(15);

            if (!player.isActive()) {

                endGame("BOSS DESTROYED YOU!");
            }
        }
    }

    // Cleanup
    private void cleanup() {

        Iterator<Enemy> enemyIterator = enemies.iterator();

        while (enemyIterator.hasNext()) {

            if (!enemyIterator.next().isActive()) {

                enemyIterator.remove();
            }
        }

        Iterator<Bullet> bulletIterator = bullets.iterator();

        while (bulletIterator.hasNext()) {

            if (!bulletIterator.next().isActive()) {

                bulletIterator.remove();
            }
        }
    }

    // Drawing
    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics;

        // Start Screen
        if (!started) {

            drawCentered(g, "SPACE SHOOTER",
                    200, 40, Color.CYAN);

            drawCentered(g, "Best Score: " + bestScore,
                    270, 25, Color.YELLOW);

            drawCentered(g, "Press ENTER to Start",
                    330, 22, Color.WHITE);

            drawCentered(g, "WASD = Move | SPACE = Shoot",
                    375, 18, Color.GRAY);

            return;
        }

        player.draw(g);

        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }

        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        if (boss != null && boss.isActive()) {
            boss.draw(g);
        }

        drawHUD(g);

        // Level Up Animation
        if (levelUpTimer > 0 && !gameOver && !gameWon) {

            drawCentered(g, "LEVEL " + level,
                    250, 42, Color.CYAN);

            drawCentered(g, "GET READY!",
                    290, 20, Color.YELLOW);
        }

        // Pause Screen
        if (paused) {

            drawCentered(g, "PAUSED",
                    300, 40, Color.YELLOW);
        }

        // Game Over Screen
        if (gameOver) {

            drawCentered(g, "GAME OVER",
                    230, 45, Color.RED);

            drawCentered(g, gameOverReason,
                    275, 20, Color.ORANGE);

            drawCentered(g, "Final Score: " + score,
                    325, 25, Color.WHITE);

            drawCentered(g, "Best Score: " + bestScore,
                    365, 25, Color.CYAN);

            if (score >= bestScore && score > 0) {

                drawCentered(g, "NEW HIGH SCORE!",
                        405, 22, Color.YELLOW);
            }

            drawCentered(g, "Press R to Restart",
                    455, 20, Color.YELLOW);
        }

        // You Win Screen
        if (gameWon) {

            drawCentered(g, "YOU WIN!",
                    230, 50, Color.GREEN);

            drawCentered(g, "FINAL BOSS DEFEATED!",
                    285, 24, Color.YELLOW);

            drawCentered(g, "Final Score: " + score,
                    345, 25, Color.WHITE);

            drawCentered(g, "Best Score: " + bestScore,
                    385, 25, Color.CYAN);

            drawCentered(g, "Press R to Play Again",
                    455, 20, Color.YELLOW);
        }
    }

    // HUD

private void drawHUD(Graphics2D g) {

    g.setRenderingHint(
        java.awt.RenderingHints.KEY_ANTIALIASING,
        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
    );

    // LEFT PANEL - SCORE & LEVEL
    g.setColor(new Color(10, 15, 30, 125));
    g.fillRoundRect(15, 10, 175, 65, 12, 12);

    g.setColor(new Color(0, 220, 255, 180));
    g.fillRoundRect(15, 10, 3, 65, 3, 3);

    // Score
    g.setFont(new Font("Arial", Font.BOLD, 11));
    g.setColor(new Color(180, 210, 230));
    g.drawString("SCORE", 27, 27);

    g.setFont(new Font("Arial", Font.BOLD, 19));
    g.setColor(Color.WHITE);
    g.drawString(String.valueOf(score), 27, 48);

    // Level
    g.setFont(new Font("Arial", Font.BOLD, 11));
    g.setColor(new Color(180, 210, 230));
    g.drawString("LEVEL", 110, 27);

    g.setFont(new Font("Arial", Font.BOLD, 17));
    g.setColor(Color.CYAN);
    g.drawString(level + "/10", 110, 48);

    // Best Score
    g.setFont(new Font("Arial", Font.BOLD, 10));
    g.setColor(new Color(255, 215, 80));
    g.drawString("BEST: " + bestScore, 27, 65);


    // RIGHT PANEL - DAMAGE STATUS
    g.setColor(new Color(25, 10, 25, 125));
    g.fillRoundRect(650, 10, 135, 65, 12, 12);

    g.setColor(new Color(255, 70, 90, 180));
    g.fillRoundRect(782, 10, 3, 65, 3, 3);

    // Enemy Touch
    g.setFont(new Font("Arial", Font.BOLD, 10));
    g.setColor(new Color(255, 160, 160));
    g.drawString("ENEMY TOUCH", 660, 27);

    g.setFont(new Font("Arial", Font.BOLD, 17));
    g.setColor(Color.RED);
    g.drawString(
        enemyTouchCount + "/" + MAX_ENEMY_TOUCH,
        660, 45
    );

    // Bullet Hits
    g.setFont(new Font("Arial", Font.BOLD, 10));
    g.setColor(new Color(255, 210, 140));
    g.drawString("BULLET HITS", 720, 27);

    g.setFont(new Font("Arial", Font.BOLD, 17));
    g.setColor(Color.ORANGE);
    g.drawString(
        enemyBulletHitCount + "/" + MAX_BULLET_HITS,
        720, 45
    );

    // Boss Health
    if (boss != null && boss.isActive()) {

        g.setFont(new Font("Arial", Font.BOLD, 10));
        g.setColor(Color.PINK);
        g.drawString("BOSS HP", 660, 59);

        int hp = Math.max(0, Math.min(150, boss.getHealth()));

        // Background Bar
        g.setColor(new Color(100, 100, 100, 150));
        g.fillRoundRect(660, 64, 115, 6, 6, 6);

        // Health Bar
        g.setColor(new Color(255, 45, 90));
        g.fillRoundRect(
            660, 64,
            (int)(115 * (hp / 150.0)),
            6, 6, 6
        );
    }

    g.setFont(new Font("Arial", Font.PLAIN, 13));
}

    // Center Text
    private void drawCentered(Graphics2D g, String text,
                              int y, int size, Color color) {

        g.setFont(new Font("Arial", Font.BOLD, size));

        g.setColor(color);

        int textWidth = g.getFontMetrics().stringWidth(text);

        g.drawString(text,
                (SCREEN_WIDTH - textWidth) / 2,
                y);
    }

    public Player getPlayer() {
        return player;
    }
}