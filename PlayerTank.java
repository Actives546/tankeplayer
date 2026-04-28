import java.awt.*;

public class PlayerTank extends Tank {

    public PlayerTank(int gridX, int gridY, Direction direction) {
        super(gridX, gridY, direction);
        this.speed = 3;
    }

    public void increaseSpeed() {
        this.speed = Math.min(this.speed + 1, 6);
    }

    public void increaseBulletSpeed() {
        this.bulletSpeed = Math.min(this.bulletSpeed + 2, 10);
        this.shotCooldown = Math.max(this.shotCooldown - 100, 200);
    }

    @Override
    public void draw(Graphics g) {
        drawTank(g, new Color(0, 150, 0), new Color(0, 200, 0));
    }
}