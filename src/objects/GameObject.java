
package objects;

import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class GameObject {

    protected int x, y;
    protected int width, height;
    protected boolean active = true;

    public GameObject(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void update();

    public abstract void draw(Graphics2D g);

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }
}
