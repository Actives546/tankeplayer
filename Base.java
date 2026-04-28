import java.awt.*;
import java.awt.BasicStroke;

public class Base {
    private int x, y;
    private boolean isProtected;
    private long protectionStartTime;
    private static final int PROTECTION_DURATION = 10000;
    private int animationFrame;

    public Base(int gridX, int gridY) {
        this.x = gridX * TankGame.TILE_SIZE;
        this.y = gridY * TankGame.TILE_SIZE;
        this.isProtected = false;
        this.protectionStartTime = 0;
        this.animationFrame = 0;
    }

    public void update() {
        if (isProtected) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - protectionStartTime > PROTECTION_DURATION) {
                isProtected = false;
            }
        }
        animationFrame++;
    }

    public void activateProtection() {
        isProtected = true;
        protectionStartTime = System.currentTimeMillis();
    }

    public void draw(Graphics g) {
        int tileSize = TankGame.TILE_SIZE;
        int centerX = x + tileSize / 2;
        int centerY = y + tileSize / 2;

        if (isProtected) {
            Graphics2D g2d = (Graphics2D) g;
            g.setColor(new Color(0, 200, 255, 80));
            int shieldSize = tileSize + 20 + (int) (Math.sin(animationFrame * 0.1) * 5);
            g.fillOval(x - 10, y - 10, shieldSize, shieldSize);
            
            g.setColor(new Color(0, 255, 255, 150));
            Stroke oldStroke = g2d.getStroke();
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(x - 8, y - 8, tileSize + 16, tileSize + 16);
            g2d.setStroke(oldStroke);
        }

        g.setColor(new Color(210, 180, 140));
        g.fillRect(x, y + tileSize - 8, tileSize, 8);
        
        g.setColor(new Color(160, 120, 80));
        g.fillRect(x + 2, y + tileSize - 6, tileSize - 4, 4);

        drawEagle(g, centerX, centerY);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 11));
        FontMetrics fm = g.getFontMetrics();
        String baseText = "基地";
        int textWidth = fm.stringWidth(baseText);
        g.drawString(baseText, x + (tileSize - textWidth) / 2, y + tileSize - 2);
    }

    private void drawEagle(Graphics g, int centerX, int centerY) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int bodyY = centerY + 2;
        
        g.setColor(new Color(60, 60, 60));
        int[] wingLeftX = {centerX - 15, centerX - 2, centerX - 5};
        int[] wingLeftY = {bodyY - 8, bodyY - 2, bodyY + 8};
        g.fillPolygon(wingLeftX, wingLeftY, 3);
        
        g.setColor(new Color(80, 80, 80));
        int[] wingRightX = {centerX + 15, centerX + 2, centerX + 5};
        int[] wingRightY = {bodyY - 8, bodyY - 2, bodyY + 8};
        g.fillPolygon(wingRightX, wingRightY, 3);

        g.setColor(new Color(40, 40, 40));
        g.fillOval(centerX - 6, bodyY - 4, 12, 14);
        
        g.setColor(new Color(50, 50, 50));
        g.fillOval(centerX - 5, bodyY - 2, 10, 10);

        g.setColor(new Color(255, 215, 0));
        g.fillOval(centerX - 5, bodyY - 12, 10, 9);
        
        g.setColor(new Color(200, 170, 0));
        g.fillOval(centerX - 4, bodyY - 11, 8, 7);

        g.setColor(new Color(255, 100, 0));
        int[] beakX = {centerX - 3, centerX + 3, centerX};
        int[] beakY = {bodyY - 7, bodyY - 7, bodyY - 2};
        g.fillPolygon(beakX, beakY, 3);
        
        g.setColor(new Color(255, 150, 0));
        int[] beakTopX = {centerX - 2, centerX + 2, centerX};
        int[] beakTopY = {bodyY - 7, bodyY - 7, bodyY - 4};
        g.fillPolygon(beakTopX, beakTopY, 3);

        g.setColor(new Color(0, 0, 0));
        g.fillOval(centerX - 3, bodyY - 10, 2, 2);
        g.fillOval(centerX + 1, bodyY - 10, 2, 2);
        
        g.setColor(new Color(255, 255, 255));
        g.fillOval(centerX - 2, bodyY - 10, 1, 1);
        g.fillOval(centerX + 2, bodyY - 10, 1, 1);

        g.setColor(new Color(255, 215, 0));
        g.fillRect(centerX - 4, bodyY + 8, 8, 4);
        
        g.setColor(new Color(200, 170, 0));
        g.fillRect(centerX - 3, bodyY + 11, 6, 3);
        
        g.setColor(new Color(255, 215, 0));
        g.fillRect(centerX - 8, bodyY + 8, 4, 3);
        g.fillRect(centerX + 4, bodyY + 8, 4, 3);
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