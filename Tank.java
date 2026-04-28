import java.awt.*;

public abstract class Tank {
    protected int x, y;
    protected Direction direction;
    protected int speed;
    protected boolean moving;
    protected long lastShotTime;
    protected int shotCooldown;
    protected int bulletSpeed;
    protected boolean isShielded;
    protected long shieldStartTime;
    protected static final int SHIELD_DURATION = 5000;

    public Tank(int gridX, int gridY, Direction direction) {
        this.x = gridX * TankGame.TILE_SIZE;
        this.y = gridY * TankGame.TILE_SIZE;
        this.direction = direction;
        this.speed = 2;
        this.moving = false;
        this.lastShotTime = 0;
        this.shotCooldown = 500;
        this.bulletSpeed = 5;
        this.isShielded = false;
        this.shieldStartTime = 0;
    }

    public void update(TankGame game) {
        if (isShielded) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - shieldStartTime > SHIELD_DURATION) {
                isShielded = false;
            }
        }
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

        if (game.canMove(newX, newY, TankGame.TILE_SIZE, TankGame.TILE_SIZE, this)) {
            x = newX;
            y = newY;
        }
    }

    public void shoot(TankGame game, boolean isEnemy) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShotTime >= shotCooldown) {
            int bulletX = x + TankGame.TILE_SIZE / 2 - 3;
            int bulletY = y + TankGame.TILE_SIZE / 2 - 3;

            switch (direction) {
                case UP:
                    bulletY = y - 6;
                    break;
                case DOWN:
                    bulletY = y + TankGame.TILE_SIZE;
                    break;
                case LEFT:
                    bulletX = x - 6;
                    break;
                case RIGHT:
                    bulletX = x + TankGame.TILE_SIZE;
                    break;
            }

            game.addBullet(new Bullet(bulletX, bulletY, direction, bulletSpeed, isEnemy));
            lastShotTime = currentTime;
        }
    }

    public void activateShield() {
        isShielded = true;
        shieldStartTime = System.currentTimeMillis();
    }

    public abstract void draw(Graphics g);

    public void drawTank(Graphics g, Color bodyColor, Color turretColor) {
        if (isShielded) {
            g.setColor(new Color(0, 255, 255, 100));
            g.fillOval(x - 5, y - 5, TankGame.TILE_SIZE + 10, TankGame.TILE_SIZE + 10);
        }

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

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    public boolean isShielded() {
        return isShielded;
    }
}