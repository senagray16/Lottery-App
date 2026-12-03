import java.util.*;

public class Participant {
    String Name;
    String UniqueID;
    ArrayList<Integer> LotteryNumber;
    public Participant(String Name, String UniqueID, ArrayList<Integer> LotteryNumber){
        this.Name = Name;
        this.UniqueID = UniqueID;
        this.LotteryNumber = LotteryNumber;
    }
}
