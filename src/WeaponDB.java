import java.util.ArrayList;

public class WeaponDB {
    static String[] weaponNames = {
            "Pistol", "Assault Rifle", "Sniper", "Cannon", "Paintball"
    };

    public static Weapon getWeapon(String id) {

        switch (id) {
            case "Pistol":
                return new Weapon(
                        "Pistol", 25, 35,
                        20, 6, 1.5,
                        0.5,12, 60, 300,
                        1500, false
                );

            case "Assault Rifle":
                return new Weapon(
                        "Assault Rifle", 35, 60,
                        30, 7, 6.5,
                        1,30, 160, 100,
                        2200, true
                );

            case "Sniper":
                return new Weapon(
                        "Sniper", 150, 70,
                        25, 9, 0.1,
                        7,5, 20, 1200,
                        3000, false
                );
            case "Cannon":
                return new Weapon(
                        "Cannon", 90, 75,
                        10, 18, 2.0,
                        60, 1, 15, 2000,
                        3500, false
                );
            case "Paintball":
                return new Weapon(
                        "Paintball", 4, 60,
                        20, 7, 2.5,
                        1,500, 999, 10,
                        200, true
                );


            default:
                throw new IllegalArgumentException("Unknown weapon: " + id);
        }
    }

    public static String getRandomWeapon(Player player){
        ArrayList<String> availableWeapons = new ArrayList<>();

        for (String name : weaponNames) {
            boolean owned = false;

            for (Weapon w : player.weapons) {
                if (w.name.equals(name)) {
                    owned = true;
                    break;
                }
            }

            if (!owned) {
                availableWeapons.add(name);
            }
        }
        if (availableWeapons.isEmpty()) {
            return null;
        }

        int index = (int) (Math.random() * availableWeapons.size());

        return availableWeapons.get(index);
    }

}