import java.io.*;
import java.util.*;


 /* Main class for the Simple Lottery App.*/
public class Main {
    // The name of the file that stores the information taken from the participants
    private final String FILE_NAME = "Info.txt";

    // Some things required in the main code
    Scanner scanner = new Scanner(System.in);
    Random rand = new Random();

    // Store the winning three numbers
    ArrayList<Integer> Winners = new ArrayList<>();
    // Map through our file and stores the element as uniquekey and Parcipant Map
    HashMap<String, Participant> Data = new HashMap<>();
    // Stores the UniqueIDs of participants who matched at least one winning number
    ArrayList<String> WinnerList = new ArrayList<>();

    /**
     * Checks if Info.txt exists (creating it if not) and loads all participant
     * records into the Data HashMap when the program starts.
     */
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

        // Open Info.txt and read each saved participant line by line
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                // Split line formatted as: UniqueID|Name|num1,num2,num3
                String[] parts = line.split("\\|");
                if (parts.length < 3) continue;

                String UniqueID = parts[0].trim();
                String Name = parts[1].trim();
                String[] numTokens = parts[2].split(",");

                // Convert string tokens into a list of Integer lottery numbers
                ArrayList<Integer> numbers = new ArrayList<>();
                for (String token : numTokens) {
                    numbers.add(Integer.parseInt(token.trim()));
                }

                // Reconstruct the Participant object and store it in the HashMap
                Participant par = new Participant(Name, UniqueID, numbers);
                Data.put(UniqueID, par);
            }
        } catch (IOException e) {
            System.out.println("Error reading Info.txt: " + e.getMessage());
        }
    }

    /**
     * Appends a single newly registered participant's information
     * to Info.txt in the format: UniqueID|Name|num1,num2,num3
     */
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

    /**
     * Asks the user for a Name, UniqueID, and 3 unique lottery numbers (1-30).
     * Validates that the ID is not already registered and saves the participant
     * both in memory (Data) and on disk (Info.txt).
     */
    public void Register() {
        System.out.print("Enter your Name: ");
        String Name = scanner.next();

        boolean a = true;
        String UniqueID = "";
        while (a) {
            System.out.print("Entery your UniqueID please: ");
            UniqueID = scanner.next();

            // Prevent duplicate IDs or empty input
            if (Data.containsKey(UniqueID)) {
                System.out.println("This key already exist.");
                return;
            } else if (UniqueID.isEmpty()) {
                System.out.println("You didn't Enter anything");
            } else {
                a = false;
            }
        }

        // Collect 3 distinct numbers between 1 and 30 from the user
        ArrayList<Integer> numbers = new ArrayList<>();
        int i = 0;
        System.out.println("Enter your 3 lottery numbers");
        while (i < 3) {
            System.out.print("Enter (1-30): ");
            int b = scanner.nextInt();
            if (numbers.contains(b)) {
                System.out.println("You already choose this number");
            } else if (b > 30 || b < 1) {
                System.out.println("This number is not allowed choose between (1-30)");
            } else {
                numbers.add(b);
                i++;
            }
            System.out.println("\n");
        }

        // Create Participant, add to HashMap, and persist to Info.txt
        Participant par = new Participant(Name, UniqueID, numbers);
        Data.put(UniqueID, par);
        AddToFile(par);
        System.out.println("Name " + Name + " :Unique ID " + UniqueID + "Is Created");
    }

    /**
     * Generates 3 unique random winning numbers between 1 and 30
     * and prints them to the console.
     */
    public void Generate() {
        Winners = new ArrayList<Integer>();
        int i = 0;
        while (i < 3) {
            int y = rand.nextInt(30);
            y++;
            // Skip if the number was already generated
            if (Winners.contains(y)) {
                continue;
            } else {
                Winners.add(y);
                i++;
            }
        }
        System.out.println(Winners);
    }

    /**
     * Compares each registered participant's numbers against the generated
     * winning numbers. Anyone matching at least 1 number is added to WinnerList
     * and displayed.
     */
    public void IdentifyWinner() {
        WinnerList = new ArrayList<>();
        if (Winners.isEmpty()) {
            System.out.println("Pleace generate the winner numbers first");
            return;
        }

        // Iterate through all registered participant IDs
        Set<String> x = Data.keySet();
        Iterator<String> iter = x.iterator();
        while (iter.hasNext()) {
            int i = 0;
            String v = iter.next();
            Participant part = Data.get(v);

            // Count how many numbers match the winning numbers
            Iterator<Integer> it = part.LotteryNumber.iterator();
            while (it.hasNext()) {
                if (Winners.contains(it.next())) {
                    i++;
                }
            }
            // Qualify as a winner if at least one number matched
            if (i >= 1) {
                WinnerList.add(v);
            }
        }

        // Print the names of all winners, or notify if no one won
        if (WinnerList.size() == 0) {
            System.out.println("NO ONE WON, SORRY");
        } else {
            System.out.println("-----------The winners are----------");
            Iterator<String> iti = WinnerList.iterator();
            while (iti.hasNext()) {
                System.out.println(Data.get(iti.next()).Name);
            }
        }
    }

    /**
     * Displays the winning lottery numbers if they have been generated.
     */
    public void LotteryResults() {
        if (Winners.isEmpty()) {
            System.out.println("The winner numbers are not generated");
            return;
        }

        System.out.println("------The winner numbers are--------");
        System.out.println(Winners);
    }

    /**
     * Searches for a participant by UniqueID in the Data HashMap
     * and prints their name, ID, and chosen lottery numbers.
     */
    public void Search() {
        System.out.println("Enter the unique ID pleace: ");
        String ID = scanner.next();
        if (!Data.containsKey(ID)) {
            System.out.println("This unique ID is not registered");
            return;
        }

        Participant y = Data.get(ID);
        System.out.println("------------This Unique ID belogns To-------");
        System.out.println("Name: " + y.Name);
        System.out.println("Unique ID: " + y.UniqueID);
        for (int i = 0; i < 3; i++) {
            Integer a = y.LotteryNumber.get(i);
            System.out.println("Lottery numbers: " + String.valueOf(a));
        }
    }

    /**
     * Entry point of the application. Loads existing data from Info.txt
     * and displays the interactive menu loop until the user chooses option 6.
     */
    public void main(String[] args) {
        FileFunction();
        int var = 0;
        while (var != 6) {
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

            // Execute the action selected by the user
            switch (var) {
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