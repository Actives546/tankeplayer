import java.awt.*;
import java.util.Random;

public class PowerUp {
    private int x, y;
    private PowerUpType type;
    private long spawnTime;
    private static final int LIFETIME = 10000;
    private Random random;

    public PowerUp(int gridX, int gridY) {
        this.x = gridX * TankGame.TILE_SIZE;
        this.y = gridY * TankGame.TILE_SIZE;
        this.random = new Random();
        this.type = getRandomPowerUpType();
        this.spawnTime = System.currentTimeMillis();
    }

    private PowerUpType getRandomPowerUpType() {
        PowerUpType[] types = PowerUpType.values();
        return types[random.nextInt(types.length)];
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - spawnTime > LIFETIME;
    }

    public void draw(Graphics g) {
        long elapsed = System.currentTimeMillis() - spawnTime;
        float alpha = 1.0f;
        
        if (elapsed > LIFETIME - 3000) {
            alpha = (float) Math.abs(Math.sin(elapsed * 0.01)) * 0.5f + 0.5f;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        Color bgColor = getBackgroundColor();
        g.setColor(bgColor);
        g.fillRect(x + 5, y + 5, TankGame.TILE_SIZE - 10, TankGame.TILE_SIZE - 10);

        g.setColor(Color.WHITE);
        g.drawRect(x + 5, y + 5, TankGame.TILE_SIZE - 10, TankGame.TILE_SIZE - 10);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        String text = getDisplayText();
        int textWidth = fm.stringWidth(text);
        g.drawString(text, x + (TankGame.TILE_SIZE - textWidth) / 2, y + TankGame.TILE_SIZE / 2 + 5);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }

    private Color getBackgroundColor() {
        switch (type) {
            case SPEED:
                return new Color(0, 100, 200, 200);
            case BULLET_SPEED:
                return new Color(200, 100, 0, 200);
            case SHIELD:
                return new Color(0, 200, 200, 200);
            case BASE_PROTECT:
                return new Color(255, 215, 0, 200);
            case LIFE:
                return new Color(200, 0, 100, 200);
            case BOMB:
                return new Color(100, 0, 200, 200);
            default:
                return new Color(100, 100, 100, 200);
        }
    }

    private String getDisplayText() {
        switch (type) {
            case SPEED:
                return "速";
            case BULLET_SPEED:
                return "弹";
            case SHIELD:
                return "盾";
            case BASE_PROTECT:
                return "鹰";
            case LIFE:
                return "命";
            case BOMB:
                return "炸";
            default:
                return "?";
        }
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public PowerUpType getType() {
        return type;
    }
}