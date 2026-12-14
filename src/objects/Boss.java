package objects;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import game.GamePanel;

public class Boss extends GameObject {

    private int health = 150;
    private final int maxHealth = 150;

    private int speed = 4;
    private int direction = 1;

    private int shootCooldown = 70;
    private int attackMode = 0;

    private int animation = 0;

    public Boss(int x, int y) {
        super(x, y, 120, 75);
    }

    public void update(GamePanel panel) {

        animation++;

        // Boss Movement
        x += speed * direction;

        if (x <= 0) {
            x = 0;
            direction = 1;
        }

        if (x + width >= panel.getWidth()) {
            x = panel.getWidth() - width;
            direction = -1;
        }

        // Shooting Cooldown
        if (shootCooldown > 0) {
            shootCooldown--;
        }

        if (shootCooldown <= 0) {

            Rectangle playerBounds =
                    panel.getPlayer().getBounds();

            double targetX = playerBounds.getCenterX();
            double targetY = playerBounds.getCenterY();

            double startX = x + width / 2.0;
            double startY = y + height;

            // Different Attack Patterns
            switch (attackMode) {

                case 0:
                    aimedAttack(panel, startX, startY,
                            targetX, targetY);
                    shootCooldown = 65;
                    break;

                case 1:
                    tripleAttack(panel, startX, startY,
                            targetX, targetY);
                    shootCooldown = 85;
                    break;

                case 2:
                    spreadAttack(panel, startX, startY,
                            targetX, targetY);
                    shootCooldown = 100;
                    break;

                case 3:
                    rapidAttack(panel, startX, startY,
                            targetX, targetY);
                    shootCooldown = 55;
                    break;
            }

            attackMode++;

            if (attackMode > 3) {
                attackMode = 0;
            }
        }
    }

    // Attack 1: Accurate Aimed Shot
    private void aimedAttack(
            GamePanel panel,
            double sx, double sy,
            double tx, double ty) {

        panel.addBullet(
                new Bullet(
                        (int) sx, (int) sy,
                        tx, ty,
                        5.5, 8, Color.ORANGE, 12
                )
        );
    }

    // Attack 2: Triple Shot
    private void tripleAttack(
            GamePanel panel,
            double sx, double sy,
            double tx, double ty) {

        for (int i = -1; i <= 1; i++) {

            panel.addBullet(
                    new Bullet(
                            (int) sx, (int) sy,
                            tx + (i * 65), ty,
                            5.0, 6, Color.MAGENTA, 11
                    )
            );
        }
    }

    // Attack 3: Seven Bullet Spread
    private void spreadAttack(
            GamePanel panel,
            double sx, double sy,
            double tx, double ty) {

        for (int i = -3; i <= 3; i++) {

            panel.addBullet(
                    new Bullet(
                            (int) sx, (int) sy,
                            tx + (i * 65), ty,
                            5.5, 5, Color.RED, 10
                    )
            );
        }
    }

    // Attack 4: Rapid Double Shot
    private void rapidAttack(
            GamePanel panel,
            double sx, double sy,
            double tx, double ty) {

        panel.addBullet(
                new Bullet(
                        (int) (sx - 20), (int) sy,
                        tx, ty,
                        6.0, 7, Color.YELLOW, 12
                )
        );

        panel.addBullet(
                new Bullet(
                        (int) (sx + 20), (int) sy,
                        tx, ty,
                        6.0, 7, Color.YELLOW, 12
                )
        );
    }

    @Override
    public void update() {
    }

    @Override
    public void draw(Graphics2D g) {

        // Boss Body
        g.setColor(new Color(130, 0, 160));

        g.fillRoundRect(x, y, width, height, 25, 25);

        // Boss Outline
        g.setColor(Color.RED);

        g.drawRoundRect(x, y, width, height, 25, 25);

        // Eyes
        g.setColor(Color.WHITE);

        g.fillOval(x + 25, y + 22, 18, 18);
        g.fillOval(x + 77, y + 22, 18, 18);

        // Eye Center
        g.setColor(Color.RED);

        g.fillOval(x + 30, y + 27, 8, 8);
        g.fillOval(x + 82, y + 27, 8, 8);

        // Boss Energy Core
        g.setColor(Color.CYAN);

        g.fillOval(x + 50, y + 48, 20, 20);

        // HP Bar Background
        g.setColor(Color.DARK_GRAY);

        g.fillRect(x, y - 15, width, 8);

        // HP Bar
        g.setColor(Color.RED);

        int hpWidth = (int)
                (width * (health / (double) maxHealth));

        g.fillRect(x, y - 15, hpWidth, 8);

        g.setColor(Color.WHITE);

        g.drawRect(x, y - 15, width, 8);
    }

    public void takeDamage(int damage) {

        health -= damage;

        if (health <= 0) {

            health = 0;

            deactivate();
        }
    }

    public int getHealth() {
        return health;
    }
}