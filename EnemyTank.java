import java.awt.*;
import java.util.Random;

public class EnemyTank extends Tank {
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
        super.update(game);
        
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

        if (game.canMove(newX, newY, TankGame.TILE_SIZE, TankGame.TILE_SIZE, this)) {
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