import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.ArrayList;

public class Loja extends JPanel implements KeyListener, ActionListener, MouseMotionListener, MouseListener, MouseWheelListener {

    boolean movingUp = false;
    boolean movingRight = false;
    boolean movingDown = false;
    boolean movingLeft = false;
    boolean shooting = false;
    int worldWidth = 3000;
    int worldHeight = 2400;
    NavigationGrid navigationGrid = new NavigationGrid(worldWidth,worldHeight);
    double cameraX = 0;
    double cameraY = 0;
    int mouseX = 0;
    int mouseY = 0;
    int points = 0;
    Player player = new Player(1000, 800);
    ArrayList<Bullet> bullets = new ArrayList<>();
    ArrayList<Pickup> pickups = new ArrayList<>();
    ArrayList<Zombie> zombies = new ArrayList<>();
    ArrayList<Obstacle> obstacles = new ArrayList<>();
    WaveManager waveManager = new WaveManager(1,2);



    Timer timer;

    Loja() {
        setBackground(Color.DARK_GRAY);
        setFocusable(true);
        addKeyListener(this);
        addMouseMotionListener(this);
        addMouseListener(this);
        addMouseWheelListener(this);

        pickups.add(new Pickup(1500, 1200, "ammo"));
        pickups.add(new Pickup(800, 600, "health"));
        pickups.add(new Pickup(2000, 1800, "ammo"));

//        zombies.add(ZombieDB.spawnZombie("normal", 1300, 900));
//        zombies.add(ZombieDB.spawnZombie("runner", 1000, 900));
//        zombies.add(ZombieDB.spawnZombie("heavy", 1300, 1900));



        obstacles.add(new Obstacle(450, 800, 150, 350));
        obstacles.add(new Obstacle(132, 364, 260, 150));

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



        drawObstacles(g);
        drawWorld(g);
        drawNavTest(g);
        drawWeapon(g);
        drawPlayer(g);
        drawBullets(g);

        drawPickups(g);
        drawZombies(g);

        drawHUD(g);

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

        JFrame dritarja = new JFrame("Zombie Survival");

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
                zombies.remove(i);

            } else {
                double oldX = z.x;
                double oldY = z.y;
                z.move(navigationGrid);
                resolveZombieCollisions(z);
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
        waveManager.update(zombies,navigationGrid, cameraView);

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
        g.setColor(Color.orange);
        g.fillOval(
                (int) (player.x - cameraX),
                (int) (player.y - cameraY),
                player.size,
                player.size
        );
    }

    private void drawBullets(Graphics g) {
        g.setColor(Color.ORANGE);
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
        g.setFont(new Font("Arial", Font.BOLD, 24));

        if (player.equippedWeapon.reloading) {
            g.drawString(
                    "RELOADING",
                    50,
                    80);
        } else {
            g.drawString(
                    "AMMO: " + player.equippedWeapon.currentAmmo + "/" + player.equippedWeapon.reserveAmmo,
                    50,
                    80
            );
        }
        g.drawString(
                player.equippedWeapon.name,
                50,
                50);

        g.drawString(
                "HEALTH: " + player.health,
                50,
                900);

        g.drawString(
                "POINTS: " + points,
                1000,
                50);
        g.drawString(
                "WAVE: " + waveManager.waveNumber,
                1000,
                200);
        g.drawString(
                "Zombies Left: " + zombies.size(),
                1000,
                300);
    }

    private void drawPickups(Graphics g) {


        for (Pickup p : pickups) {
            switch (p.type) {
                case "ammo":
                    g.setColor(Color.GREEN);
                    break;
                case "health":
                    g.setColor(Color.red);
                    break;
            }


            g.fillRect(
                    (int) (p.x - cameraX),
                    (int) (p.y - cameraY),
                    p.size,
                    p.size);
        }

    }

    private void drawZombies(Graphics g) {
        g.setColor(Color.GREEN);

        for (Zombie z : zombies) {
            g.fillOval(
                    (int) (z.x - cameraX),
                    (int) (z.y - cameraY),
                    z.size,
                    z.size
            );
        }

    }

    private void drawObstacles(Graphics g) {
        g.setColor(Color.red);
        for (Obstacle o : obstacles) {
            g.fillRect((int) (o.x - cameraX), (int) (o.y - cameraY), o.width, o.height);
        }
    }

    private void drawNavTest(Graphics g){
        g.setColor(Color.gray);
        for (int i = 0; i< navigationGrid.columns; i++){
            for (int j = 0; j< navigationGrid.rows; j++){

                double centerX = i * navigationGrid.cellSize + navigationGrid.cellSize / 2.0 - cameraX;

                double centerY = j * navigationGrid.cellSize + navigationGrid.cellSize / 2.0 - cameraY;
                g.setColor(Color.gray);
                if(navigationGrid.blocked[i][j]){
                    g.setColor(Color.orange);
                }

                g.drawRect(
                        (int)(i * navigationGrid.cellSize - cameraX),
                        (int)(j * navigationGrid.cellSize -cameraY),
                        navigationGrid.cellSize,
                        navigationGrid.cellSize
                );
                g.setColor(Color.gray);
                g.setFont(new Font("Monospaced", Font.PLAIN, 8));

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

}
