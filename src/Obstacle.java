import java.awt.Rectangle;

public class Obstacle {
    double x;
    double y;
    int width;
    int height;

    Obstacle(double x, double y, int width, int height){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }
}
