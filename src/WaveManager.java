import java.awt.*;
import java.util.ArrayList;

public class WaveManager {
    int waveNumber;
    int difficulty;

    int zombiesToSpawn;
    int zombiesSpawned;

    int spawnDelay;
    long lastSpawnTime = 0;

    boolean waveActive;
    int waveDelay = 3000;
    long lastWaveEndTime;


    WaveManager(int waveNumber, int difficulty) {
        this.waveNumber = waveNumber;
        this.difficulty = difficulty;
        waveActive = true;
        zombiesToSpawn = waveNumber * difficulty * 5;
        spawnDelay = 3000 / difficulty;

    }

    public void update(ArrayList<Zombie> zombies, NavigationGrid navigationGrid, Rectangle cameraView, Runnable onNewWave) {
        if (waveActive) {

            if (System.currentTimeMillis() - lastSpawnTime < spawnDelay) {
                return;
            }

            if (zombiesSpawned < zombiesToSpawn) {

                double random = Math.random();
                String type;

                if (random < 0.7) {
                    type = "normal";
                } else if (random < 0.9) {
                    type = "runner";
                } else {
                    type = "heavy";
                }

                Zombie z = spawnZombie(type, navigationGrid, cameraView);
                if (z != null) {
                    zombies.add(z);
                    zombiesSpawned++;
                    lastSpawnTime = System.currentTimeMillis();
                }

            } else if (zombies.size() <= 0) {
                waveActive = false;
                lastWaveEndTime = System.currentTimeMillis();
                zombiesToSpawn = 0;
                zombiesSpawned = 0;
            }
        } else if (System.currentTimeMillis() - lastWaveEndTime > waveDelay) {
            waveActive = true;
            waveNumber++;
            zombiesToSpawn += waveNumber * difficulty * 5;
            onNewWave.run();
        }
    }

    private Zombie spawnZombie(String name, NavigationGrid navigationGrid, Rectangle cameraView) {

        int cellSize = navigationGrid.cellSize;

        for (int i = 0; i < 100; i++) {

            int cellX = (int) (Math.random() * navigationGrid.columns);
            int cellY = (int) (Math.random() * navigationGrid.rows);

            if (navigationGrid.blocked[cellX][cellY] ||
                    navigationGrid.weight[cellX][cellY] != 1.0 ||
                    Double.isInfinite(navigationGrid.cost[cellX][cellY])) {
                continue;
            }


            Zombie z = ZombieDB.spawnZombie(
                    name, cellX * cellSize, cellY * cellSize
            );

            // Reject the zombie if any part of it is visible
            if (cameraView.intersects(z.getBounds())) {
                continue;
            }
            // Reject if a bigger zombie tries to spawn outside map

            int padding = 15;
            if (z.x + z.size + padding > navigationGrid.columns * cellSize ||
                    z.y + z.size + padding > navigationGrid.rows * cellSize ||
                    z.x - padding < 0 ||
                    z.y - padding < 0) {

                continue;
            }


            return z;
        }
        return null;


    }

}