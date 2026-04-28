import java.awt.*;

public class BrickWall extends Wall {
    public BrickWall(int gridX, int gridY) {
        super(gridX, gridY);
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(new Color(180, 100, 30));
        g.fillRect(x, y, TankGame.TILE_SIZE, TankGame.TILE_SIZE);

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