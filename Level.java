import java.util.ArrayList;
import java.util.Random;

public class Level {
    private int levelNumber;
    private int enemyCount;
    private int enemySpeed;
    private int enemyShootCooldown;
    private ArrayList<Wall> walls;
    private Random random;

    public Level(int levelNumber) {
        this.levelNumber = levelNumber;
        this.random = new Random();
        this.walls = new ArrayList<>();
        configureLevel();
    }

    private void configureLevel() {
        switch (levelNumber) {
            case 1:
                enemyCount = 8;
                enemySpeed = 1;
                enemyShootCooldown = 1200;
                createLevel1Map();
                break;
            case 2:
                enemyCount = 10;
                enemySpeed = 1;
                enemyShootCooldown = 1000;
                createLevel2Map();
                break;
            case 3:
                enemyCount = 12;
                enemySpeed = 2;
                enemyShootCooldown = 900;
                createLevel3Map();
                break;
            case 4:
                enemyCount = 15;
                enemySpeed = 2;
                enemyShootCooldown = 800;
                createLevel4Map();
                break;
            case 5:
                enemyCount = 20;
                enemySpeed = 2;
                enemyShootCooldown = 600;
                createLevel5Map();
                break;
            default:
                enemyCount = 10;
                enemySpeed = 1;
                enemyShootCooldown = 1000;
                createLevel1Map();
                break;
        }
    }

    private void createLevel1Map() {
        for (int x = 6; x <= 9; x++) {
            for (int y = 6; y <= 9; y++) {
                if ((x == 7 || x == 8) && (y == 7 || y == 8)) {
                    continue;
                }
                if (random.nextDouble() < 0.5) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }

        walls.add(new IronWall(8, 4));
        walls.add(new IronWall(9, 4));
    }

    private void createLevel2Map() {
        for (int x = 1; x <= 4; x++) {
            for (int y = 3; y <= 5; y++) {
                if (random.nextDouble() < 0.4) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }

        for (int x = 15; x <= 18; x++) {
            for (int y = 3; y <= 5; y++) {
                if (random.nextDouble() < 0.4) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }

        for (int x = 6; x <= 9; x++) {
            for (int y = 6; y <= 9; y++) {
                if ((x == 7 || x == 8) && (y == 7 || y == 8)) {
                    continue;
                }
                if (random.nextDouble() < 0.6) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }

        walls.add(new IronWall(8, 4));
        walls.add(new IronWall(9, 4));
        walls.add(new IronWall(8, 10));
        walls.add(new IronWall(9, 10));
    }

    private void createLevel3Map() {
        for (int x = 1; x <= 4; x++) {
            for (int y = 3; y <= 12; y++) {
                if (random.nextDouble() < 0.3) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }

        for (int x = 15; x <= 18; x++) {
            for (int y = 3; y <= 12; y++) {
                if (random.nextDouble() < 0.3) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }

        for (int x = 6; x <= 9; x++) {
            for (int y = 4; y <= 10; y++) {
                if ((x == 7 || x == 8) && (y == 6 || y == 7)) {
                    continue;
                }
                if (random.nextDouble() < 0.5) {
                    walls.add(new BrickWall(x, y));
                }
            }
        }

        walls.add(new IronWall(7, 4));
        walls.add(new IronWall(8, 4));
        walls.add(new IronWall(9, 4));
        walls.add(new IronWall(7, 10));
        walls.add(new IronWall(8, 10));
        walls.add(new IronWall(9, 10));
    }

    private void createLevel4Map() {
        for (int x = 0; x < TankGame.GRID_WIDTH; x += 3) {
            for (int y = 3; y < TankGame.GRID_HEIGHT - 3; y += 3) {
                if (random.nextDouble() < 0.4) {
                    if (random.nextDouble() < 0.3) {
                        walls.add(new IronWall(x, y));
                    } else {
                        walls.add(new BrickWall(x, y));
                    }
                }
            }
        }

        walls.add(new IronWall(3, 2));
        walls.add(new IronWall(16, 2));
        walls.add(new IronWall(9, 2));
        walls.add(new IronWall(3, 12));
        walls.add(new IronWall(16, 12));
        walls.add(new IronWall(9, 12));
    }

    private void createLevel5Map() {
        for (int x = 2; x <= 17; x++) {
            for (int y = 3; y <= 12; y++) {
                if (x >= 8 && x <= 11 && y >= 6 && y <= 8) {
                    continue;
                }
                if (random.nextDouble() < 0.5) {
                    if (random.nextDouble() < 0.25) {
                        walls.add(new IronWall(x, y));
                    } else {
                        walls.add(new BrickWall(x, y));
                    }
                }
            }
        }

        walls.add(new IronWall(0, 1));
        walls.add(new IronWall(19, 1));
        walls.add(new IronWall(9, 1));
        walls.add(new IronWall(0, 13));
        walls.add(new IronWall(19, 13));
        walls.add(new IronWall(9, 13));
        walls.add(new IronWall(4, 7));
        walls.add(new IronWall(15, 7));
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public int getEnemyCount() {
        return enemyCount;
    }

    public int getEnemySpeed() {
        return enemySpeed;
    }

    public int getEnemyShootCooldown() {
        return enemyShootCooldown;
    }

    public ArrayList<Wall> getWalls() {
        return walls;
    }

    public String getLevelName() {
        String[] names = {
            "第一关：新兵训练营",
            "第二关：战场初现",
            "第三关：艰难险阻",
            "第四关：精英挑战",
            "第五关：终极对决"
        };
        return names[Math.min(levelNumber - 1, names.length - 1)];
    }
}