import java.awt.Rectangle;

public class Zombie {
    String name;

    double x;
    double y;
    int size;
    double speed;
    double weight;
    int model;
    double angle = 0;

    double health;
    double maxHealth;
    double damage;

    int attackDelay;
    long lastAttackTime = 0;

    int points;

    double knockbackX = 0;
    double knockbackY = 0;
    double knockbackFriction = 0.85;

    Zombie(String name, double x, double y, int size,
           double speed, double weight, double maxHealth,
           double damage, int attackDelay, int points) {

        this.name = name;
        this.x = x;
        this.y = y;
        this.size = size;
        this.speed = speed;
        this.weight = weight;
        if (Math.random() < 0.5) {
            this.model = 1;
        } else {
            this.model = 2;
        }
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.damage = damage;

        this.attackDelay = attackDelay;
        this.points = points;
    }

    public double getCenterX() {
        return x + size / 2.0;
    }

    public double getCenterY() {
        return y + size / 2.0;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

    public void dealDamage(double amount){
        health -= amount;
    }

    public void attack(Player p){
        if (System.currentTimeMillis() - lastAttackTime >= attackDelay){
            p.dealDamage(damage);
            lastAttackTime = System.currentTimeMillis();
        }
    }

    public void move (NavigationGrid navigationGrid){





        double[] direction = navigationGrid.getZombieDirection(getCenterX(),getCenterY());

        double dx = direction[0];
        double dy = direction[1];

        if (dx != 0 || dy != 0) {
            angle = Math.atan2(dy, dx);
        }

        // Normal movement + temporary knockback movement
                x += dx * speed + knockbackX;
                y += dy * speed + knockbackY;

        // Gradually reduce knockback every game tick
                knockbackX *= knockbackFriction;
                knockbackY *= knockbackFriction;
    }

    public void applyKnockback(double dx, double dy, double force){

        double effectiveForce = force / weight;

        knockbackX += dx * effectiveForce;
        knockbackY += dy * effectiveForce;

    }



}
