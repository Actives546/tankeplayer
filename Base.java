import java.awt.*;

public class Base {
    private int x, y;
    private boolean isProtected;
    private long protectionStartTime;
    private static final int PROTECTION_DURATION = 10000;

    public Base(int gridX, int gridY) {
        this.x = gridX * TankGame.TILE_SIZE;
        this.y = gridY * TankGame.TILE_SIZE;
        this.isProtected = false;
        this.protectionStartTime = 0;
    }

    public void update() {
        if (isProtected) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - protectionStartTime > PROTECTION_DURATION) {
                isProtected = false;
            }
        }
    }

    public void activateProtection() {
        isProtected = true;
        protectionStartTime = System.currentTimeMillis();
    }

    public void draw(Graphics g) {
        if (isProtected) {
            g.setColor(new Color(0, 255, 255, 150));
            g.fillOval(x - 10, y - 10, TankGame.TILE_SIZE + 20, TankGame.TILE_SIZE + 20);
        }

        g.setColor(new Color(255, 200, 0));
        g.fillRect(x, y, TankGame.TILE_SIZE, TankGame.TILE_SIZE);

        g.setColor(new Color(255, 100, 0));
        g.fillRect(x + 8, y + 8, 24, 24);

        g.setColor(new Color(255, 255, 255));
        g.fillRect(x + 16, y + 16, 8, 8);

        g.setColor(Color.BLACK);
        g.setFont(new Font("微软雅黑", Font.BOLD, 10));
        g.drawString("老鹰", x + 5, y + 35);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isProtected() {
        return isProtected;
    }
}