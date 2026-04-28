import java.awt.*;

public class IronWall extends Wall {
    public IronWall(int gridX, int gridY) {
        super(gridX, gridY);
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(new Color(150, 150, 150));
        g.fillRect(x, y, TankGame.TILE_SIZE, TankGame.TILE_SIZE);

        g.setColor(new Color(100, 100, 100));
        g.drawLine(x + 5, y + 5, x + TankGame.TILE_SIZE - 5, y + TankGame.TILE_SIZE - 5);
        g.drawLine(x + TankGame.TILE_SIZE - 5, y + 5, x + 5, y + TankGame.TILE_SIZE - 5);

        g.setColor(new Color(200, 200, 200));
        g.drawRect(x + 2, y + 2, TankGame.TILE_SIZE - 4, TankGame.TILE_SIZE - 4);
    }
}