public class ZombieDB {
    public static Zombie spawnZombie(String name, double x, double y){
        switch (name){
            case "normal":
                return new Zombie("normal", x, y, 40, 2.5, 1, 100,30, 2000, 20);

            case "runner":
                return new Zombie("runner", x, y, 30, 4.2, 0.6, 50, 15, 1500, 30);

            case "heavy":
                return new Zombie("heavy", x, y, 65, 1.2, 8.0, 400, 50, 3000, 80);

            default:
                throw new IllegalArgumentException("Unknown Zombie: " + name);
        }
    }
}
