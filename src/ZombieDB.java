public class ZombieDB {
    public static Zombie spawnZombie(String name, double x, double y){
        switch (name){
            case "normal":
                return new Zombie("normal", x, y, 40, 2.1, 1, 100,20, 2000, 20);

            case "runner":
                return new Zombie("runner", x, y, 30, 3.2, 0.6, 50, 10, 1500, 30);

            case "heavy":
                return new Zombie("heavy", x, y, 65, 1.2, 8.0, 400, 40, 3000, 80);

            default:
                throw new IllegalArgumentException("Unknown Zombie: " + name);
        }
    }
}
