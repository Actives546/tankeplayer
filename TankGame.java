import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class TankGame extends JFrame {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int TILE_SIZE = 40;
    private static final int GRID_WIDTH = WIDTH / TILE_SIZE;
    private static final int GRID_HEIGHT = HEIGHT / TILE_SIZE;
    
    private GamePanel gamePanel;
    private Timer gameLoop;
    private boolean gameRunning;
    private boolean gameOver;
    private boolean gameWon;
    
    private PlayerTank player;
    private ArrayList<EnemyTank> enemies;
    private ArrayList<Bullet> bullets;
    private ArrayList<Wall> walls;
    private Base base;
    private ArrayList<Explosion> explosions;
    
    private int score;
    private int playerLives;
    private int enemyCount;
    
    private Random random;
    private boolean upPressed, downPressed, leftPressed, rightPressed;
    
    public TankGame() {
        setTitle("坦克大战");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        gamePanel = new GamePanel();
        add(gamePanel);
        
        initGame();
        setupKeyBindings();
        
        gameLoop = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameRunning) {
                    update();
                    gamePanel.repaint();
                }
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
        
        inputMap.put(KeyStroke.getKeyStroke("SPACE"), "shoot");
        
        actionMap.put("upPressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                upPressed = true;
                if (player != null) {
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
                if (player != null) {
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
                if (player != null) {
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
                if (player != null) {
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
        
        actionMap.put("shoot", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameOver || gameWon) {
                    resetGame();
                } else if (player != null) {
                    player.shoot(TankGame.this, false);
                }
            }
        });
    }
    
    private void updatePlayerMovement() {
        if (player == null) return;
        
        boolean isMoving = upPressed || downPressed || leftPressed || rightPressed;
        player.setMoving(isMoving);
        
        if (upPressed) player.setDirection(Direction.UP);
        else if (downPressed) player.setDirection(Direction.DOWN);
        else if (leftPressed) player.setDirection(Direction.LEFT);
        else if (rightPressed) player.setDirection(Direction.RIGHT);
    }
    
    private void initGame() {
        random = new Random();
        gameRunning = true;
        gameOver = false;
        gameWon = false;
        score = 0;
        playerLives = 3;
        enemyCount = 10;
        
        walls = new ArrayList<>();
        enemies = new ArrayList<>();
        bullets = new ArrayList<>();
        explosions = new ArrayList<>();
        
        player = new PlayerTank(GRID_WIDTH / 2 - 1, GRID_HEIGHT - 3, Direction.UP);
        base = new Base(GRID_WIDTH / 2 - 1, GRID_HEIGHT - 1);
        
        createMap();
        spawnEnemies();
    }
    
    private void createMap() {
        for (int x = 6; x <= 9; x++) {
            for (int y = 6; y <= 9; y++) {
                if ((x == 7 || x == 8) && (y == 7 || y == 8)) {
                    continue;
                }
                if (random.nextDouble() < 0.6) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }
        
        for (int x = 1; x <= 4; x++) {
            for (int y = 3; y <= 5; y++) {
                if (random.nextDouble() < 0.4) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }
        
        for (int x = 15; x <= 18; x++) {
            for (int y = 3; y <= 5; y++) {
                if (random.nextDouble() < 0.4) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }
        
        for (int x = 1; x <= 4; x++) {
            for (int y = 10; y <= 12; y++) {
                if (random.nextDouble() < 0.4) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }
        
        for (int x = 15; x <= 18; x++) {
            for (int y = 10; y <= 12; y++) {
                if (random.nextDouble() < 0.4) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }
        
        walls.add(new IronWall(8, 4));
        walls.add(new IronWall(9, 4));
        walls.add(new IronWall(8, 10));
        walls.add(new IronWall(9, 10));
        
        walls.add(new BrickWall(GRID_WIDTH / 2 - 2, GRID_HEIGHT - 2));
        walls.add(new BrickWall(GRID_WIDTH / 2 - 2, GRID_HEIGHT - 1));
        walls.add(new BrickWall(GRID_WIDTH / 2 + 1, GRID_HEIGHT - 2));
        walls.add(new BrickWall(GRID_WIDTH / 2 + 1, GRID_HEIGHT - 1));
    }
    
    private void spawnEnemies() {
        int[][] spawnPoints = {
            {0, 0}, {GRID_WIDTH - 2, 0}, {GRID_WIDTH / 2 - 1, 0}
        };
        
        for (int i = 0; i < Math.min(3, enemyCount); i++) {
            int x = spawnPoints[i][0];
            int y = spawnPoints[i][1];
            enemies.add(new EnemyTank(x, y, Direction.DOWN));
        }
    }
    
    private void resetGame() {
        initGame();
    }
    
    private void update() {
        if (gameOver || gameWon) {
            return;
        }
        
        player.update(this);
        
        for (int i = enemies.size() - 1; i >= 0; i--) {
            EnemyTank enemy = enemies.get(i);
            enemy.update(this);
        }
        
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.update();
            
            if (bullet.x < 0 || bullet.x >= WIDTH || bullet.y < 0 || bullet.y >= HEIGHT) {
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
        
        if (enemies.size() < 3 && enemyCount > enemies.size()) {
            int[][] spawnPoints = {
                {0, 0}, {GRID_WIDTH - 2, 0}, {GRID_WIDTH / 2 - 1, 0}
            };
            
            for (int[] point : spawnPoints) {
                boolean canSpawn = true;
                int spawnX = point[0] * TILE_SIZE;
                int spawnY = point[1] * TILE_SIZE;
                
                for (EnemyTank enemy : enemies) {
                    if (Math.abs(enemy.x - spawnX) < TILE_SIZE * 2) {
                        canSpawn = false;
                        break;
                    }
                }
                
                if (canSpawn && enemies.size() < 3) {
                    enemies.add(new EnemyTank(point[0], point[1], Direction.DOWN));
                    break;
                }
            }
        }
        
        if (enemies.isEmpty() && enemyCount <= 0) {
            gameWon = true;
        }
    }
    
    private void checkBulletCollisions(Bullet bullet, int bulletIndex) {
        for (int i = walls.size() - 1; i >= 0; i--) {
            Wall wall = walls.get(i);
            if (bullet.collidesWith(wall)) {
                if (wall instanceof BrickWall) {
                    walls.remove(i);
                    explosions.add(new Explosion(wall.x + TILE_SIZE / 2, wall.y + TILE_SIZE / 2));
                    score += 10;
                }
                bullets.remove(bulletIndex);
                return;
            }
        }
        
        if (bullet.collidesWith(base)) {
            explosions.add(new Explosion(base.x + TILE_SIZE / 2, base.y + TILE_SIZE / 2));
            gameOver = true;
            bullets.remove(bulletIndex);
            return;
        }
        
        if (!bullet.isEnemyBullet()) {
            for (int i = enemies.size() - 1; i >= 0; i--) {
                EnemyTank enemy = enemies.get(i);
                if (bullet.collidesWith(enemy)) {
                    enemies.remove(i);
                    enemyCount--;
                    explosions.add(new Explosion(enemy.x + TILE_SIZE / 2, enemy.y + TILE_SIZE / 2));
                    bullets.remove(bulletIndex);
                    score += 100;
                    return;
                }
            }
        } else {
            if (bullet.collidesWith(player)) {
                playerLives--;
                explosions.add(new Explosion(player.x + TILE_SIZE / 2, player.y + TILE_SIZE / 2));
                bullets.remove(bulletIndex);
                
                if (playerLives <= 0) {
                    gameOver = true;
                } else {
                    player.x = (GRID_WIDTH / 2 - 1) * TILE_SIZE;
                    player.y = (GRID_HEIGHT - 3) * TILE_SIZE;
                    player.direction = Direction.UP;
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
            if (x < wall.x + TILE_SIZE && x + width > wall.x &&
                y < wall.y + TILE_SIZE && y + height > wall.y) {
                return false;
            }
        }
        
        if (x < base.x + TILE_SIZE && x + width > base.x &&
            y < base.y + TILE_SIZE && y + height > base.y) {
            return false;
        }
        
        if (excludeTank != player) {
            if (x < player.x + TILE_SIZE && x + width > player.x &&
                y < player.y + TILE_SIZE && y + height > player.y) {
                return false;
            }
        }
        
        for (EnemyTank enemy : enemies) {
            if (enemy != excludeTank) {
                if (x < enemy.x + TILE_SIZE && x + width > enemy.x &&
                    y < enemy.y + TILE_SIZE && y + height > enemy.y) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }
    
    private class GamePanel extends JPanel {
        public GamePanel() {
            setBackground(Color.BLACK);
            setDoubleBuffered(true);
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            g2d.setColor(new Color(30, 30, 30));
            g2d.fillRect(0, 0, WIDTH, HEIGHT);
            
            g2d.setColor(new Color(50, 50, 50));
            for (int x = 0; x < WIDTH; x += TILE_SIZE) {
                g2d.drawLine(x, 0, x, HEIGHT);
            }
            for (int y = 0; y < HEIGHT; y += TILE_SIZE) {
                g2d.drawLine(0, y, WIDTH, y);
            }
            
            if (walls != null) {
                for (Wall wall : walls) {
                    wall.draw(g2d);
                }
            }
            
            if (base != null) {
                base.draw(g2d);
            }
            
            if (enemies != null) {
                for (EnemyTank enemy : enemies) {
                    enemy.draw(g2d);
                }
            }
            
            if (player != null) {
                player.draw(g2d);
            }
            
            if (bullets != null) {
                for (Bullet bullet : bullets) {
                    bullet.draw(g2d);
                }
            }
            
            if (explosions != null) {
                for (Explosion explosion : explosions) {
                    explosion.draw(g2d);
                }
            }
            
            drawUI(g2d);
            
            if (gameOver) {
                drawGameOver(g2d);
            }
            
            if (gameWon) {
                drawGameWon(g2d);
            }
        }
        
        private void drawUI(Graphics2D g) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("微软雅黑", Font.BOLD, 18));
            
            FontMetrics fm = g.getFontMetrics();
            String scoreText = "分数: " + score;
            String livesText = "生命值: " + playerLives;
            String enemyText = "剩余敌人: " + enemyCount;
            
            int maxWidth = Math.max(fm.stringWidth(scoreText), 
                          Math.max(fm.stringWidth(livesText), fm.stringWidth(enemyText)));
            
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(5, 5, maxWidth + 20, 85);
            
            g.setColor(Color.WHITE);
            g.drawString(scoreText, 15, 30);
            g.drawString(livesText, 15, 55);
            g.drawString(enemyText, 15, 80);
            
            String moveText = "WASD/方向键 移动";
            String shootText = "空格 发射";
            
            int moveWidth = fm.stringWidth(moveText);
            int shootWidth = fm.stringWidth(shootText);
            int rightMaxWidth = Math.max(moveWidth, shootWidth);
            
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(WIDTH - rightMaxWidth - 25, 5, rightMaxWidth + 20, 60);
            
            g.setColor(Color.WHITE);
            g.drawString(moveText, WIDTH - rightMaxWidth - 15, 30);
            g.drawString(shootText, WIDTH - rightMaxWidth - 15, 55);
        }
        
        private void drawGameOver(Graphics g) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            String text = "游戏结束";
            int textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (WIDTH - textWidth) / 2, HEIGHT / 2 - 30);
            
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            text = "最终得分: " + score;
            textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (WIDTH - textWidth) / 2, HEIGHT / 2 + 20);
            
            g.setFont(new Font("Arial", Font.PLAIN, 18));
            text = "按空格键重新开始";
            textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (WIDTH - textWidth) / 2, HEIGHT / 2 + 60);
        }
        
        private void drawGameWon(Graphics g) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            
            g.setColor(Color.GREEN);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            String text = "游戏胜利!";
            int textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (WIDTH - textWidth) / 2, HEIGHT / 2 - 30);
            
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            text = "最终得分: " + score;
            textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (WIDTH - textWidth) / 2, HEIGHT / 2 + 20);
            
            g.setFont(new Font("Arial", Font.PLAIN, 18));
            text = "按空格键重新开始";
            textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (WIDTH - textWidth) / 2, HEIGHT / 2 + 60);
        }
    }
    
    enum Direction {
        UP, DOWN, LEFT, RIGHT
    }
    
    abstract class Tank {
        protected int x, y;
        protected Direction direction;
        protected int speed;
        protected boolean moving;
        protected long lastShotTime;
        protected int shotCooldown;
        
        public Tank(int gridX, int gridY, Direction direction) {
            this.x = gridX * TILE_SIZE;
            this.y = gridY * TILE_SIZE;
            this.direction = direction;
            this.speed = 2;
            this.moving = false;
            this.lastShotTime = 0;
            this.shotCooldown = 500;
        }
        
        public void update(TankGame game) {
            if (moving) {
                move(game);
            }
        }
        
        protected void move(TankGame game) {
            int newX = x;
            int newY = y;
            
            switch (direction) {
                case UP:
                    newY -= speed;
                    break;
                case DOWN:
                    newY += speed;
                    break;
                case LEFT:
                    newX -= speed;
                    break;
                case RIGHT:
                    newX += speed;
                    break;
            }
            
            if (game.canMove(newX, newY, TILE_SIZE, TILE_SIZE, this)) {
                x = newX;
                y = newY;
            }
        }
        
        public void shoot(TankGame game, boolean isEnemy) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastShotTime >= shotCooldown) {
                int bulletX = x + TILE_SIZE / 2 - 3;
                int bulletY = y + TILE_SIZE / 2 - 3;
                int bulletSpeed = 5;
                
                switch (direction) {
                    case UP:
                        bulletY = y - 6;
                        break;
                    case DOWN:
                        bulletY = y + TILE_SIZE;
                        break;
                    case LEFT:
                        bulletX = x - 6;
                        break;
                    case RIGHT:
                        bulletX = x + TILE_SIZE;
                        break;
                }
                
                game.addBullet(new Bullet(bulletX, bulletY, direction, bulletSpeed, isEnemy));
                lastShotTime = currentTime;
            }
        }
        
        public abstract void draw(Graphics g);
        
        public void drawTank(Graphics g, Color bodyColor, Color turretColor) {
            g.setColor(bodyColor);
            g.fillRect(x + 4, y + 8, 8, 24);
            g.fillRect(x + 28, y + 8, 8, 24);
            g.fillRect(x + 10, y + 8, 20, 24);
            
            g.setColor(turretColor);
            g.fillOval(x + 8, y + 12, 24, 20);
            
            g.setColor(turretColor);
            switch (direction) {
                case UP:
                    g.fillRect(x + 17, y - 2, 6, 20);
                    break;
                case DOWN:
                    g.fillRect(x + 17, y + 22, 6, 20);
                    break;
                case LEFT:
                    g.fillRect(x - 2, y + 17, 20, 6);
                    break;
                case RIGHT:
                    g.fillRect(x + 22, y + 17, 20, 6);
                    break;
            }
        }
    }
    
    class PlayerTank extends Tank {
        
        public PlayerTank(int gridX, int gridY, Direction direction) {
            super(gridX, gridY, direction);
            this.speed = 3;
        }
        
        public void setDirection(Direction dir) {
            this.direction = dir;
        }
        
        public void setMoving(boolean moving) {
            this.moving = moving;
        }
        
        @Override
        public void draw(Graphics g) {
            drawTank(g, new Color(0, 150, 0), new Color(0, 200, 0));
        }
    }
    
    class EnemyTank extends Tank {
        private Random random;
        private int changeDirectionTimer;
        private int shootTimer;
        private int stuckCounter;
        
        public EnemyTank(int gridX, int gridY, Direction direction) {
            super(gridX, gridY, direction);
            this.speed = 1;
            this.random = new Random();
            this.changeDirectionTimer = random.nextInt(100) + 50;
            this.shootTimer = random.nextInt(80) + 40;
            this.moving = true;
            this.shotCooldown = 1000;
            this.stuckCounter = 0;
        }
        
        @Override
        public void update(TankGame game) {
            changeDirectionTimer--;
            shootTimer--;
            
            if (changeDirectionTimer <= 0) {
                changeDirection();
                changeDirectionTimer = random.nextInt(150) + 100;
            }
            
            if (shootTimer <= 0) {
                if (random.nextDouble() < 0.4) {
                    shoot(game, true);
                }
                shootTimer = random.nextInt(100) + 60;
            }
            
            int newX = x;
            int newY = y;
            
            switch (direction) {
                case UP:
                    newY -= speed;
                    break;
                case DOWN:
                    newY += speed;
                    break;
                case LEFT:
                    newX -= speed;
                    break;
                case RIGHT:
                    newX += speed;
                    break;
            }
            
            if (game.canMove(newX, newY, TILE_SIZE, TILE_SIZE, this)) {
                x = newX;
                y = newY;
                stuckCounter = 0;
            } else {
                stuckCounter++;
                if (stuckCounter > 30) {
                    changeDirection();
                    stuckCounter = 0;
                    changeDirectionTimer = random.nextInt(50) + 30;
                }
            }
        }
        
        private void changeDirection() {
            Direction[] directions = Direction.values();
            Direction newDirection;
            do {
                newDirection = directions[random.nextInt(directions.length)];
            } while (newDirection == direction && random.nextDouble() > 0.3);
            direction = newDirection;
        }
        
        @Override
        public void draw(Graphics g) {
            drawTank(g, new Color(150, 0, 0), new Color(200, 0, 0));
        }
    }
    
    class Bullet {
        private int x, y;
        private Direction direction;
        private int speed;
        private boolean enemyBullet;
        
        public Bullet(int x, int y, Direction direction, int speed, boolean enemyBullet) {
            this.x = x;
            this.y = y;
            this.direction = direction;
            this.speed = speed;
            this.enemyBullet = enemyBullet;
        }
        
        public void update() {
            switch (direction) {
                case UP:
                    y -= speed;
                    break;
                case DOWN:
                    y += speed;
                    break;
                case LEFT:
                    x -= speed;
                    break;
                case RIGHT:
                    x += speed;
                    break;
            }
        }
        
        public boolean collidesWith(Object obj) {
            if (obj instanceof Tank) {
                Tank tank = (Tank) obj;
                return x < tank.x + TILE_SIZE && x + 6 > tank.x &&
                       y < tank.y + TILE_SIZE && y + 6 > tank.y;
            } else if (obj instanceof Wall) {
                Wall wall = (Wall) obj;
                return x < wall.x + TILE_SIZE && x + 6 > wall.x &&
                       y < wall.y + TILE_SIZE && y + 6 > wall.y;
            } else if (obj instanceof Base) {
                Base base = (Base) obj;
                return x < base.x + TILE_SIZE && x + 6 > base.x &&
                       y < base.y + TILE_SIZE && y + 6 > base.y;
            }
            return false;
        }
        
        public boolean isEnemyBullet() {
            return enemyBullet;
        }
        
        public void draw(Graphics g) {
            if (enemyBullet) {
                g.setColor(Color.RED);
            } else {
                g.setColor(Color.YELLOW);
            }
            g.fillOval(x, y, 6, 6);
            
            g.setColor(enemyBullet ? new Color(255, 150, 150) : new Color(255, 255, 150));
            g.fillOval(x + 1, y + 1, 4, 4);
        }
    }
    
    abstract class Wall {
        protected int x, y;
        
        public Wall(int gridX, int gridY) {
            this.x = gridX * TILE_SIZE;
            this.y = gridY * TILE_SIZE;
        }
        
        public abstract void draw(Graphics g);
    }
    
    class BrickWall extends Wall {
        public BrickWall(int gridX, int gridY) {
            super(gridX, gridY);
        }
        
        @Override
        public void draw(Graphics g) {
            g.setColor(new Color(180, 100, 30));
            g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
            
            g.setColor(new Color(120, 60, 10));
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 4; j++) {
                    if ((i + j) % 2 == 0) {
                        g.fillRect(x + i * 10 + 1, y + j * 10 + 1, 8, 8);
                    }
                }
            }
        }
    }
    
    class IronWall extends Wall {
        public IronWall(int gridX, int gridY) {
            super(gridX, gridY);
        }
        
        @Override
        public void draw(Graphics g) {
            g.setColor(new Color(150, 150, 150));
            g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
            
            g.setColor(new Color(100, 100, 100));
            g.drawLine(x + 5, y + 5, x + TILE_SIZE - 5, y + TILE_SIZE - 5);
            g.drawLine(x + TILE_SIZE - 5, y + 5, x + 5, y + TILE_SIZE - 5);
            
            g.setColor(new Color(200, 200, 200));
            g.drawRect(x + 2, y + 2, TILE_SIZE - 4, TILE_SIZE - 4);
        }
    }
    
    class Base {
        private int x, y;
        
        public Base(int gridX, int gridY) {
            this.x = gridX * TILE_SIZE;
            this.y = gridY * TILE_SIZE;
        }
        
        public void draw(Graphics g) {
            g.setColor(new Color(255, 200, 0));
            g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
            
            g.setColor(new Color(255, 100, 0));
            g.fillRect(x + 8, y + 8, 24, 24);
            
            g.setColor(new Color(255, 255, 255));
            g.fillRect(x + 16, y + 16, 8, 8);
            
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 10));
            g.drawString("基地", x + 5, y + 35);
        }
    }
    
    class Explosion {
        private int x, y;
        private int frame;
        private int maxFrames;
        private int size;
        
        public Explosion(int x, int y) {
            this.x = x;
            this.y = y;
            this.frame = 0;
            this.maxFrames = 20;
            this.size = 20;
        }
        
        public void update() {
            frame++;
        }
        
        public boolean isFinished() {
            return frame >= maxFrames;
        }
        
        public void draw(Graphics g) {
            float alpha = 1.0f - (float) frame / maxFrames;
            int currentSize = size + frame * 2;
            
            Graphics2D g2d = (Graphics2D) g;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            
            g.setColor(Color.ORANGE);
            g.fillOval(x - currentSize / 2, y - currentSize / 2, currentSize, currentSize);
            
            g.setColor(Color.YELLOW);
            g.fillOval(x - currentSize / 3, y - currentSize / 3, currentSize * 2 / 3, currentSize * 2 / 3);
            
            g.setColor(Color.WHITE);
            g.fillOval(x - currentSize / 6, y - currentSize / 6, currentSize / 3, currentSize / 3);
            
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TankGame();
            }
        });
    }
}