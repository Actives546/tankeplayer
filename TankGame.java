import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class TankGame extends JFrame {
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;
    public static final int TILE_SIZE = 40;
    public static final int GRID_WIDTH = WIDTH / TILE_SIZE;
    public static final int GRID_HEIGHT = HEIGHT / TILE_SIZE;
    
    private GamePanel gamePanel;
    private Timer gameLoop;
    private GameState gameState;
    
    private PlayerTank player;
    private ArrayList<EnemyTank> enemies;
    private ArrayList<Bullet> bullets;
    private ArrayList<Wall> walls;
    private Base base;
    private ArrayList<Explosion> explosions;
    private ArrayList<PowerUp> powerUps;
    
    private int score;
    private int playerLives;
    private int enemyCount;
    private int currentLevelNumber;
    private Level currentLevel;
    
    private Random random;
    private boolean upPressed, downPressed, leftPressed, rightPressed;
    private long powerUpSpawnTimer;
    private static final int POWER_UP_SPAWN_INTERVAL = 15000;
    
    public TankGame() {
        setTitle("坦克大战 - 经典重制版");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        gamePanel = new GamePanel(this);
        add(gamePanel);
        
        gameState = GameState.MENU;
        random = new Random();
        
        setupKeyBindings();
        
        gameLoop = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                update();
                gamePanel.repaint();
            }
        });
        gameLoop.start();
        
        setVisible(true);
    }
    
    private void setupKeyBindings() {
        InputMap inputMap = gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = gamePanel.getActionMap();
        
        inputMap.put(KeyStroke.getKeyStroke("W"), "upPressed");
        inputMap.put(KeyStroke.getKeyStroke("released W"), "upReleased");
        inputMap.put(KeyStroke.getKeyStroke("S"), "downPressed");
        inputMap.put(KeyStroke.getKeyStroke("released S"), "downReleased");
        inputMap.put(KeyStroke.getKeyStroke("A"), "leftPressed");
        inputMap.put(KeyStroke.getKeyStroke("released A"), "leftReleased");
        inputMap.put(KeyStroke.getKeyStroke("D"), "rightPressed");
        inputMap.put(KeyStroke.getKeyStroke("released D"), "rightReleased");
        
        inputMap.put(KeyStroke.getKeyStroke("UP"), "upPressed");
        inputMap.put(KeyStroke.getKeyStroke("released UP"), "upReleased");
        inputMap.put(KeyStroke.getKeyStroke("DOWN"), "downPressed");
        inputMap.put(KeyStroke.getKeyStroke("released DOWN"), "downReleased");
        inputMap.put(KeyStroke.getKeyStroke("LEFT"), "leftPressed");
        inputMap.put(KeyStroke.getKeyStroke("released LEFT"), "leftReleased");
        inputMap.put(KeyStroke.getKeyStroke("RIGHT"), "rightPressed");
        inputMap.put(KeyStroke.getKeyStroke("released RIGHT"), "rightReleased");
        
        inputMap.put(KeyStroke.getKeyStroke("SPACE"), "spacePressed");
        inputMap.put(KeyStroke.getKeyStroke("P"), "pausePressed");
        inputMap.put(KeyStroke.getKeyStroke("p"), "pausePressed");
        
        actionMap.put("upPressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                upPressed = true;
                if (player != null && gameState == GameState.PLAYING) {
                    player.setDirection(Direction.UP);
                    player.setMoving(true);
                }
            }
        });
        
        actionMap.put("upReleased", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                upPressed = false;
                updatePlayerMovement();
            }
        });
        
        actionMap.put("downPressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                downPressed = true;
                if (player != null && gameState == GameState.PLAYING) {
                    player.setDirection(Direction.DOWN);
                    player.setMoving(true);
                }
            }
        });
        
        actionMap.put("downReleased", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                downPressed = false;
                updatePlayerMovement();
            }
        });
        
        actionMap.put("leftPressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                leftPressed = true;
                if (player != null && gameState == GameState.PLAYING) {
                    player.setDirection(Direction.LEFT);
                    player.setMoving(true);
                }
            }
        });
        
        actionMap.put("leftReleased", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                leftPressed = false;
                updatePlayerMovement();
            }
        });
        
        actionMap.put("rightPressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rightPressed = true;
                if (player != null && gameState == GameState.PLAYING) {
                    player.setDirection(Direction.RIGHT);
                    player.setMoving(true);
                }
            }
        });
        
        actionMap.put("rightReleased", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rightPressed = false;
                updatePlayerMovement();
            }
        });
        
        actionMap.put("spacePressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSpacePress();
            }
        });
        
        actionMap.put("pausePressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePausePress();
            }
        });
    }
    
    private void handleSpacePress() {
        if (gameState == GameState.MENU) {
            startNewGame();
        } else if (gameState == GameState.GAME_OVER || gameState == GameState.VICTORY) {
            startNewGame();
        } else if (gameState == GameState.LEVEL_COMPLETE) {
            nextLevel();
        } else if (gameState == GameState.PLAYING && player != null) {
            player.shoot(this, false);
        }
    }
    
    private void handlePausePress() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
        }
    }
    
    private void updatePlayerMovement() {
        if (player == null || gameState != GameState.PLAYING) return;
        
        boolean isMoving = upPressed || downPressed || leftPressed || rightPressed;
        player.setMoving(isMoving);
        
        if (upPressed) player.setDirection(Direction.UP);
        else if (downPressed) player.setDirection(Direction.DOWN);
        else if (leftPressed) player.setDirection(Direction.LEFT);
        else if (rightPressed) player.setDirection(Direction.RIGHT);
    }
    
    private void startNewGame() {
        currentLevelNumber = 1;
        score = 0;
        playerLives = 3;
        initLevel();
        gameState = GameState.PLAYING;
    }
    
    private void nextLevel() {
        currentLevelNumber++;
        if (currentLevelNumber > 5) {
            gameState = GameState.VICTORY;
        } else {
            initLevel();
            gameState = GameState.PLAYING;
        }
    }
    
    private void initLevel() {
        currentLevel = new Level(currentLevelNumber);
        enemyCount = currentLevel.getEnemyCount();
        
        walls = new ArrayList<>(currentLevel.getWalls());
        enemies = new ArrayList<>();
        bullets = new ArrayList<>();
        explosions = new ArrayList<>();
        powerUps = new ArrayList<>();
        
        player = new PlayerTank(GRID_WIDTH / 2 - 1, GRID_HEIGHT - 3, Direction.UP);
        base = new Base(GRID_WIDTH / 2 - 1, GRID_HEIGHT - 1);
        
        walls.add(new IronWall(GRID_WIDTH / 2 - 2, GRID_HEIGHT - 2));
        walls.add(new IronWall(GRID_WIDTH / 2 - 2, GRID_HEIGHT - 1));
        walls.add(new IronWall(GRID_WIDTH / 2 + 1, GRID_HEIGHT - 2));
        walls.add(new IronWall(GRID_WIDTH / 2 + 1, GRID_HEIGHT - 1));
        
        spawnEnemies();
        powerUpSpawnTimer = System.currentTimeMillis();
    }
    
    private void addBaseProtectionWalls() {
        int baseGridX = GRID_WIDTH / 2 - 1;
        int baseGridY = GRID_HEIGHT - 1;
        
        int[][] extraWalls = {
            {baseGridX - 1, baseGridY - 1},
            {baseGridX, baseGridY - 1},
            {baseGridX + 1, baseGridY - 1},
            {baseGridX - 1, baseGridY},
            {baseGridX + 1, baseGridY},
            {baseGridX - 2, baseGridY - 2},
            {baseGridX + 2, baseGridY - 2}
        };
        
        for (int[] wallPos : extraWalls) {
            int gridX = wallPos[0];
            int gridY = wallPos[1];
            
            boolean wallExists = false;
            for (Wall wall : walls) {
                if (wall.getX() == gridX * TILE_SIZE && wall.getY() == gridY * TILE_SIZE) {
                    wallExists = true;
                    break;
                }
            }
            
            if (!wallExists && gridX >= 0 && gridX < GRID_WIDTH && gridY >= 0 && gridY < GRID_HEIGHT) {
                walls.add(new IronWall(gridX, gridY));
            }
        }
    }
    
    private void spawnEnemies() {
        int[][] spawnPoints = {
            {0, 0}, {GRID_WIDTH - 2, 0}, {GRID_WIDTH / 2 - 1, 0}
        };
        
        for (int i = 0; i < Math.min(3, enemyCount); i++) {
            int x = spawnPoints[i][0];
            int y = spawnPoints[i][1];
            EnemyTank enemy = new EnemyTank(x, y, Direction.DOWN);
            enemy.speed = currentLevel.getEnemySpeed();
            enemy.shotCooldown = currentLevel.getEnemyShootCooldown();
            enemies.add(enemy);
        }
    }
    
    private void update() {
        if (gameState != GameState.PLAYING) {
            return;
        }
        
        if (base != null) {
            base.update();
        }
        
        if (player != null) {
            player.update(this);
        }
        
        for (int i = enemies.size() - 1; i >= 0; i--) {
            EnemyTank enemy = enemies.get(i);
            enemy.update(this);
        }
        
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.update();
            
            if (bullet.getX() < 0 || bullet.getX() >= WIDTH || 
                bullet.getY() < 0 || bullet.getY() >= HEIGHT) {
                bullets.remove(i);
                continue;
            }
            
            checkBulletCollisions(bullet, i);
        }
        
        for (int i = explosions.size() - 1; i >= 0; i--) {
            Explosion explosion = explosions.get(i);
            explosion.update();
            if (explosion.isFinished()) {
                explosions.remove(i);
            }
        }
        
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp powerUp = powerUps.get(i);
            if (powerUp.isExpired()) {
                powerUps.remove(i);
            } else if (player != null && checkCollision(player, powerUp)) {
                collectPowerUp(powerUp);
                powerUps.remove(i);
            }
        }
        
        if (enemies.size() < 3 && enemyCount > enemies.size()) {
            int[][] spawnPoints = {
                {0, 0}, {GRID_WIDTH - 2, 0}, {GRID_WIDTH / 2 - 1, 0}
            };
            
            for (int[] point : spawnPoints) {
                boolean canSpawn = true;
                int spawnX = point[0] * TILE_SIZE;
                int spawnY = point[1] * TILE_SIZE;
                
                for (EnemyTank enemy : enemies) {
                    if (Math.abs(enemy.getX() - spawnX) < TILE_SIZE * 2) {
                        canSpawn = false;
                        break;
                    }
                }
                
                if (canSpawn && enemies.size() < 3) {
                    EnemyTank enemy = new EnemyTank(point[0], point[1], Direction.DOWN);
                    enemy.speed = currentLevel.getEnemySpeed();
                    enemy.shotCooldown = currentLevel.getEnemyShootCooldown();
                    enemies.add(enemy);
                    break;
                }
            }
        }
        
        long currentTime = System.currentTimeMillis();
        if (currentTime - powerUpSpawnTimer > POWER_UP_SPAWN_INTERVAL) {
            spawnPowerUp();
            powerUpSpawnTimer = currentTime;
        }
        
        if (enemies.isEmpty() && enemyCount <= 0) {
            gameState = GameState.LEVEL_COMPLETE;
        }
    }
    
    private void spawnPowerUp() {
        int gridX, gridY;
        int attempts = 0;
        do {
            gridX = random.nextInt(GRID_WIDTH - 4) + 2;
            gridY = random.nextInt(GRID_HEIGHT - 6) + 2;
            attempts++;
        } while (isPositionBlocked(gridX, gridY) && attempts < 50);
        
        if (attempts < 50) {
            powerUps.add(new PowerUp(gridX, gridY));
        }
    }
    
    private boolean isPositionBlocked(int gridX, int gridY) {
        int x = gridX * TILE_SIZE;
        int y = gridY * TILE_SIZE;
        
        for (Wall wall : walls) {
            if (Math.abs(wall.getX() - x) < TILE_SIZE && Math.abs(wall.getY() - y) < TILE_SIZE) {
                return true;
            }
        }
        
        if (base != null) {
            if (Math.abs(base.getX() - x) < TILE_SIZE * 2 && Math.abs(base.getY() - y) < TILE_SIZE * 2) {
                return true;
            }
        }
        
        return false;
    }
    
    private void collectPowerUp(PowerUp powerUp) {
        PowerUpType type = powerUp.getType();
        score += 50;
        
        switch (type) {
            case SPEED:
                if (player != null) {
                    player.increaseSpeed();
                }
                break;
            case BULLET_SPEED:
                if (player != null) {
                    player.increaseBulletSpeed();
                }
                break;
            case SHIELD:
                if (player != null) {
                    player.activateShield();
                }
                if (base != null) {
                    base.activateProtection();
                }
                break;
            case BASE_PROTECT:
                addBaseProtectionWalls();
                if (base != null) {
                    base.activateProtection();
                }
                break;
            case LIFE:
                playerLives++;
                break;
            case BOMB:
                for (EnemyTank enemy : enemies) {
                    explosions.add(new Explosion(enemy.getX() + TILE_SIZE / 2, enemy.getY() + TILE_SIZE / 2));
                    score += 100;
                }
                enemyCount = Math.max(0, enemyCount - enemies.size());
                enemies.clear();
                break;
        }
    }
    
    private boolean checkCollision(Tank tank, PowerUp powerUp) {
        return tank.getX() < powerUp.getX() + TILE_SIZE && 
               tank.getX() + TILE_SIZE > powerUp.getX() &&
               tank.getY() < powerUp.getY() + TILE_SIZE && 
               tank.getY() + TILE_SIZE > powerUp.getY();
    }
    
    private void checkBulletCollisions(Bullet bullet, int bulletIndex) {
        for (int i = walls.size() - 1; i >= 0; i--) {
            Wall wall = walls.get(i);
            if (bullet.collidesWith(wall)) {
                if (wall instanceof BrickWall) {
                    walls.remove(i);
                    explosions.add(new Explosion(wall.getX() + TILE_SIZE / 2, wall.getY() + TILE_SIZE / 2));
                    score += 10;
                }
                bullets.remove(bulletIndex);
                return;
            }
        }
        
        if (base != null && bullet.collidesWith(base)) {
            if (base.isProtected()) {
                bullets.remove(bulletIndex);
                return;
            }
            explosions.add(new Explosion(base.getX() + TILE_SIZE / 2, base.getY() + TILE_SIZE / 2));
            gameState = GameState.GAME_OVER;
            bullets.remove(bulletIndex);
            return;
        }
        
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp powerUp = powerUps.get(i);
            if (bullet.collidesWith(powerUp)) {
                explosions.add(new Explosion(powerUp.getX() + TILE_SIZE / 2, powerUp.getY() + TILE_SIZE / 2));
                powerUps.remove(i);
                bullets.remove(bulletIndex);
                return;
            }
        }
        
        if (!bullet.isEnemyBullet()) {
            for (int i = enemies.size() - 1; i >= 0; i--) {
                EnemyTank enemy = enemies.get(i);
                if (bullet.collidesWith(enemy)) {
                    if (enemy.isShielded()) {
                        bullets.remove(bulletIndex);
                        return;
                    }
                    enemies.remove(i);
                    enemyCount--;
                    explosions.add(new Explosion(enemy.getX() + TILE_SIZE / 2, enemy.getY() + TILE_SIZE / 2));
                    bullets.remove(bulletIndex);
                    score += 100;
                    return;
                }
            }
        } else {
            if (player != null && bullet.collidesWith(player)) {
                if (player.isShielded()) {
                    bullets.remove(bulletIndex);
                    return;
                }
                playerLives--;
                explosions.add(new Explosion(player.getX() + TILE_SIZE / 2, player.getY() + TILE_SIZE / 2));
                bullets.remove(bulletIndex);
                
                if (playerLives <= 0) {
                    gameState = GameState.GAME_OVER;
                } else {
                    player = new PlayerTank(GRID_WIDTH / 2 - 1, GRID_HEIGHT - 3, Direction.UP);
                }
                return;
            }
        }
    }
    
    public boolean canMove(int x, int y, int width, int height, Tank excludeTank) {
        if (x < 0 || y < 0 || x + width > WIDTH || y + height > HEIGHT) {
            return false;
        }
        
        for (Wall wall : walls) {
            if (x < wall.getX() + TILE_SIZE && x + width > wall.getX() &&
                y < wall.getY() + TILE_SIZE && y + height > wall.getY()) {
                return false;
            }
        }
        
        if (base != null) {
            if (x < base.getX() + TILE_SIZE && x + width > base.getX() &&
                y < base.getY() + TILE_SIZE && y + height > base.getY()) {
                return false;
            }
        }
        
        if (excludeTank != player && player != null) {
            if (x < player.getX() + TILE_SIZE && x + width > player.getX() &&
                y < player.getY() + TILE_SIZE && y + height > player.getY()) {
                return false;
            }
        }
        
        for (EnemyTank enemy : enemies) {
            if (enemy != excludeTank) {
                if (x < enemy.getX() + TILE_SIZE && x + width > enemy.getX() &&
                    y < enemy.getY() + TILE_SIZE && y + height > enemy.getY()) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }
    
    public GameState getGameState() {
        return gameState;
    }
    
    public PlayerTank getPlayer() {
        return player;
    }
    
    public ArrayList<EnemyTank> getEnemies() {
        return enemies;
    }
    
    public ArrayList<Bullet> getBullets() {
        return bullets;
    }
    
    public ArrayList<Wall> getWalls() {
        return walls;
    }
    
    public Base getBase() {
        return base;
    }
    
    public ArrayList<Explosion> getExplosions() {
        return explosions;
    }
    
    public ArrayList<PowerUp> getPowerUps() {
        return powerUps;
    }
    
    public int getScore() {
        return score;
    }
    
    public int getPlayerLives() {
        return playerLives;
    }
    
    public int getRemainingEnemies() {
        return enemyCount;
    }
    
    public Level getCurrentLevel() {
        return currentLevel;
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TankGame();
            }
        });
    }
}