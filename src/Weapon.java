public class Weapon {
    String name;
    int damage;
    double barrelLength;
    double bulletSpeed;
    int bulletSize;
    double spread;
    double knockback;

    int magazineSize;
    int currentAmmo;
    int reserveAmmo;
    int maxReserveAmmo;

    int fireDelay;
    int reloadTime;
    boolean automatic;

    boolean reloading = false;
    long reloadStartTime;

    long lastShotTime = 0;



    Weapon(String name, int damage, double barrelLength,
           double bulletSpeed, int bulletSize, double spread, double knockback,
           int magazineSize, int reserveAmmo, int fireDelay,
           int reloadTime, boolean automatic) {

        this.name = name;
        this.damage = damage;
        this.barrelLength = barrelLength;
        this.bulletSpeed = bulletSpeed;
        this.bulletSize = bulletSize;
        this.spread = spread;
        this.knockback = knockback;

        this.magazineSize = magazineSize;
        this.currentAmmo = magazineSize;
        this.reserveAmmo = reserveAmmo;
        this.maxReserveAmmo = reserveAmmo;

        this.fireDelay = fireDelay;
        this.reloadTime = reloadTime;
        this.automatic = automatic;
    }

    public Bullet shoot(double x, double y, double dx, double dy){
        if (currentAmmo <= 0 || reloading || System.currentTimeMillis() - lastShotTime < fireDelay) {
            return null;
        }

        currentAmmo--;

        lastShotTime = System.currentTimeMillis();

        //spread implementation
        double angle = Math.atan2(dy, dx);
        double deviation = (Math.random() * 2 - 1) * spread;
        angle += Math.toRadians(deviation);
        dx = Math.cos(angle);
        dy = Math.sin(angle);

        return(new Bullet(x,y,dx,dy,bulletSpeed,bulletSize,damage,knockback));
    }

    public void reload(){
        if (reloading || currentAmmo == magazineSize || reserveAmmo <= 0){
            return;
        }

        reloading = true;
        reloadStartTime=System.currentTimeMillis();

    }




    public void update(){
        if (reloading){
            if (System.currentTimeMillis() - reloadStartTime >= reloadTime){
                int neededAmmo = magazineSize - currentAmmo;
                int ammoToLoad = Math.min(neededAmmo, reserveAmmo);

                currentAmmo += ammoToLoad;
                reserveAmmo -= ammoToLoad;

                reloading = false;
            }
        }


    }
}
