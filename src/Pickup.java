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

        switch(type){
            case "ammo":
                size = 44;
                break;
            case"medkit":
                size = 44;
                break;
            case"weapon":
                size = 64;
                break;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

    public void collect(Player player){
        switch(type){
            case "ammo":
                player.replenishAmmo();
                break;
            case"medkit":
                player.heal(player.maxHealth*0.7);
                break;
            case"weapon":
                String w = WeaponDB.getRandomWeapon(player);
                if(w != null){
                    player.addWeapon(w);
                }

                break;
            }

    }


}
