import java.awt.*;

public class Explosion {
    private int x, y;
    private int frame;
    private int maxFrames;
    private int size;

    public Explosion(int x, int y) {
        this.x = x;
        this.y = y;
        this.frame = 0;
        this.maxFrames = 20;
        this.size = 20;
    }

    public void update() {
        frame++;
    }

    public boolean isFinished() {
        return frame >= maxFrames;
    }

    public void draw(Graphics g) {
        float alpha = 1.0f - (float) frame / maxFrames;
        int currentSize = size + frame * 2;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        g.setColor(Color.ORANGE);
        g.fillOval(x - currentSize / 2, y - currentSize / 2, currentSize, currentSize);

        g.setColor(Color.YELLOW);
        g.fillOval(x - currentSize / 3, y - currentSize / 3, currentSize * 2 / 3, currentSize * 2 / 3);

        g.setColor(Color.WHITE);
        g.fillOval(x - currentSize / 6, y - currentSize / 6, currentSize / 3, currentSize / 3);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }
}