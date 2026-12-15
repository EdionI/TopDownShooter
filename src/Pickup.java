import java.awt.Rectangle;

public class Pickup {
    double x;
    double y;
    int size = 25;
    String type; // "ammo", "health", "weapon"

    Pickup(double x, double y, String type){
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

    public void collect(Player player){
        switch(type){
            case "ammo":
                player.replenishAmmo();
                break;
            case"health":
                player.heal(player.maxHealth*0.7);
                break;
            }
    }


}
