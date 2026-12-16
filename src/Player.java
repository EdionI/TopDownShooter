import java.util.ArrayList;
import java.awt.Rectangle;

public class Player {
    double x;
    double y;
    int size = 40;
    double baseSpeed = 5;
    double health = 80;
    double maxHealth = 100;
    double weight = 5;
    ArrayList<Weapon> weapons = new ArrayList<>();
    Weapon equippedWeapon;

    Player(double x, double y){
        this.x = x;
        this.y = y;

        addWeapon("Pistol");
        addWeapon("Assault Rifle");
        addWeapon("Paintball");
        equippedWeapon = weapons.getFirst();
    }


    public double getCenterX() {
        return x + size / 2.0;
    }

    public double getCenterY() {
        return y + size / 2.0;
    }

    public void addWeapon(String id) {
        weapons.add(WeaponDB.getWeapon(id));
    }
    public void cycleWeapon(){
        if (weapons.isEmpty()) {
            return;
        }
        if (equippedWeapon.reloading){
            equippedWeapon.reloading = false;
        }

        int currentIndex = weapons.indexOf(equippedWeapon);
        int nextIndex = currentIndex + 1;
        if (nextIndex >= weapons.size()) {
            nextIndex = 0;
        }
        equippedWeapon = weapons.get(nextIndex);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

    public void replenishAmmo(){
        for (Weapon w: weapons){
            w.reserveAmmo = w.maxReserveAmmo;
            w.currentAmmo = w.magazineSize;
        }
    }
    public void heal(double amount){
        health += amount;
        if (health > maxHealth){
            health = maxHealth;
        }
    }

    public void dealDamage(double amount){
        health -= amount;
        if (health < 0 ){
            health = 0;
        }
    }

}
