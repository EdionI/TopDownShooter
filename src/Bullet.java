import java.awt.*;

public class Bullet {

    double x;
    double y;
    double dx;
    double dy;
    double speed = 15;
    int size = 8;
    int damage;
    double knockback;

    Bullet(double x, double y, double dx, double dy,
           double speed, int size, int damage, double knockback) {

        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.speed = speed;
        this.size = size;
        this.damage = damage;
        this.knockback = knockback;
    }

    public void move(){
        x += dx * speed;
        y += dy * speed;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

}
