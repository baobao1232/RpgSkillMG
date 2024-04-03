package king.rpgtest.PlayerData;

public class Stats {

    private int HP;
    private int MP;
    private int STR;
    private int DEX;
    private int AP;
    private int SPD;

    // Constructor
    public Stats(int HP, int MP, int STR, int DEX, int AP, int SPD) {
        this.HP = HP;
        this.MP = MP;
        this.STR = STR;
        this.DEX = DEX;
        this.AP = AP;
        this.SPD = SPD;
    }
    //get
    public int getSTR(){
        return STR;
    }

    public int getHP(){
        return HP;
    }

    public int getMP(){
        return MP;
    }
    //set
    public void setSTR(int STR) {
        this.STR = STR;
    }


    // Phương thức để chuyển đổi thành chuỗi JSON
    public String toJSON() {
        return "{\"HP\":" + HP + ",\"MP\":" + MP + ",\"STR\":" + STR + ",\"DEX\":" + DEX + ",\"AP\":" + AP + ",\"SPD\":" + SPD + "}";
    }
}
