import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.ArrayList;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;

public class Loja extends JPanel implements KeyListener, ActionListener, MouseMotionListener, MouseListener, MouseWheelListener {

    boolean movingUp = false;
    boolean movingRight = false;
    boolean movingDown = false;
    boolean movingLeft = false;
    boolean shooting = false;
    boolean toggleNavView = false;
    int worldWidth = 3000;
    int worldHeight = 2400;
    NavigationGrid navigationGrid = new NavigationGrid(worldWidth,worldHeight);
    double cameraX = 0;
    double cameraY = 0;
    int mouseX = 0;
    int mouseY = 0;
    int points = 0;
    int pickupLimit = 10;
    double pickupSpawnOdds = 0.1;
    Player player = new Player(1000, 800);
    ArrayList<Bullet> bullets = new ArrayList<>();
    ArrayList<Pickup> pickups = new ArrayList<>();
    ArrayList<Zombie> zombies = new ArrayList<>();
    ArrayList<Obstacle> obstacles = new ArrayList<>();
    WaveManager waveManager = new WaveManager(1,2);


    BufferedImage mapImage;
    HashMap<String, BufferedImage> pickupImages = new HashMap<>();
    HashMap<String, BufferedImage> uiImages = new HashMap<>();
    HashMap<String, BufferedImage> humanoids = new HashMap<>();
    HashMap<String, BufferedImage> equipped = new HashMap<>();
    HashMap<String, BufferedImage> weapons = new HashMap<>();

    private Font hudFont;



    Timer timer;

    Loja() {
        readImages();
        setBackground(Color.DARK_GRAY);
        setFocusable(true);
        addKeyListener(this);
        addMouseMotionListener(this);
        addMouseListener(this);
        addMouseWheelListener(this);
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));



        try {
            hudFont = Font.createFont(
                    Font.TRUETYPE_FONT,
                    new File("assets/fonts/Oswald-Bold.ttf")
            );
        } catch (IOException | FontFormatException e) {
            hudFont = new Font("Arial", Font.BOLD, 24);
        }

        pickups.add(new Pickup(2200, 1800, "weapon"));
        pickups.add(new Pickup(2100, 1800, "medkit"));
        pickups.add(new Pickup(2000, 1800, "ammo"));

