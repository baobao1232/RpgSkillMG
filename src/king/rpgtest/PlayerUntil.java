package king.rpgtest;

public class PlayerUntil {
    public static int critPlayer(int str, int dex, int damage, int entityDef) {
        double critChance = dex * 0.02; //Mỗi diểm DEX Tăng 0.2% tỉ lệ crit
        int totalDamage = str + damage - entityDef;
        double random = Math.random() * 100;
        if (random <= critChance) {
            totalDamage *= 2;
        }

        return totalDamage;
    }

    public static int critMob(int str, int dex, int damage) {
        double critChance = dex * 0.02; //Mỗi diểm DEX Tăng 0.2% tỉ lệ crit
        int totalDamage = str + damage;
        double random = Math.random() * 100;
        if (random <= critChance) {
            totalDamage *= 2;
        }

        return totalDamage;
    }
}
