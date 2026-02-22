import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class FilipinoDishFrenzy {

    static Scanner scanner = new Scanner(System.in);
    static Random random = new Random();

    static final String[] mainDishes = {"Adobo", "Sinigang", "Kare-Kare", "Lechon", "Pancit", "Bistek", "Laing", "Tinola", "Caldereta", "Menudo"};
    static final String[] desserts = {"Halo-Halo", "Leche Flan", "Bibingka", "Turon", "Ube Halaya", "Cassava Cake", "Puto", "Kutsinta", "Maja Blanca", "Buko Pandan"};
    static final String[] appetizers = {"Lumpia", "Tokwa't Baboy", "Kilawin", "Chicharon", "Ensaladang Talong", "Ukoy", "Sisig", "Manggang Hilaw", "Tinapa Rolls", "Bagnet"};
    static final String[] drinks = {"Sago't Gulaman", "Buko Juice", "Calamansi Juice", "Salabat", "Taho", "Melon Juice", "Cucumber Lemonade", "Iced Tea", "Mango Shake", "Avocado Shake"};
   
    static final Map<String, String> orders = new HashMap<>();
    static int health = 5;
    static boolean gameRunning = true;
    static int maxOrders;
    static int interval;
    static Set<String> houseKeys = new HashSet<>();
    static int score = 0; // Track the player's score
    static final String LEADERBOARD_FILE = "leaderboard.txt";

    public static void main(String[] args) {
        showTitleScreen();

        
        String choice = scanner.nextLine().trim();

        if (choice.equals("1")) {
            setupDifficulty();
            generateHouseKeys();

            Thread orderSpawner = new Thread(() -> {
                while (gameRunning && orders.size() < maxOrders) {
                    try {
                        Thread.sleep(interval);
                        spawnOrder();
                        if (orders.size() >= maxOrders) {
                            gameRunning = false;
                            System.out.println("\nToo many unserved orders! Game Over.");
                        }
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            });

            orderSpawner.start();

            while (gameRunning) {
                displayMap();
                System.out.print("Serve order (e.g., 2A) or type 'quit': ");
                String input = scanner.nextLine().trim().toUpperCase();

                if (input.equals("QUIT")) {
                    gameRunning = false;
                    orderSpawner.interrupt();
                    System.out.println("Salamat sa paglalaro ng Filipino Dish Frenzy!");
                    break;
                } else if (orders.containsKey(input)) {
                    System.out.println("Served: " + orders.remove(input));
                } else {
                    System.out.println("Invalid or empty order. -1 health.");
                    health--;
                    if (health <= 0) {
                        System.out.println("\nGame Over! You ran out of health.");
                        gameRunning = false;
                        break;
                    }
                }
            }
            saveScore();
        } else if (choice.equals("2")) {
            displayLeaderboard();
        } else {
            System.out.println("Goodbye!");
        }
    }

    static void showTitleScreen() {
        System.out.println("""
                                  
                                                                    
                                                                    
        ░░░▒▓▓▓▓▓▒░░                             
        ░▓██▒▒░░░▒▒██▒░░░░░░░                     
       ░██░░        ░█████████▒░                 
      ░▓█░           ░▒░░   ░░▓█▒░               
      ░█▓             ░░      ░▒█▒░              
      ░█▓░             ▒       ░▓█░              
   ░▒████░             █░     ░░▒█░              
 ░▓█▓░░░             ░░█░    ░▓░██░              
░██░░                ░█▓   ░▒▓░██░               
░█▒       ░░        ░█▓░░▒█░░██▒                 
░██▒        ░▓░   ░▓███▓░░░░░▓█░░                 
░▒█▓░           ░████░         ▒█░                  
░█▒     ░░     ░██▒░           ░██░                 
▒█▒░     ░░░░░▒█▒         ░░ ░░░░██░                
░▓█░░      ░░▓█      ░░░░▓███▓▓▒░░░░                
▒██▒░ ░  ░░░█░░ ░░▒██▓▒░                          
░░▒▓█████████░░▓█▓░░                                 
      ░░░  ░██▓█░                                                                   
            ░░░░   ██████╗██████╗  █████╗ ███████╗██╗   ██╗    ██╗  ██╗██╗   ██╗███████╗██╗███╗   ██╗ █████╗ 
                  ██╔════╝██╔══██╗██╔══██╗╚══███╔╝╚██╗ ██╔╝    ██║ ██╔╝██║   ██║██╔════╝██║████╗  ██║██╔══██╗
                  ██║     ██████╔╝███████║  ███╔╝  ╚████╔╝     █████╔╝ ██║   ██║███████╗██║██╔██╗ ██║███████║
                  ██║     ██╔══██╗██╔══██║ ███╔╝    ╚██╔╝      ██╔═██╗ ██║   ██║╚════██║██║██║╚██╗██║██╔══██║
                  ╚██████╗██║  ██║██║  ██║███████╗   ██║       ██║  ██╗╚██████╔╝███████║██║██║ ╚████║██║  ██║
                   ╚═════╝╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝   ╚═╝       ╚═╝  ╚═╝ ╚═════╝ ╚══════╝╚═╝╚═╝  ╚═══╝╚═╝  ╚═╝                                             
                                      
       
                         ██╗       ███████╗████████╗ █████╗ ██████╗ ████████╗     ██████╗  █████╗ ███╗   ███╗███████╗
                        ███║       ██╔════╝╚══██╔══╝██╔══██╗██╔══██╗╚══██╔══╝    ██╔════╝ ██╔══██╗████╗ ████║██╔════╝
                        ╚██║       ███████╗   ██║   ███████║██████╔╝   ██║       ██║  ███╗███████║██╔████╔██║█████╗  
                         ██║       ╚════██║   ██║   ██╔══██║██╔══██╗   ██║       ██║   ██║██╔══██║██║╚██╔╝██║██╔══╝  
                         ██║██╗    ███████║   ██║   ██║  ██║██║  ██║   ██║       ╚██████╔╝██║  ██║██║ ╚═╝ ██║███████╗
                         ╚═╝╚═╝    ╚══════╝   ╚═╝   ╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝        ╚═════╝ ╚═╝  ╚═╝╚═╝     ╚═╝╚══════╝         

                                       ██████╗        ███╗   ███╗███████╗███╗   ██╗██╗   ██╗
                                       ╚════██╗       ████╗ ████║██╔════╝████╗  ██║██║   ██║
                                        █████╔╝       ██╔████╔██║█████╗  ██╔██╗ ██║██║   ██║
                                       ██╔═══╝        ██║╚██╔╝██║██╔══╝  ██║╚██╗██║██║   ██║
                                       ███████╗██╗    ██║ ╚═╝ ██║███████╗██║ ╚████║╚██████╔╝
                                        ╚══════╝╚═╝    ╚═╝     ╚═╝╚══════╝╚═╝  ╚═══╝ ╚═════╝           
""");

    }

    static void setupDifficulty() {
        System.out.println("\n" +
                    "███████╗███████╗██╗     ███████╗ ██████╗████████╗    ██████╗ ██╗███████╗███████╗██╗ ██████╗██╗   ██╗██╗  ████████╗██╗   ██╗   \n" +
                    "██╔════╝██╔════╝██║     ██╔════╝██╔════╝╚══██╔══╝    ██╔══██╗██║██╔════╝██╔════╝██║██╔════╝██║   ██║██║  ╚══██╔══╝╚██╗ ██╔╝██╗\n" +
                    "███████╗█████╗  ██║     █████╗  ██║        ██║       ██║  ██║██║█████╗  █████╗  ██║██║     ██║   ██║██║     ██║    ╚████╔╝ ╚═╝\n" +
                    "╚════██║██╔══╝  ██║     ██╔══╝  ██║        ██║       ██║  ██║██║██╔══╝  ██╔══╝  ██║██║     ██║   ██║██║     ██║     ╚██╔╝  ██╗\n" +
                    "███████║███████╗███████╗███████╗╚██████╗   ██║       ██████╔╝██║██║     ██║     ██║╚██████╗╚██████╔╝███████╗██║      ██║   ╚═╝\n" +
                    "╚══════╝╚══════╝╚══════╝╚══════╝ ╚═════╝   ╚═╝       ╚═════╝ ╚═╝╚═╝     ╚═╝     ╚═╝ ╚═════╝ ╚═════╝ ╚══════╝╚═╝      ╚═╝     \n" +
                    "                            ██╗       ███████╗ █████╗ ███████╗██╗   ██╗\n" +
                    "                           ███║       ██╔════╝██╔══██╗██╔════╝╚██╗ ██╔╝\n" +
                    "                           ╚██║       █████╗  ███████║███████╗ ╚████╔╝ \n" +
                    "                            ██║       ██╔══╝  ██╔══██║╚════██║  ╚██╔╝  \n" +
                    "                            ██║██╗    ███████╗██║  ██║███████║   ██║   \n" +
                    "                            ╚═╝╚═╝    ╚══════╝╚═╝  ╚═╝╚══════╝   ╚═╝ \n" +
                    "                         ██████╗        ███╗   ███╗███████╗██████╗ ██╗██╗   ██╗███╗   ███╗\n" +
                    "                         ╚════██╗       ████╗ ████║██╔════╝██╔══██╗██║██║   ██║████╗ ████║\n" +
                    "                          █████╔╝       ██╔████╔██║█████╗  ██║  ██║██║██║   ██║██╔████╔██║\n" +
                    "                         ██╔═══╝        ██║╚██╔╝██║██╔══╝  ██║  ██║██║██║   ██║██║╚██╔╝██║\n" +
                    "                         ███████╗██╗    ██║ ╚═╝ ██║███████╗██████╔╝██║╚██████╔╝██║ ╚═╝ ██║\n" +
                    "                         ╚══════╝╚═╝    ╚═╝     ╚═╝╚══════╝╚═════╝ ╚═╝ ╚═════╝ ╚═╝     ╚═╝\n" +
                    "                          ██████╗        ██╗  ██╗ █████╗ ██████╗ ██████╗ \n" +
                    "                          ╚════██╗       ██║  ██║██╔══██╗██╔══██╗██╔══██╗\n" +
                    "                           █████╔╝       ███████║███████║██████╔╝██║  ██║\n" +
                    "                           ╚═══██╗       ██╔══██║██╔══██║██╔══██╗██║  ██║\n" +
                    "                          ██████╔╝██╗    ██║  ██║██║  ██║██║  ██║██████╔╝\n" +
                    "                          ╚═════╝ ╚═╝    ╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝╚═════╝  \n");

        String input = scanner.nextLine();
        switch (input) {
            case "1" -> { interval = 10000; maxOrders = 10; houseKeys = Set.of("1A", "1D", "2A", "2D"); }
            case "2" -> { interval = 8000; maxOrders = 15; houseKeys = Set.of("1A", "1D", "2A", "2D", "3A", "3D"); }
            case "3" -> { interval = 5000; maxOrders = 20; houseKeys = Set.of("1A", "1D", "2A", "2D", "3A", "3D", "4A", "4D"); }
            default -> {
                System.out.println("Invalid choice. Defaulting to Medium.");
                interval = 8000; maxOrders = 15; houseKeys = Set.of("1A", "1D", "2A", "2D", "3A", "3D");
            }
        }
        
    }

    static void generateHouseKeys() {
        // Already handled via Set.of in setupDifficulty
    }

    static void spawnOrder() {
        List<String> emptyHouses = new ArrayList<>(houseKeys);
        emptyHouses.removeAll(orders.keySet());
        if (!emptyHouses.isEmpty()) {
            String house = emptyHouses.get(random.nextInt(emptyHouses.size()));
            String dish;
            int category = random.nextInt(4); // Randomly select category: 0 = Main, 1 = Dessert, 2 = Appetizer, 3 = Drinks
            if (category == 0) {
                dish = mainDishes[random.nextInt(mainDishes.length)];
            } else if (category == 1) {
                dish = desserts[random.nextInt(desserts.length)];
            } else if (category == 2) {
                dish = appetizers[random.nextInt(appetizers.length)];
            } else {
                dish = drinks[random.nextInt(drinks.length)];
            }
            orders.put(house, dish);
        
            System.out.println("\n*** NEW ORDER ***");
            System.out.println("House: " + house + " | Dish: " + dish);
            System.out.println("Make sure to serve it before it's too late!");
        }
    }

    

    static void displayMap() {
        System.out.println("\nCurrent Orders Map:");
        for (String road : List.of("1", "2", "3", "4")) {
            if (houseKeys.contains(road + "A") || houseKeys.contains(road + "D")) {
                System.out.print("Road " + road + ": ");
                System.out.print("[" + (orders.containsKey(road + "A") ? "📦" : " ") + "] A --- D [" + (orders.containsKey(road + "D") ? "📦" : " ") + "]");
                System.out.println();
                }
        }
        System.out.println("Health: " + health + ", Active Orders: " + orders.size());
    }
    static void saveScore() {
        System.out.print("Enter your name: ");
        String name = scanner.nextLine().trim();
        
        while (gameRunning) {
            displayMap();
            System.out.print("Serve order (e.g., 2A) or type 'quit': ");
            String input = scanner.nextLine().trim().toUpperCase();
        
            if (input.equals("QUIT")) {
                System.out.println("You chose to quit the game.");
                System.out.print("Do you want to save your score? (yes/no): ");
                String saveChoice = scanner.nextLine().trim().toLowerCase();
        
                if (saveChoice.equals("yes")) {
                    saveScore(); // Save the player's score
                    System.out.println("Your score has been saved!");
                } else {
                    System.out.println("Your score was not saved.");
                }
        
                System.out.println("Salamat sa paglalaro ng Filipino Dish Frenzy!");
                gameRunning = false;
                break;
            } else if (orders.containsKey(input)) {
                String dish = orders.remove(input);
                System.out.println("Served: " + dish);
                score += 10; // Add points for serving an order
            } else {
                System.out.println("Invalid or empty order. -1 health.");
                health--;
                if (health <= 0) {
                    System.out.println("\nGame Over! You ran out of health.");
                    saveScore(); // Save the player's score when the game ends
                    gameRunning = false;
                    break;
                }
            }
        }
        

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LEADERBOARD_FILE, true))) {
            writer.write(name + " - " + score);
            writer.newLine();
            System.out.println("Your score has been saved!");
        } catch (IOException e) {
            System.out.println("Error saving score: " + e.getMessage());
        }
    }

    static void displayLeaderboard() {
        System.out.println("\n=== Leaderboard ===");
        try (BufferedReader reader = new BufferedReader(new FileReader(LEADERBOARD_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("No leaderboard found. Play the game to create one!");
        } catch (IOException e) {
            System.out.println("Error reading leaderboard: " + e.getMessage());
        }
    }
}