//        zombies.add(ZombieDB.spawnZombie("normal", 1300, 900));
//        zombies.add(ZombieDB.spawnZombie("runner", 1000, 900));
//        zombies.add(ZombieDB.spawnZombie("heavy", 1300, 1900));

        worldBuilder();

        //obstacles.add(new Obstacle(450, 800, 150, 350));
        //obstacles.add(new Obstacle(132, 364, 260, 150));

        navigationGrid.updateBlockedCells(obstacles);
        navigationGrid.updateWeights(obstacles);



        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updatePlayer();
        checkPlayerCollisions();
        updateCamera();
        updateBullets();
        checkBulletCollisions();
        updateZombies();
        updateWeapon();
        updatePickups();
        navigationGrid.generateDistanceField(player.getCenterX(), player.getCenterY());
        updateWave();



        repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (player.health <= 0){
            g.setColor(Color.BLACK);
            g.fillRect(0,0,2000,2000);
            g.setColor(new Color(170, 0, 0));
            g.setFont(new Font("Serif", Font.BOLD, 80));
            g.drawString("YOU DIED", 400, 500);
            g.setFont(new Font("Serif", Font.BOLD, 30));
            g.drawString("SCORE: "+points, 400, 550);
        }
        else {

            drawWorld(g);

            if (toggleNavView) {
                drawObstacles(g);
                drawNavTest(g);
            }


            drawBullets(g);

            drawPickups(g);
            drawZombies(g);
            drawWeapon(g);
            drawPlayer(g);

            drawHUD(g);

        }
    }


    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) {
            movingUp = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_S) {
            movingDown = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_A) {
            movingLeft = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_D) {
            movingRight = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_R) {
            player.equippedWeapon.reload();
        }
        if (e.getKeyCode() == KeyEvent.VK_O){
            toggleNavView = !toggleNavView;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) {
            movingUp = false;
        }

        if (e.getKeyCode() == KeyEvent.VK_S) {
            movingDown = false;
        }

        if (e.getKeyCode() == KeyEvent.VK_A) {
            movingLeft = false;
        }

        if (e.getKeyCode() == KeyEvent.VK_D) {
            movingRight = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }


    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override
    public void mousePressed(MouseEvent e) {


        if (e.getButton() == MouseEvent.BUTTON1) {

            shooting = true;
            shootPlayerWeapon();

        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {

            shooting = false;

        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        player.cycleWeapon();
    }


    public static void main(String[] args) {

        JFrame dritarja = new JFrame("TopDown Shooter");

        Loja loja = new Loja();

        dritarja.add(loja);
        dritarja.setSize(1200, 960);
        dritarja.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        dritarja.setResizable(false);
        dritarja.setLocationRelativeTo(null);
        dritarja.setVisible(true);

    }


    private void updatePlayer() {
        double currentspeed = player.baseSpeed;
        if ((movingUp || movingDown) && (movingLeft || movingRight)) {
            currentspeed = currentspeed / Math.sqrt(2);
        }
        double oldX = player.x;
        double oldY = player.y;

        if (movingUp) {
            player.y -= currentspeed;
        }
        if (movingDown) {
            player.y += currentspeed;
        }
        if (movingRight) {
            player.x += currentspeed;
        }
        if (movingLeft) {
            player.x -= currentspeed;
        }

        if (player.x < 0) {
            player.x = 0;
        }
        if (player.x > worldWidth - player.size) {
            player.x = worldWidth - player.size;
        }
        if (player.y < 0) {
            player.y = 0;
        }
        if (player.y > worldHeight - player.size) {
            player.y = worldHeight - player.size;
        }
        resolvePlayerZombieCollisions(player);
        if (checkObsticleCollision(player.getBounds()) != null){
            player.x = oldX;
            player.y = oldY;
        }
//
//        for(Zombie z: zombies){
//            if (player.getBounds().intersects(z.getBounds())){
//                player.x = oldX;
//                player.y = oldY;
//                z.attack(player);
//                break;
//
//         }


    }

    private void checkPlayerCollisions() {
        for (Zombie z : zombies) {
            if (player.getBounds().intersects(z.getBounds())) {
                z.attack(player);
            }
        }
    }

    private void updateCamera() {
        cameraX = player.getCenterX() - getWidth() / 2.0;
        cameraY = player.getCenterY() - getHeight() / 2.0;

        if (cameraX < 0) {
            cameraX = 0;
        }
        if (cameraY < 0) {
            cameraY = 0;
        }

        if (cameraX > worldWidth - getWidth()) {
            cameraX = worldWidth - getWidth();
        }
        if (cameraY > worldHeight - getHeight()) {
            cameraY = worldHeight - getHeight();
        }
    }

    private void updateBullets() {
        for (Bullet bullet : bullets) {
            bullet.move();
        }

        bullets.removeIf(bullet ->
                bullet.x < 0 ||
                        bullet.y < 0 ||
                        bullet.x > worldWidth ||
                        bullet.y > worldHeight
        );
    }

    private void checkBulletCollisions() {

        for (int y = bullets.size() - 1; y >= 0; y--) {
            Bullet bullet = bullets.get(y);
            boolean removed = false;
            for (int i = zombies.size() - 1; i >= 0; i--) {
                Zombie z = zombies.get(i);

                if (bullet.getBounds().intersects(z.getBounds())) {
                    z.dealDamage(bullet.damage);
                    z.applyKnockback(bullet.dx, bullet.dy, bullet.knockback);
                    bullets.remove(y);
                    removed = true;
                    break;
                }
            }
            if (removed){
                continue;
            }
            if(checkObsticleCollision(bullet.getBounds()) != null){
                bullets.remove(y);
                break;

            }

        }

    }

    private void updateWeapon() {

        player.equippedWeapon.update();
        if (shooting && player.equippedWeapon.automatic) {
            shootPlayerWeapon();
        }
    }

    private void updatePickups() {
        for (int i = pickups.size() - 1; i >= 0; i--) {
            Pickup p = pickups.get(i);

            if (player.getBounds().intersects(p.getBounds())) {
                p.collect(player);
                pickups.remove(i);
            }
        }
    }

    private void updateZombies() {

        for (int i = zombies.size() - 1; i >= 0; i--) {
            Zombie z = zombies.get(i);

            if (z.health <= 0) {
                points += z.points;

                double random = Math.random();
                if (random < pickupSpawnOdds) {
                    System.out.println("spawnedPickup");
                    spawnRandomPickup(z.x, z.y);
                }
                zombies.remove(i);

            } else {
                double oldX = z.x;
                double oldY = z.y;
                z.move(navigationGrid);
                resolveZombieCollisions(z);

                if (z.x < 0) {
                    z.x = 0;
                }

                if (z.x > worldWidth - z.size) {
                    z.x = worldWidth - z.size;
                }

                if (z.y < 0) {
                    z.y = 0;
                }

                if (z.y > worldHeight - z.size) {
                    z.y = worldHeight - z.size;
                }

                if (checkObsticleCollision(z.getBounds()) != null){
                    z.x = oldX;
                    z.y = oldY;
                }

            }

        }

    }

    private void updateWave(){
        Rectangle cameraView = new Rectangle(
                (int) cameraX,
                (int) cameraY,
                getWidth(),
                getHeight()
        );
        waveManager.update(zombies,navigationGrid, cameraView, () -> spawnPickup("weapon"));

    }

    private void resolveZombieCollisions(Zombie z) {

        for (Zombie oz : zombies) {

            if (z == oz) {
                continue;
            }

            double dx = oz.getCenterX() - z.getCenterX();
            double dy = oz.getCenterY() - z.getCenterY();

            double distance = Math.sqrt(dx * dx + dy * dy);
            double minDistance = z.size / 2.0 + oz.size / 2.0;
            double overlap = minDistance - distance;

            if (overlap > 0) {

                if (distance == 0) {
                    dx = 1;
                    dy = 0;
                } else {
                    dx /= distance;
                    dy /= distance;
                }

                double totalWeight = z.weight + oz.weight;

                double pushZ = overlap * (oz.weight / totalWeight);
                double pushOZ = overlap * (z.weight / totalWeight);

            // Save both zombies' positions
                double oldZX = z.x;
                double oldZY = z.y;

                double oldOZX = oz.x;
                double oldOZY = oz.y;

                // Push both zombies apart
                z.x -= dx * pushZ;
                z.y -= dy * pushZ;

                oz.x += dx * pushOZ;
                oz.y += dy * pushOZ;

                // Revert z if pushed into a wall
                if (checkObsticleCollision(z.getBounds()) != null) {
                    z.x = oldZX;
                    z.y = oldZY;
                }

                // Revert oz if pushed into a wall
                if (checkObsticleCollision(oz.getBounds()) != null) {
                    oz.x = oldOZX;
                    oz.y = oldOZY;
                }
            }

        }

    }

    private void resolvePlayerZombieCollisions(Player p) {

        for (Zombie oz : zombies) {

            double dx = oz.getCenterX() - p.getCenterX();
            double dy = oz.getCenterY() - p.getCenterY();

            double distance = Math.sqrt(dx * dx + dy * dy);
            double minDistance = p.size / 2.0 + oz.size / 2.0;
            double overlap = minDistance - distance;

            if (overlap > 0) {

                if (distance == 0) {
                    dx = 1;
                    dy = 0;
                } else {
                    dx /= distance;
                    dy /= distance;
                }

                double totalWeight = p.weight + oz.weight;

                double pushP = overlap * (oz.weight / totalWeight);
                double pushOZ = overlap * (p.weight / totalWeight);

                // Save previous positions
                double oldPX = p.x;
                double oldPY = p.y;

                double oldOZX = oz.x;
                double oldOZY = oz.y;

                // Push player and zombie apart
                p.x -= dx * pushP;
                p.y -= dy * pushP;

                oz.x += dx * pushOZ;
                oz.y += dy * pushOZ;

                // Prevent player from being pushed into a wall
                if (checkObsticleCollision(p.getBounds()) != null) {
                    p.x = oldPX;
                    p.y = oldPY;
                }

                // Prevent zombie from being pushed into a wall
                if (checkObsticleCollision(oz.getBounds()) != null) {
                    oz.x = oldOZX;
                    oz.y = oldOZY;
                }
            }

        }


    }

    private void drawWorld(Graphics g) {


        g.drawImage(
                mapImage,
                (int) -cameraX,
                (int) -cameraY,
                null
        );

//        g.setColor(Color.GRAY);
//        for (int x = 0; x <= worldWidth; x += 20) {
//            g.drawLine(
//                    (int) (x - cameraX),
//                    (int) (0 - cameraY),
//                    (int) (x - cameraX),
//                    (int) (worldHeight - cameraY)
//            );
//        }
//
//        for (int y = 0; y <= worldHeight; y += 20) {
//            g.drawLine(
//                    (int) (0 - cameraX), //start x
//                    (int) (y - cameraY), //start y
//                    (int) (worldWidth - cameraX), // end x
//                    (int) (y - cameraY) // end y
//            );
//        }


    }

    private void drawPlayer(Graphics g) {
//        g.setColor(Color.black);
//        g.fillOval(
//                (int) (player.x - cameraX),
//                (int) (player.y - cameraY),
//                player.size,
//                player.size
//        );

        Graphics2D g2 = (Graphics2D) g.create();

        double centerX = player.getCenterX() - cameraX;
        double centerY = player.getCenterY() - cameraY;

        double dx = mouseX - centerX;
        double dy = mouseY - centerY;

        double angle = Math.atan2(dy, dx);

        g2.translate(centerX, centerY);
        g2.rotate(angle);
        int renderSize = (int) (player.size * 3);

        String spriteName = "player-" + player.equippedWeapon.name
                .toLowerCase()
                .replace(" ", "-");

        g2.drawImage(
                equipped.get(spriteName),
                -renderSize / 2,
                -renderSize / 2,
                renderSize,
                renderSize,
                null
        );

        g2.dispose();





    }

    private void drawBullets(Graphics g) {
        g.setColor(Color.yellow);
        for (Bullet bullet : bullets) {
            g.fillOval(
                    (int) (bullet.x - cameraX - bullet.size / 2.0),
                    (int) (bullet.y - cameraY - bullet.size / 2.0),
                    bullet.size,
                    bullet.size
            );
        }
    }

    private void drawWeapon(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        double playerCenterX = player.getCenterX() - cameraX;
        double playerCenterY = player.getCenterY() - cameraY;


        double[] direction = GameMath.getDirection(
                playerCenterX,
                playerCenterY,
                mouseX,
                mouseY
        );

        double dx = direction[0];
        double dy = direction[1];

        g.setColor(Color.black);
        g.drawLine(
                (int) playerCenterX,
                (int) playerCenterY,
                (int) (playerCenterX + dx * player.equippedWeapon.barrelLength),
                (int) (playerCenterY + dy * player.equippedWeapon.barrelLength)
        );
    }

    private void drawHUD(Graphics g) {
//        g.setColor(Color.BLACK);
//        g.fillOval(
//                mouseX-5,
//                mouseY-5,
//                10,
//                10
//        );

        g.setColor(Color.WHITE);

        g.setFont(hudFont.deriveFont(24f));

        g.setColor(new Color(242, 229, 203));

        if (player.equippedWeapon.reloading) {

            Weapon w = player.equippedWeapon;

            double elapsedTime = System.currentTimeMillis() - w.reloadStartTime;
            double progress = elapsedTime / w.reloadTime;

            int barWidth = 50;
            int filledWidth = (int) (barWidth * progress);

            g.setColor(Color.GRAY);
            g.fillRect(mouseX - 25, mouseY + 20, barWidth, 6);

            g.setColor(Color.WHITE);
            g.fillRect(mouseX - 25, mouseY + 20, filledWidth, 6);
        }

        //WEAPON


        g.drawImage(
                uiImages.get("weaponBack"),
                850,
                780,
                null
        );

        if (player.equippedWeapon.reloading) {
            g.drawString(
                    "RELOADING",
                    1000,
                    870);
        } else {
            g.setFont(hudFont.deriveFont(44f));
            g.drawString(

                    player.equippedWeapon.currentAmmo    + "/" + player.equippedWeapon.reserveAmmo,
                    1000,
                    870
            );
            g.setFont(hudFont.deriveFont(28f));
        }
        g.setFont(hudFont.deriveFont(24f));
        g.drawString(
                player.equippedWeapon.name.toUpperCase(),
                1000,
                830);


        //HEALTH
        g.setColor(new Color(242, 229, 203));
        g.drawImage(
                uiImages.get("healthBack"),
                20,
                780,
                null
        );
        g.setFont(hudFont.deriveFont(40f));

        g.drawString(
                (int) player.health + "/" + (int) player.maxHealth,
                110,
                855);


        //POINTS
        g.setColor(new Color(242, 229, 203));

        g.drawImage(
                uiImages.get("pointsBack"),
                20,
                20,
                null
        );
        g.setFont(hudFont.deriveFont(28f));

        g.drawString(
                "POINTS",
                90,
                71);

        g.setFont(hudFont.deriveFont(40f));

        g.drawString(
                "" + points,
                183,
                74);

        //WAVE

        g.drawImage(
                uiImages.get("waveBack"),
                940,
                20,
                null
        );

        g.setFont(hudFont.deriveFont(46f));

        g.drawString(
                "WAVE: " + waveManager.waveNumber,
                975,
                85);
        g.setFont(hudFont.deriveFont(30f));
        g.drawString(
                zombies.size() + " LEFT" ,
                1015,
                143);
    }

    private void drawPickups(Graphics g) {


        for (Pickup p : pickups) {
            g.drawImage(
                    pickupImages.get(p.type),
                    (int) (p.x - cameraX),
                    (int) (p.y - cameraY),
                    p.size,
                    p.size,
                    null
            );

        }

    }

    private void drawZombies(Graphics g) {
        g.setColor(Color.darkGray);

        for (Zombie z : zombies) {
//            g.fillOval(
//                    (int) (z.x - cameraX),
//                    (int) (z.y - cameraY),
//                    z.size,
//                    z.size
//            );
            Graphics2D g2 = (Graphics2D) g.create();

            int renderSize = (int) (z.size * 1.5);

            g2.translate(
                    z.getCenterX() - cameraX,
                    z.getCenterY() - cameraY
            );

            g2.rotate(z.angle);

            g2.drawImage(
                    humanoids.get(z.name + z.model),
                    -renderSize / 2,
                    -renderSize / 2,
                    renderSize,
                    renderSize,
                    null
            );

            g2.dispose();
        }

    }

    private void drawObstacles(Graphics g) {
        g.setColor(Color.red);
        for (Obstacle o : obstacles) {
            g.fillRect((int) (o.x - cameraX), (int) (o.y - cameraY), o.width, o.height);
        }
    }

    private void drawNavTest(Graphics g){
        g.setColor(Color.red);
        for (int i = 0; i< navigationGrid.columns; i++){
            for (int j = 0; j< navigationGrid.rows; j++){

                double centerX = i * navigationGrid.cellSize + navigationGrid.cellSize / 2.0 - cameraX;

                double centerY = j * navigationGrid.cellSize + navigationGrid.cellSize / 2.0 - cameraY;
                g.setColor(Color.yellow);
                if(navigationGrid.blocked[i][j]){
                    g.setColor(Color.red);
                }

                g.drawRect(
                        (int)(i * navigationGrid.cellSize - cameraX),
                        (int)(j * navigationGrid.cellSize -cameraY),
                        navigationGrid.cellSize,
                        navigationGrid.cellSize
                );
                g.setColor(Color.cyan);


                double dx = navigationGrid.directionX[i][j];
                double dy = navigationGrid.directionY[i][j];
                double lineLength = 10;
                g.drawLine(
                        (int) centerX,
                        (int) centerY,
                        (int) (centerX + dx * lineLength),
                        (int) (centerY + dy * lineLength)
                );

                g.fillOval(
                        (int)(centerX + dx * lineLength) - 1,
                        (int)(centerY + dy * lineLength) - 1,
                        3, 3
                );





            }
        }
    }

    private void shootPlayerWeapon() {
        if (shooting) {
            double[] direction = GameMath.getDirection(
                    player.getCenterX(),
                    player.getCenterY(),
                    mouseX + cameraX,
                    mouseY + cameraY
            );

            double dx = direction[0];
            double dy = direction[1];

            if (dx == 0 && dy == 0) {
                return; //if pointer exactly on the middle of player
            }

            double bulletSpawnX = player.getCenterX() + dx * player.equippedWeapon.barrelLength;
            double bulletSpawnY = player.getCenterY() + dy * player.equippedWeapon.barrelLength;

            Bullet bullet = player.equippedWeapon.shoot(
                    bulletSpawnX,
                    bulletSpawnY,
                    dx,
                    dy
            );


            if (bullet != null) {
                bullets.add(bullet);
            }

        }
    }

    private Obstacle checkObsticleCollision(Rectangle Bounds) {
        for (Obstacle o : obstacles) {
            if (Bounds.intersects(o.getBounds())) {
                return o;
            }
        }
        return null;
    }

    private void spawnPickup(String type) {
        if (pickups.size() >= pickupLimit){
            return;
        }

        for (int i = 0; i < 500; i++) {

            int cellX = (int) (Math.random() * navigationGrid.columns);
            int cellY = (int) (Math.random() * navigationGrid.rows);

            if (navigationGrid.blocked[cellX][cellY] ||
                    navigationGrid.weight[cellX][cellY] != 2.0 ||
                    Double.isInfinite(navigationGrid.cost[cellX][cellY])) {
                continue;
            }

            double x = cellX * navigationGrid.cellSize;
            double y = cellY * navigationGrid.cellSize;

            Pickup p = new Pickup(x, y, type);


            if (checkObsticleCollision(p.getBounds()) != null ||
                    p.x + p.size > worldWidth ||
                    p.y + p.size > worldHeight ||
                    p.getBounds().intersects(player.getBounds())){
                continue;
            }


            boolean overlapping = false;

            for (Pickup other : pickups) {
                if (p.getBounds().intersects(other.getBounds())) {
                    overlapping = true;
                    break;
                }
            }

            if (overlapping) {
                continue;
            }

            pickups.add(p);
            return;
        }
    }

    private void spawnRandomPickup(double x ,double y) {
        double random = Math.random();

        if (random < 0.65) {
            pickups.add(new Pickup(x, y, "ammo"));

        } else if (random < 0.97) {
            pickups.add(new Pickup(x, y, "medkit"));

        } else {
            pickups.add(new Pickup(x, y, "weapon"));

        }
    }

    private void readImages(){
        try {
            mapImage = ImageIO.read(new File("assets/map.png"));

            //pickupables
            pickupImages.put("ammo", ImageIO.read(new File("assets/ammo.png")));
            pickupImages.put("medkit", ImageIO.read(new File("assets/medkit.png")));
            pickupImages.put("weapon", ImageIO.read(new File("assets/weapon.png")));

            //ui
            uiImages.put("pointsBack",ImageIO.read(new File("assets/pointsBack.png")));
            uiImages.put("waveBack",ImageIO.read(new File("assets/waveBack.png")));
            uiImages.put("weaponBack",ImageIO.read(new File("assets/weaponBack.png")));
            uiImages.put("healthBack",ImageIO.read(new File("assets/healthBack.png")));

            //entities
            humanoids.put("heavy1", ImageIO.read(new File("assets/entities/heavy1.png")));
            humanoids.put("heavy2", ImageIO.read(new File("assets/entities/heavy2.png")));
            humanoids.put("normal1", ImageIO.read(new File("assets/entities/normal1.png")));
            humanoids.put("normal2", ImageIO.read(new File("assets/entities/normal2.png")));
            humanoids.put("player", ImageIO.read(new File("assets/entities/player.png")));
            humanoids.put("runner1", ImageIO.read(new File("assets/entities/runner1.png")));
            humanoids.put("runner2", ImageIO.read(new File("assets/entities/runner2.png")));

            // equipped
            equipped.put("player-assault-rifle", ImageIO.read(new File("assets/equipped/player-assault-rifle.png")));
            equipped.put("player-cannon", ImageIO.read(new File("assets/equipped/player-cannon.png")));
            equipped.put("player-paintball", ImageIO.read(new File("assets/equipped/player-paintball.png")));
            equipped.put("player-pistol", ImageIO.read(new File("assets/equipped/player-pistol.png")));
            equipped.put("player-sniper", ImageIO.read(new File("assets/equipped/player-sniper.png")));

            // weapons
            weapons.put("assault-rifle", ImageIO.read(new File("assets/weapons/assault-rifle.png")));
            weapons.put("cannon", ImageIO.read(new File("assets/weapons/cannon.png")));
            weapons.put("paintball", ImageIO.read(new File("assets/weapons/paintball.png")));
            weapons.put("pistol", ImageIO.read(new File("assets/weapons/pistol.png")));
            weapons.put("sniper", ImageIO.read(new File("assets/weapons/sniper.png")));


        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void worldBuilder() {
        // World pixels, snapped to the 25 px navigation grid of assets/map.png.
        // North fence and the narrow strip behind the depot
        obstacles.add(new Obstacle(175, 0, 800, 25));
        obstacles.add(new Obstacle(175, 25, 800, 50));

        // Curved fence from the gatehouse to the tram tracks
        obstacles.add(new Obstacle(1225, 75, 25, 75));
        obstacles.add(new Obstacle(1250, 125, 25, 50));
        obstacles.add(new Obstacle(1275, 125, 25, 75));
        obstacles.add(new Obstacle(1300, 175, 25, 75));
        obstacles.add(new Obstacle(1325, 200, 25, 100));
        obstacles.add(new Obstacle(1350, 275, 25, 75));
        obstacles.add(new Obstacle(1375, 300, 25, 125));
        obstacles.add(new Obstacle(1400, 400, 25, 125));
        obstacles.add(new Obstacle(1425, 475, 25, 300));
        obstacles.add(new Obstacle(1400, 750, 25, 75));
        obstacles.add(new Obstacle(1375, 800, 25, 50));
        obstacles.add(new Obstacle(1350, 825, 25, 50));
        obstacles.add(new Obstacle(1325, 850, 25, 50));
        obstacles.add(new Obstacle(1275, 875, 50, 50));

        // Tram depot, loading bays and parked tram
        obstacles.add(new Obstacle(0, 0, 175, 525));
        obstacles.add(new Obstacle(0, 525, 100, 200));
        obstacles.add(new Obstacle(100, 625, 75, 50));
        obstacles.add(new Obstacle(175, 75, 650, 475));
        obstacles.add(new Obstacle(825, 100, 100, 400));
        obstacles.add(new Obstacle(925, 125, 100, 400));
        obstacles.add(new Obstacle(1025, 375, 25, 150));
        obstacles.add(new Obstacle(925, 525, 50, 50));
        obstacles.add(new Obstacle(975, 0, 200, 125));
        obstacles.add(new Obstacle(1175, 50, 50, 75));
        obstacles.add(new Obstacle(1200, 400, 75, 350));
        obstacles.add(new Obstacle(825, 75, 150, 25));
        obstacles.add(new Obstacle(925, 100, 50, 25));
        obstacles.add(new Obstacle(1175, 0, 50, 50));

        // Freight stacked south of the depot
        obstacles.add(new Obstacle(250, 650, 100, 50));
        obstacles.add(new Obstacle(300, 700, 50, 25));
        obstacles.add(new Obstacle(350, 650, 125, 125));
        obstacles.add(new Obstacle(475, 725, 25, 50));

        // Market buildings and awnings along the north edge
        obstacles.add(new Obstacle(1425, 0, 100, 75));
        obstacles.add(new Obstacle(1500, 75, 25, 250));
        obstacles.add(new Obstacle(1525, 0, 225, 400));
        obstacles.add(new Obstacle(1575, 400, 175, 25));
        obstacles.add(new Obstacle(1625, 425, 150, 150));
        obstacles.add(new Obstacle(1700, 575, 75, 125));
        obstacles.add(new Obstacle(1750, 0, 150, 600));
        obstacles.add(new Obstacle(1900, 0, 50, 575));
        obstacles.add(new Obstacle(1950, 0, 50, 550));
        obstacles.add(new Obstacle(2000, 0, 25, 525));
        obstacles.add(new Obstacle(2025, 0, 50, 500));
        obstacles.add(new Obstacle(2075, 0, 50, 475));
        obstacles.add(new Obstacle(2125, 0, 50, 450));
        obstacles.add(new Obstacle(2175, 0, 75, 425));
        obstacles.add(new Obstacle(2250, 0, 50, 375));
        obstacles.add(new Obstacle(2300, 0, 50, 350));
        obstacles.add(new Obstacle(2350, 0, 475, 325));
        obstacles.add(new Obstacle(2825, 0, 175, 300));
        obstacles.add(new Obstacle(2825, 300, 175, 200));
        obstacles.add(new Obstacle(2900, 500, 100, 125));
        obstacles.add(new Obstacle(2850, 625, 150, 50));
        obstacles.add(new Obstacle(2825, 675, 175, 150));
        obstacles.add(new Obstacle(2850, 825, 150, 50));
        obstacles.add(new Obstacle(2925, 875, 75, 25));
        obstacles.add(new Obstacle(1775, 600, 125, 25));

        // Octagonal pavilion
        obstacles.add(new Obstacle(2475, 400, 125, 25));
        obstacles.add(new Obstacle(2450, 425, 175, 25));
        obstacles.add(new Obstacle(2425, 450, 225, 25));
        obstacles.add(new Obstacle(2400, 475, 275, 150));
        obstacles.add(new Obstacle(2425, 625, 225, 25));
        obstacles.add(new Obstacle(2450, 650, 175, 25));
        obstacles.add(new Obstacle(2475, 675, 125, 25));

        // West alley, fallen trees and workshops
        obstacles.add(new Obstacle(0, 875, 75, 25));
        obstacles.add(new Obstacle(0, 900, 250, 25));
        obstacles.add(new Obstacle(0, 925, 350, 200));
        obstacles.add(new Obstacle(350, 1000, 50, 125));
        obstacles.add(new Obstacle(0, 1125, 275, 175));
        obstacles.add(new Obstacle(0, 1300, 300, 50));
        obstacles.add(new Obstacle(0, 1350, 175, 525));
        obstacles.add(new Obstacle(0, 1875, 275, 75));
        obstacles.add(new Obstacle(0, 1950, 275, 100));
        obstacles.add(new Obstacle(0, 2050, 300, 150));

        // Angled workshop on the north side of the tow yard
        obstacles.add(new Obstacle(450, 1250, 50, 100));
        obstacles.add(new Obstacle(500, 1200, 50, 150));
        obstacles.add(new Obstacle(550, 1150, 50, 200));
        obstacles.add(new Obstacle(600, 1125, 50, 225));
        obstacles.add(new Obstacle(650, 1100, 50, 200));
        obstacles.add(new Obstacle(700, 1100, 50, 200));
        obstacles.add(new Obstacle(750, 1075, 50, 200));
        obstacles.add(new Obstacle(800, 1125, 25, 125));
        obstacles.add(new Obstacle(825, 1175, 25, 75));
        obstacles.add(new Obstacle(600, 1075, 50, 50));

        // Tow yard, truck and concrete barriers
        obstacles.add(new Obstacle(175, 1350, 425, 100));
        obstacles.add(new Obstacle(300, 1325, 25, 25));
        obstacles.add(new Obstacle(175, 1450, 525, 150));
        obstacles.add(new Obstacle(175, 1600, 175, 275));
        obstacles.add(new Obstacle(350, 1800, 25, 75));
        obstacles.add(new Obstacle(350, 1950, 175, 100));
        obstacles.add(new Obstacle(425, 2050, 100, 75));
        obstacles.add(new Obstacle(500, 2125, 75, 25));
        obstacles.add(new Obstacle(575, 2150, 75, 50));

        // Southwest rooftops and tree line
        obstacles.add(new Obstacle(0, 2200, 325, 200));
        obstacles.add(new Obstacle(325, 2225, 75, 175));
        obstacles.add(new Obstacle(400, 2250, 75, 150));
        obstacles.add(new Obstacle(475, 2275, 75, 125));
        obstacles.add(new Obstacle(550, 2300, 150, 100));
        obstacles.add(new Obstacle(700, 2325, 125, 75));

        // Row of buildings between the tow yard and parking lot
        obstacles.add(new Obstacle(1050, 1275, 50, 50));
        obstacles.add(new Obstacle(1050, 1325, 125, 50));
        obstacles.add(new Obstacle(1025, 1375, 250, 75));
        obstacles.add(new Obstacle(1000, 1450, 250, 75));
        obstacles.add(new Obstacle(975, 1525, 250, 125));
        obstacles.add(new Obstacle(975, 1650, 225, 75));
        obstacles.add(new Obstacle(950, 1725, 225, 50));
        obstacles.add(new Obstacle(850, 1750, 100, 50));
        obstacles.add(new Obstacle(850, 1775, 225, 150));
        obstacles.add(new Obstacle(775, 1850, 75, 75));
        obstacles.add(new Obstacle(775, 1925, 275, 75));
        obstacles.add(new Obstacle(775, 2000, 250, 75));
        obstacles.add(new Obstacle(775, 2075, 175, 25));

        // East workshop, service buildings and yard
        obstacles.add(new Obstacle(2075, 1050, 400, 275));
        obstacles.add(new Obstacle(2025, 1125, 50, 200));
        obstacles.add(new Obstacle(2475, 1075, 100, 125));
        obstacles.add(new Obstacle(2725, 1075, 200, 200));
        obstacles.add(new Obstacle(2925, 1150, 75, 125));
        obstacles.add(new Obstacle(2900, 1275, 100, 100));
        obstacles.add(new Obstacle(2925, 1375, 75, 100));
        obstacles.add(new Obstacle(2925, 1475, 75, 400));
        obstacles.add(new Obstacle(2900, 1800, 25, 75));
        obstacles.add(new Obstacle(2875, 1375, 50, 75));
        obstacles.add(new Obstacle(2725, 1275, 75, 25));
        obstacles.add(new Obstacle(2575, 1075, 150, 125));
        obstacles.add(new Obstacle(2800, 1275, 100, 100));
        obstacles.add(new Obstacle(2925, 1075, 75, 75));

        // Parked cars
        obstacles.add(new Obstacle(2625, 1300, 175, 75));
        obstacles.add(new Obstacle(2775, 1525, 75, 175));
        obstacles.add(new Obstacle(2600, 1825, 150, 75));
        obstacles.add(new Obstacle(1425, 1850, 150, 75));

        // South houses, fenced gardens and trees
        obstacles.add(new Obstacle(1350, 2000, 1650, 400));
        obstacles.add(new Obstacle(1275, 2050, 75, 350));
        obstacles.add(new Obstacle(1250, 2150, 25, 250));
        obstacles.add(new Obstacle(1200, 2250, 50, 150));
        obstacles.add(new Obstacle(1175, 2325, 25, 75));
        obstacles.add(new Obstacle(2875, 1875, 125, 100));
        obstacles.add(new Obstacle(2825, 1950, 50, 25));
        obstacles.add(new Obstacle(1625, 1975, 1375, 25));
    }

}
