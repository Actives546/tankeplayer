public enum PowerUpType {
    SPEED("速度提升", "提升坦克移动速度"),
    BULLET_SPEED("子弹加速", "提升子弹发射速度"),
    SHIELD("护盾", "短暂无敌保护"),
    LIFE("生命增加", "增加一条生命"),
    BOMB("炸弹", "消灭所有敌人");

    private final String name;
    private final String description;

    PowerUpType(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}