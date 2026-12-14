package objects;

import java.awt.Color;
import java.awt.Graphics2D;

public class Bullet extends GameObject {

    private double dx;
    private double dy;

    private double bulletX;
    private double bulletY;

    private boolean playerBullet;

    private int damage;
    private double bulletSpeed;

    private Color bulletColor = Color.ORANGE;

    // Player and normal enemy bullet
    public Bullet(int x, int y, boolean playerBullet) {

        super(x, y, 6, 14);

        this.playerBullet = playerBullet;

        bulletX = x;
        bulletY = y;

        if (playerBullet) {

            bulletSpeed = 9;

            dx = 0;
            dy = -bulletSpeed;

            damage = 1;

            bulletColor = Color.CYAN;

        } else {

            bulletSpeed = 4;

            dx = 0;
            dy = bulletSpeed;

            damage = 5;

            bulletColor = Color.ORANGE;
        }
    }

    // Normal targeted enemy bullet
    public Bullet(int x, int y,
                  double targetX, double targetY) {

        this(x, y, targetX, targetY,
                4.0, 5, Color.ORANGE, 9);
    }

    // Advanced Boss bullet
    public Bullet(int x, int y,
                  double targetX, double targetY,
                  double speed, int damage,
                  Color color, int size) {

        super(x, y, size, size);

        playerBullet = false;

        bulletX = x;
        bulletY = y;

        bulletSpeed = speed;

        this.damage = damage;

        bulletColor = color;

        double startX = x + width / 2.0;
        double startY = y + height / 2.0;

        double differenceX = targetX - startX;
        double differenceY = targetY - startY;

        double distance = Math.sqrt(
                differenceX * differenceX +
                differenceY * differenceY
        );

        if (distance > 0) {

            dx = (differenceX / distance) * bulletSpeed;

            dy = (differenceY / distance) * bulletSpeed;

        } else {

            dx = 0;
            dy = bulletSpeed;
        }
    }

    @Override
    public void update() {

        bulletX += dx;
        bulletY += dy;

        x = (int) Math.round(bulletX);
        y = (int) Math.round(bulletY);

        if (x < -30 || x > 850 ||
                y < -30 || y > 650) {

            deactivate();
        }
    }

    @Override
    public void draw(Graphics2D g) {

        if (playerBullet) {

            g.setColor(Color.CYAN);

            g.fillRoundRect(
                    x, y, width, height, 5, 5
            );

        } else {

            g.setColor(bulletColor);

            g.fillOval(
                    x, y, width, height
            );

            // Glowing center
            g.setColor(Color.WHITE);

            g.fillOval(
                    x + width / 3,
                    y + height / 3,
                    Math.max(2, width / 3),
                    Math.max(2, height / 3)
            );
        }
    }

    public boolean isPlayerBullet() {
        return playerBullet;
    }

    public int getDamage() {
        return damage;
    }
}