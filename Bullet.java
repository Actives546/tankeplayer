import java.awt.*;

public class Bullet {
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
            return x < tank.getX() + TankGame.TILE_SIZE && x + 6 > tank.getX() &&
                   y < tank.getY() + TankGame.TILE_SIZE && y + 6 > tank.getY();
        } else if (obj instanceof Wall) {
            Wall wall = (Wall) obj;
            return x < wall.getX() + TankGame.TILE_SIZE && x + 6 > wall.getX() &&
                   y < wall.getY() + TankGame.TILE_SIZE && y + 6 > wall.getY();
        } else if (obj instanceof Base) {
            Base base = (Base) obj;
            return x < base.getX() + TankGame.TILE_SIZE && x + 6 > base.getX() &&
                   y < base.getY() + TankGame.TILE_SIZE && y + 6 > base.getY();
        } else if (obj instanceof PowerUp) {
            PowerUp powerUp = (PowerUp) obj;
            return x < powerUp.getX() + TankGame.TILE_SIZE && x + 6 > powerUp.getX() &&
                   y < powerUp.getY() + TankGame.TILE_SIZE && y + 6 > powerUp.getY();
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

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}