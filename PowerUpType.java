public enum PowerUpType {
    SPEED("速度提升", "提升坦克移动速度"),
    BULLET_SPEED("子弹加速", "提升子弹发射速度"),
    SHIELD("护盾", "玩家和老鹰短暂无敌保护"),
    BASE_PROTECT("老鹰保护", "老鹰获得额外保护墙"),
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