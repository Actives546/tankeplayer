import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {
    private TankGame game;

    public GamePanel(TankGame game) {
        this.game = game;
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2d.setColor(new Color(20, 20, 30));
        g2d.fillRect(0, 0, TankGame.WIDTH, TankGame.HEIGHT);

        g2d.setColor(new Color(40, 40, 50));
        for (int x = 0; x < TankGame.WIDTH; x += TankGame.TILE_SIZE) {
            g2d.drawLine(x, 0, x, TankGame.HEIGHT);
        }
        for (int y = 0; y < TankGame.HEIGHT; y += TankGame.TILE_SIZE) {
            g2d.drawLine(0, y, TankGame.WIDTH, y);
        }

        GameState state = game.getGameState();

        if (state == GameState.PLAYING || state == GameState.PAUSED) {
            drawGameObjects(g2d);
            drawUI(g2d);
            
            if (state == GameState.PAUSED) {
                drawPauseScreen(g2d);
            }
        } else if (state == GameState.MENU) {
            drawMenu(g2d);
        } else if (state == GameState.GAME_OVER) {
            drawGameObjects(g2d);
            drawGameOver(g2d);
        } else if (state == GameState.VICTORY) {
            drawGameObjects(g2d);
            drawVictory(g2d);
        } else if (state == GameState.LEVEL_COMPLETE) {
            drawLevelComplete(g2d);
        }
    }

    private void drawGameObjects(Graphics2D g) {
        if (game.getWalls() != null) {
            for (Wall wall : game.getWalls()) {
                wall.draw(g);
            }
        }

        if (game.getBase() != null) {
            game.getBase().draw(g);
        }

        if (game.getPowerUps() != null) {
            for (PowerUp powerUp : game.getPowerUps()) {
                powerUp.draw(g);
            }
        }

        if (game.getEnemies() != null) {
            for (EnemyTank enemy : game.getEnemies()) {
                enemy.draw(g);
            }
        }

        if (game.getPlayer() != null) {
            game.getPlayer().draw(g);
        }

        if (game.getBullets() != null) {
            for (Bullet bullet : game.getBullets()) {
                bullet.draw(g);
            }
        }

        if (game.getExplosions() != null) {
            for (Explosion explosion : game.getExplosions()) {
                explosion.draw(g);
            }
        }
    }

    private void drawMenu(Graphics2D g) {
        g.setColor(new Color(20, 20, 40));
        g.fillRect(0, 0, TankGame.WIDTH, TankGame.HEIGHT);

        g.setColor(new Color(50, 50, 80));
        for (int i = 0; i < 50; i++) {
            int x = (int) (Math.random() * TankGame.WIDTH);
            int y = (int) (Math.random() * TankGame.HEIGHT);
            int size = (int) (Math.random() * 3) + 1;
            g.fillOval(x, y, size, size);
        }

        g.setColor(new Color(0, 200, 255));
        g.setFont(new Font("微软雅黑", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        String title = "坦克大战";
        int titleWidth = fm.stringWidth(title);
        g.drawString(title, (TankGame.WIDTH - titleWidth) / 2, TankGame.HEIGHT / 3);

        g.setColor(new Color(100, 200, 255));
        g.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        String subtitle = "经典重制版";
        fm = g.getFontMetrics();
        int subtitleWidth = fm.stringWidth(subtitle);
        g.drawString(subtitle, (TankGame.WIDTH - subtitleWidth) / 2, TankGame.HEIGHT / 3 + 50);

        g.setColor(new Color(255, 255, 0));
        g.setFont(new Font("微软雅黑", Font.BOLD, 32));
        String startText = "按 空格键 开始游戏";
        fm = g.getFontMetrics();
        int startWidth = fm.stringWidth(startText);
        g.drawString(startText, (TankGame.WIDTH - startWidth) / 2, TankGame.HEIGHT / 2 + 50);

        drawControlInfo(g);
    }

    private void drawControlInfo(Graphics2D g) {
        g.setColor(new Color(200, 200, 200));
        g.setFont(new Font("微软雅黑", Font.PLAIN, 18));

        String[] controls = {
            "WASD / 方向键 - 移动坦克",
            "空格键 - 发射子弹",
            "P键 - 暂停游戏",
            "保护老鹰，消灭所有敌人！"
        };

        int y = TankGame.HEIGHT - 150;
        for (String control : controls) {
            FontMetrics fm = g.getFontMetrics();
            int width = fm.stringWidth(control);
            g.drawString(control, (TankGame.WIDTH - width) / 2, y);
            y += 30;
        }
    }

    private void drawUI(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 18));

        FontMetrics fm = g.getFontMetrics();
        String scoreText = "分数: " + game.getScore();
        String livesText = "生命: " + game.getPlayerLives();
        String enemyText = "敌人: " + game.getRemainingEnemies();
        String levelText = game.getCurrentLevel().getLevelName();

        int maxWidth = Math.max(fm.stringWidth(scoreText),
                      Math.max(fm.stringWidth(livesText),
                      Math.max(fm.stringWidth(enemyText), fm.stringWidth(levelText))));

        g.setColor(new Color(0, 0, 0, 200));
        g.fillRoundRect(10, 10, maxWidth + 25, 110, 10, 10);

        g.setColor(Color.WHITE);
        g.drawString(scoreText, 20, 35);
        g.drawString(livesText, 20, 60);
        g.drawString(enemyText, 20, 85);
        g.drawString(levelText, 20, 110);

        String pauseText = "P 暂停";
        int pauseWidth = fm.stringWidth(pauseText);

        g.setColor(new Color(0, 0, 0, 200));
        g.fillRoundRect(TankGame.WIDTH - pauseWidth - 30, 10, pauseWidth + 20, 35, 10, 10);

        g.setColor(Color.WHITE);
        g.drawString(pauseText, TankGame.WIDTH - pauseWidth - 20, 35);
    }

    private void drawPauseScreen(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, TankGame.WIDTH, TankGame.HEIGHT);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("微软雅黑", Font.BOLD, 48));
        FontMetrics fm = g.getFontMetrics();
        String text = "游戏暂停";
        int textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        text = "按 P 键继续";
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2 + 50);
    }

    private void drawGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, TankGame.WIDTH, TankGame.HEIGHT);

        g.setColor(Color.RED);
        g.setFont(new Font("微软雅黑", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        String text = "游戏结束";
        int textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 3);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 32));
        text = "最终得分: " + game.getScore();
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2);

        text = "到达关卡: " + game.getCurrentLevel().getLevelNumber();
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2 + 50);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        text = "按 空格键 重新开始";
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2 + 120);
    }

    private void drawVictory(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, TankGame.WIDTH, TankGame.HEIGHT);

        g.setColor(new Color(0, 255, 0));
        g.setFont(new Font("微软雅黑", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        String text = "游戏胜利!";
        int textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 3);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("微软雅黑", Font.BOLD, 32));
        text = "恭喜你通关所有关卡!";
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2 - 30);

        g.setColor(Color.WHITE);
        text = "最终得分: " + game.getScore();
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2 + 30);

        g.setColor(new Color(200, 255, 200));
        g.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        text = "按 空格键 重新开始";
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2 + 100);
    }

    private void drawLevelComplete(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, TankGame.WIDTH, TankGame.HEIGHT);

        g.setColor(new Color(0, 200, 255));
        g.setFont(new Font("微软雅黑", Font.BOLD, 48));
        FontMetrics fm = g.getFontMetrics();
        String text = game.getCurrentLevel().getLevelName() + " 完成!";
        int textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 3);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("微软雅黑", Font.BOLD, 32));
        text = "当前得分: " + game.getScore();
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        text = "按 空格键 进入下一关";
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(text);
        g.drawString(text, (TankGame.WIDTH - textWidth) / 2, TankGame.HEIGHT / 2 + 80);
    }
}