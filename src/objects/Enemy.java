
package objects;

import java.awt.Color;
import java.awt.Graphics2D;
import game.GamePanel;

public class Enemy extends GameObject {

    private int speed = 2;
    private int health = 2;
    private int shootCooldown = 120;

    public Enemy(int x, int y) {
        super(x, y, 40, 40);
    }

    public void update(GamePanel panel) {

        // Enemy movement
        y += speed;

        // Shooting cooldown
        if (shootCooldown > 0) {
            shootCooldown--;
        }

        // Aim and shoot toward player
        if (shootCooldown == 0 && panel.getPlayer().isActive()) {

            Player player = panel.getPlayer();

            double targetX = player.getCenterX();
            double targetY = player.getCenterY();

            panel.addBullet(
                new Bullet(
                    x + width / 2,
                    y + height,
                    targetX,
                    targetY
                )
            );

            shootCooldown = 120;
        }

        // Remove enemy outside screen
        if (y > panel.getHeight()) {
            deactivate();
        }
    }

    @Override
    public void update() {
    }

    @Override
    public void draw(Graphics2D g) {

        g.setColor(Color.RED);
        g.fillOval(x, y, width, height);

        g.setColor(Color.WHITE);
        g.fillOval(x + 9, y + 10, 7, 7);
        g.fillOval(x + 24, y + 10, 7, 7);
    }

    public void takeDamage(int damage) {
        health -= damage;

        if (health <= 0) {
            deactivate();
        }
    }

    public int getHealth() {
        return health;
    }
}
