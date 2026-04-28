import java.awt.*;

public abstract class Wall {
    protected int x, y;

    public Wall(int gridX, int gridY) {
        this.x = gridX * TankGame.TILE_SIZE;
        this.y = gridY * TankGame.TILE_SIZE;
    }

    public abstract void draw(Graphics g);

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}