
package objects;

import java.awt.Color;
import java.awt.Graphics2D;
import game.GamePanel;

public class Player extends GameObject {

    private int health = 100;
    private int speed = 5;
    private int shootCooldown = 0;
    private int invulnerability = 0;

    public Player(int x, int y) {
        super(x, y, 45, 45);
    }

    public void update(GamePanel panel) {

        // Movement
        if (panel.isKeyPressed("W")) y -= speed;
        if (panel.isKeyPressed("S")) y += speed;
        if (panel.isKeyPressed("A")) x -= speed;
        if (panel.isKeyPressed("D")) x += speed;

        // Keep player inside screen
        x = Math.max(0, Math.min(x, panel.getWidth() - width));
        y = Math.max(0, Math.min(y, panel.getHeight() - height));

        // Automatic shooting
        if (shootCooldown > 0) {
            shootCooldown--;
        }

        if (shootCooldown == 0) {
            panel.addBullet(
                new Bullet(x + width / 2 - 3, y, true)
            );

            shootCooldown = 10;
        }

        // Temporary protection after taking damage
        if (invulnerability > 0) {
            invulnerability--;
        }
    }

    @Override
    public void update() {
    }

    @Override
    public void draw(Graphics2D g) {

        if (invulnerability > 0 && invulnerability % 6 < 3) {
            return;
        }

        // Spaceship body
        g.setColor(Color.CYAN);

        int[] xPoints = {
            x + width / 2,
            x,
            x + width
        };

        int[] yPoints = {
            y,
            y + height,
            y + height
        };

        g.fillPolygon(xPoints, yPoints, 3);

        // Cockpit
        g.setColor(Color.WHITE);
        g.fillOval(x + 17, y + 15, 11, 13);
    }

    public void takeDamage(int damage) {

        if (invulnerability > 0) {
            return;
        }

        health -= damage;
        invulnerability = 50;

        if (health <= 0) {
            health = 0;
            deactivate();
        }
    }

    public int getHealth() {
        return health;
    }

    public int getCenterX() {
        return x + width / 2;
    }

    public int getCenterY() {
        return y + height / 2;
    }
}
