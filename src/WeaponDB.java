public class WeaponDB {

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
                        "Assault Rifle", 35, 55,
                        30, 7, 6.5,
                        1,30, 120, 100,
                        2200, true
                );

            case "Sniper":
                return new Weapon(
                        "Sniper", 150, 70,
                        45, 9, 0.1,
                        7,5, 20, 1200,
                        3000, false
                );
            case "Cannon":
                return new Weapon(
                        "Cannon", 25, 75,
                        25, 18, 2.0,
                        60, 3, 15, 1500,
                        3500, false
                );
            case "Paintball":
                return new Weapon(
                        "Paintball", 3, 55,
                        40, 7, 2.5,
                        1,500, 6000, 10,
                        200, true
                );


            default:
                throw new IllegalArgumentException("Unknown weapon: " + id);
        }
    }
}