import java.io.*;
import java.util.*;

public class Main{
    private final String FILE_NAME = "Info.txt";

    Scanner scanner = new Scanner(System.in);
    Random rand = new Random();


    ArrayList<Integer> Winners = new ArrayList<>();
    HashMap<String,Participant> Data = new HashMap<>();

    ArrayList<String> WinnerList = new ArrayList<>();

    public void FileFunction() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("Errore while creating the file");
            }
            return;
        }


        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split("\\|");
                if (parts.length < 3) continue;

                String UniqueID = parts[0].trim();
                String Name = parts[1].trim();
                String[] numTokens = parts[2].split(",");

                ArrayList<Integer> numbers = new ArrayList<>();
                for (String token : numTokens) {
                    numbers.add(Integer.parseInt(token.trim()));
                }

                Participant par = new Participant(Name, UniqueID, numbers);
                Data.put(UniqueID, par);
            }
        } catch (IOException e) {
            System.out.println("Error reading Info.txt: " + e.getMessage());
        }

    }
    public void AddToFile(Participant par) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            String nums = par.LotteryNumber.get(0) + "," +
                    par.LotteryNumber.get(1) + "," +
                    par.LotteryNumber.get(2);
            writer.write(par.UniqueID + "|" + par.Name + "|" + nums);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving to Info.txt: " + e.getMessage());
        }
    }

    public void Register(){
        System.out.print("Enter your Name: ");

        String Name = scanner.next();

        boolean a = true;
        String UniqueID = "";
        while (a){
            System.out.print("Entery your UniqueID please: ");
            UniqueID = scanner.next();

            if (Data.containsKey(UniqueID)){
                System.out.println("This key already exist.");
                return;
            }else if(UniqueID.isEmpty()){
                System.out.println("You didn't Enter anything");
            }else{
                a = false;
            }
        }
        ArrayList<Integer> numbers = new ArrayList<>();
        int i = 0;
        System.out.println("Enter your 3 lottery numbers");
        while(i<3){
            System.out.print("Enter (1-30): ");
            int b = scanner.nextInt();
            if (numbers.contains(b)){
                System.out.println("You already choose this number");
            } else if (b>30 || b<1) {
                System.out.println("This number is not allowed choose between (1-30)");
            } else{
                numbers.add(b);
                i++;
            }
            System.out.println("\n");
        }
        Participant par = new Participant(Name,UniqueID,numbers);
        Data.put(UniqueID,par);
        AddToFile(par);
        System.out.println("Name "+Name+" :Unique ID "+UniqueID + "Is Created");
    }
    public void Generate(){
        Winners = new ArrayList<Integer>();
        int i = 0;
        while(i<3){
            int y = rand.nextInt(30);
            y ++;
            if (Winners.contains(y)){
                continue;
            }else{
                Winners.add(y);
                i++;
            }
        }
        System.out.println(Winners);
    }
    public void IdentifyWinner(){
        WinnerList = new ArrayList<>();
        if (Winners.isEmpty()){
            System.out.println("Pleace generate the winner numbers first");
            return;
        }
        Set<String> x = Data.keySet();
        Iterator<String> iter = x.iterator();
        while(iter.hasNext()){

            int i = 0;
            String v = iter.next();
            Participant part = Data.get(v);
            Iterator<Integer> it = part.LotteryNumber.iterator();
            while(it.hasNext()){
                if (Winners.contains(it.next())){
                    i++;
                }
            }
            if (i>=1){
                WinnerList.add(v);
            }
        }

        if (WinnerList.size()==0){
            System.out.println("NO ONE WON, SORRY");
        }else{
            System.out.println("-----------The winners are----------");
            Iterator<String> iti = WinnerList.iterator();
            while(iti.hasNext()){
                System.out.println(Data.get(iti.next()).Name);
            }
        }
    }
    public void LotteryResults(){
        if (Winners.isEmpty()){
            System.out.println("The winner numbers are not generated");
            return;
        }

        System.out.println("------The winner numbers are--------");
        System.out.println(Winners);
    }
    public void Search(){
        System.out.println("Enter the unique ID pleace: ");
        String ID = scanner.next();
        if (!Data.containsKey(ID)){
            System.out.println("This unique ID is not registered");
            return;
        }

        Participant y = Data.get(ID);
        System.out.println("------------This Unique ID belogns To-------");
        System.out.println("Name: "+y.Name);
        System.out.println("Unique ID: " + y.UniqueID);
        for (int i=0; i<3;i++){
            Integer a = y.LotteryNumber.get(i);
            System.out.println("Lottery numbers: "+ String.valueOf(a));
        }
    }


    public void main(String[] args){
        FileFunction();
        int var = 0;
        while(var != 6){
            System.out.println("--------------------------");
            System.out.println("----Simple Lottery App----");
            System.out.println("--------------------------");

            System.out.println("1. To register a participant\n" +
                    "2. Generate winning Number\n" +
                    "3. Identify the winner\n" +
                    "4. Display the winning lotery\n" +
                    "5. Search a participant\n" +
                    "6. quit the program");
            System.out.print("Enter The number of what you want to perform: ");
            var = scanner.nextInt();

            switch (var){
                case 1:
                    Register();
                    break;
                case 2:
                    Generate();
                    break;
                case 3:
                    IdentifyWinner();
                    break;
                case 4:
                    LotteryResults();
                    break;
                case 5:
                    Search();
                    break;
            }
        }
    }
}