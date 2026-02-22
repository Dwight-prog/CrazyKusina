import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class CrazyKusina1{
    static class Order {
        String dishName;
        int tableNumber;
        boolean isKarenOrder;

        Order(String dishName, int tableNumber, boolean isKarenOrder) {
            this.dishName = dishName;
            this.tableNumber = tableNumber;
            this.isKarenOrder = isKarenOrder;
        }

        @Override
        public String toString() {
            return (isKarenOrder ? "[KAREN] " : "") + dishName + " for Table " + tableNumber;
        }
    }

    static final String HIGH_SCORE_FILE = "highscores.txt";
    static final int CONSOLE_WIDTH = 80; // Approximate console width to right align orders
    static final int TURN_TIME_LIMIT = 20; // seconds per turn
    
    // ASCII art for the starting screen
    static final String CRAZY_KUSINA_ASCII_ART = """
                                                                  
                                                                                                          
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
                                ░░░░
                                     ██████╗██████╗  █████╗ ███████╗██╗   ██╗    ██╗  ██╗██╗   ██╗███████╗██╗███╗   ██╗ █████╗                    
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
                                ██████╗        ██╗███╗   ██╗███████╗████████╗██████╗ ██╗   ██╗ ██████╗████████╗██╗ ██████╗ ███╗   ██╗███████╗
                                ╚════██╗       ██║████╗  ██║██╔════╝╚══██╔══╝██╔══██╗██║   ██║██╔════╝╚══██╔══╝██║██╔═══██╗████╗  ██║██╔════╝
                                 █████╔╝       ██║██╔██╗ ██║███████╗   ██║   ██████╔╝██║   ██║██║        ██║   ██║██║   ██║██╔██╗ ██║███████╗
                                ██╔═══╝        ██║██║╚██╗██║╚════██║   ██║   ██╔══██╗██║   ██║██║        ██║   ██║██║   ██║██║╚██╗██║╚════██║
                                ███████╗██╗    ██║██║ ╚████║███████║   ██║   ██║  ██║╚██████╔╝╚██████╗   ██║   ██║╚██████╔╝██║ ╚████║███████║
                                ╚══════╝╚═╝    ╚═╝╚═╝  ╚═══╝╚══════╝   ╚═╝   ╚═╝  ╚═╝ ╚═════╝  ╚═════╝   ╚═╝   ╚═╝ ╚═════╝ ╚═╝  ╚═══╝╚══════╝
                                ██████╗        ███████╗██╗  ██╗██╗████████╗     ██████╗  █████╗ ███╗   ███╗███████╗
                                ╚════██╗       ██╔════╝╚██╗██╔╝██║╚══██╔══╝    ██╔════╝ ██╔══██╗████╗ ████║██╔════╝
                                 █████╔╝       █████╗   ╚███╔╝ ██║   ██║       ██║  ███╗███████║██╔████╔██║█████╗  
                                 ╚═══██╗       ██╔══╝   ██╔██╗ ██║   ██║       ██║   ██║██╔══██║██║╚██╔╝██║██╔══╝  
                                ██████╔╝██╗    ███████╗██╔╝ ██╗██║   ██║       ╚██████╔╝██║  ██║██║ ╚═╝ ██║███████╗
                                ╚═════╝ ╚═╝    ╚══════╝╚═╝  ╚═╝╚═╝   ╚═╝        ╚═════╝ ╚═╝  ╚═╝╚═╝     ╚═╝╚══════╝
                                            
    """;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean exitGame = false;

        while (!exitGame) {
            clearConsole();
            // Display the ASCII art at the start
            System.out.println(CRAZY_KUSINA_ASCII_ART);

            String menuChoice = scanner.nextLine().trim();
            switch (menuChoice) {
                case "1":
                    exitGame = !playGameLoop(scanner);
                    break;
                case "2":
                    showInstructions(scanner);
                    break;
                case "3":
                    System.out.println("Thanks for visiting! Goodbye.");
                    exitGame = true;
                    break;
                default:
                    System.out.println("❌ Invalid option. Please try again.");
                    pause(scanner);
            }
        }

        scanner.close();
    }

    static boolean playGameLoop(Scanner scanner) {
        int difficulty = selectDifficulty(scanner);
        boolean playAgain = true;

        while (playAgain) {
            int gameResult = startGame(scanner, difficulty);
            if (gameResult == 0) {
                playAgain = false;
            } else if (gameResult == 1) {
                // restart same difficulty
            } else if (gameResult == 2) {
                difficulty = selectDifficulty(scanner);
            } else if (gameResult == 3) {
                // Return to menu
                return false;
            }
        }
        return false;
    }
    static final String DIFFICULTY_ASCII_ART = """
                    ███████╗███████╗██╗     ███████╗ ██████╗████████╗    ██████╗ ██╗███████╗███████╗██╗ ██████╗██╗   ██╗██╗    ████████╗██╗   ██╗
                    ██╔════╝██╔════╝██║     ██╔════╝██╔════╝╚══██╔══╝    ██╔══██╗██║██╔════╝██╔════╝██║██╔════╝██║   ██║██║    ╚══██╔══╝╚██╗ ██╔╝
                    ███████╗█████╗  ██║     █████╗  ██║        ██║       ██║  ██║██║█████╗  █████╗  ██║██║     ██║   ██║██║       ██║    ╚████╔╝ 
                    ╚════██║██╔══╝  ██║     ██╔══╝  ██║        ██║       ██║  ██║██║██╔══╝  ██╔══╝  ██║██║     ██║   ██║██║       ██║     ╚██╔╝  
                    ███████║███████╗███████╗███████╗╚██████╗   ██║       ██████╔╝██║██║     ██║     ██║╚██████╗╚██████╔╝███████╗  ██║      ██║   
                    ╚══════╝╚══════╝╚══════╝╚══════╝ ╚═════╝   ╚═╝       ╚═════╝ ╚═╝╚═╝     ╚═╝     ╚═╝ ╚═════╝ ╚═════╝ ╚══════╝  ╚═╝      ╚═╝   
                                                                                                                                      
                                        ██╗            ███████╗ █████╗ ███████╗██╗   ██╗
                                        ███║           ██╔════╝██╔══██╗██╔════╝╚██╗ ██╔╝
                                        ╚██║           █████╗  ███████║███████╗ ╚████╔╝ 
                                         ██║           ██╔══╝  ██╔══██║╚════██║  ╚██╔╝  
                                         ██║██╗        ███████╗██║  ██║███████║   ██║   
                                         ╚═╝╚═╝        ╚══════╝╚═╝  ╚═╝╚══════╝   ╚═╝   
                                                         
                                     ██████╗        ███╗   ███╗███████╗██████╗ ██╗██╗   ██╗███╗   ███╗
                                     ╚════██╗       ████╗ ████║██╔════╝██╔══██╗██║██║   ██║████╗ ████║
                                      █████╔╝       ██╔████╔██║█████╗  ██║  ██║██║██║   ██║██╔████╔██║
                                     ██╔═══╝        ██║╚██╔╝██║██╔══╝  ██║  ██║██║██║   ██║██║╚██╔╝██║
                                     ███████╗██╗    ██║ ╚═╝ ██║███████╗██████╔╝██║╚██████╔╝██║ ╚═╝ ██║
                                     ╚══════╝╚═╝    ╚══════╝╚═╝  ╚═╝╚══════╝╚════╝ ╚═════╝ ╚═╝     ╚═╝
        
                                                                          
                                     ██████╗        ██╗  ██╗ █████╗ ██████╗ ██████╗ 
                                     ╚════██╗       ██║  ██║██╔══██╗██╔══██╗██╔══██╗
                                      █████╔╝       ███████║███████║██████╔╝██║  ██║
                                      ╚═══██╗       ██╔══██║██╔══██║██╔══██╗██║  ██║
                                     ██████╔╝██╗    ██║  ██║██║  ██║██║  ██║██████╔╝
                                     ╚═════╝ ╚═╝    ╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝╚═════╝ 
        """;

    static int selectDifficulty(Scanner scanner) {
        clearConsole();
        System.out.println(DIFFICULTY_ASCII_ART);
        int difficulty = 0;
        while (true) {
            System.out.print("Your choice: ");
            String diffInput = scanner.nextLine().trim();
            if (diffInput.matches("[123]")) {
                difficulty = Integer.parseInt(diffInput);
                break;
            }
            System.out.println("❌ Invalid input. Please enter 1, 2, or 3.");
        }
        return difficulty;
    }

    static int startGame(Scanner scanner, int difficulty) {
    final ArrayDeque<Order> orderQueue = new ArrayDeque<>();
    Random random = new Random();
    int score = 0;
    int lives = 3;
    int turn = 0;

    String[] dishes = { "Adobo", "Sinigang", "Kare-Kare", "Lechon", "Pancit", "Halo-Halo" };

    System.out.print("Enter your name: ");
    String playerName = scanner.nextLine();

    int minOrders = 1, maxOrders = 1;
    int totalTimeLimitSeconds = 210; // Easier: 3:30 for Easy
    switch (difficulty) {
        case 2:
            minOrders = 1;
            maxOrders = 1;
            totalTimeLimitSeconds = 270; // Easier: 4:30 for Medium
            break;
        case 3:
            minOrders = 1;
            maxOrders = 2;
            totalTimeLimitSeconds = 330; // Easier: 5:30 for Hard
            break;
    }

    AtomicBoolean karenActive = new AtomicBoolean(false);

    // Timer for ending the game after the total time limit
    long gameStartTime = System.currentTimeMillis();

    // Rotate Karen orders every 1 second (updated from 2 seconds)
    Thread karenThread = new Thread(() -> {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(1000); // 1 second interval
                if (!karenActive.get()) continue;

                synchronized (orderQueue) {
                    if (orderQueue.isEmpty()) continue;
                    Order first = orderQueue.pollFirst();
                    if (first != null) {
                        orderQueue.addLast(first);
                    }
                }
            }
        } catch (InterruptedException e) {
            // thread exit
        }
    });
    karenThread.setDaemon(true);
    karenThread.start();

    final AtomicInteger timeLeft = new AtomicInteger(TURN_TIME_LIMIT);
    final AtomicBoolean timeOut = new AtomicBoolean(false);
    final AtomicBoolean inputActive = new AtomicBoolean(false);

    boolean running = true;
    while (running) {
        // Check if total time limit has been reached
        long elapsed = (System.currentTimeMillis() - gameStartTime) / 1000;
        int remainingGameTime = totalTimeLimitSeconds - (int) elapsed;
        if (remainingGameTime <= 0) {
            System.out.println("\n⏰ Time's up! The game session has ended.");
            running = false;
            break;
        }

        turn++;
        clearConsole();
 

        // Display the smaller ASCII art at the top of the serving interface
        System.out.println("""
           ▓ ▒     █                                              ░░░                                                                  █ ░     █       
        ████░▓█ █▒░█                                           ██▒▒▒▓▓█▓                                                            ████░██ █▒▒█       
        █░  ▒░▒█░ ░██                                          █░     ▓█                                                            ▓░  ▒░░█▒  ██      
  ██████  ██▒███████████░                                      ████ █░▓█       ▓██████                                        ▓█████  ██▒███████████░  
        ████▓███░   ░█░██                                       █  ░  █        ██   ██                                              ██▓█▓███░   ░█░██  
    ██████░█   ████████                                           ▓░▓░         ███████                                          ██████░█   ████████    
  █░▒░  █░████████████░▓██                                     ███  ░███         ▓█                                           █░▒░  █░████████████▒▓██ 
████████▒█  ▓█▓▒░░█▒ ░█▓███                                   █▓█▓▓█▓▓█▓█    █████████████░                                 ████████▓█  ███▒░░▓░ ░█▓███
     ██  █▓██  █░░░█████░                                    █▓▓█▒███▓█▓▓█   █▒▒▒      ░██                                       ██  █▒██  █░░░█████▒  
         █ █▓ ░█░░░█                                         █ █████████▓█   █▒▓██████▒███                                           █ ██ ░█░░░█       
           ░████████                                    ▒█░░               ░            ▒█▒                                             ████████       
                                                         █████████████████████████████████                                                             
                                                           █ ░░░░░░░░░░░░░░░░░░░░░░▓▓▒█                                                                
                                                           ████████████████████████████                                                                
"""); 

// ...then build and print leftLines, orderLines, and the rest of your interface...
        int newOrders = minOrders + random.nextInt(maxOrders - minOrders + 1);
        synchronized (orderQueue) {
            for (int i = 0; i < newOrders; i++) {
                String dish = dishes[random.nextInt(dishes.length)];
                int table = 1 + random.nextInt(10);
                boolean isKaren = (turn % 5 == 0) && i == 0;
                orderQueue.add(new Order(dish, table, isKaren));
            }
            karenActive.set(orderQueue.stream().anyMatch(o -> o.isKarenOrder));
            if (orderQueue.size() >= 10) {
                System.out.println("💥 Too many unserved orders! Game over.");
                running = false;
            }
        }

        if (!running) break;



int min = remainingGameTime / 60;
int sec = remainingGameTime % 60;
String sessionTimeStr = String.format("%d:%02d", min, sec);

List<String> leftLines = new ArrayList<>();
leftLines.add(String.format("⏳ Turn %d | ❤️ Lives: %d | 🏆 Score: %d", turn, lives, score));
leftLines.add(String.format("⏰ Turn Time Left: %d seconds", timeLeft.get()));
leftLines.add(String.format("🕒 Session Time Left: %s", sessionTimeStr));
leftLines.add("");

        leftLines.add(String.format("⏳ Turn %d | ❤️ Lives: %d | 🏆 Score: %d", turn, lives, score));
        leftLines.add(String.format("⏰ Turn Time Left: %d seconds", timeLeft.get()));
        leftLines.add(String.format("🕒 Session Time Left: %s", sessionTimeStr));
        leftLines.add("");
        leftLines.add("Options:");
        leftLines.add("Enter the TABLE NUMBER of the order you want to serve.");
        leftLines.add("Or enter 0 to peek at the next order, -1 to exit.");
        leftLines.add("");

        List<String> orderLines = new ArrayList<>();
        orderLines.add("📋 Current Orders:");
        synchronized (orderQueue) {
            if (orderQueue.isEmpty()) {
                orderLines.add("  (No current orders)");
            } else {
                int count = 0;
                for (Order order : orderQueue) {
                    count++;
                    orderLines.add(String.format("  %d. %s", count, order));
                    if (count >= 7) break;
                }
                if (orderQueue.size() > 7) {
                    orderLines.add("  ...and " + (orderQueue.size() - 7) + " more");
                }
            }
        }

        int maxLines = Math.max(leftLines.size(), orderLines.size());
        for (int i = 0; i < maxLines; i++) {
            String left = i < leftLines.size() ? leftLines.get(i) : "";
            String right = i < orderLines.size() ? orderLines.get(i) : "";
            int leftWidth = CONSOLE_WIDTH - 35;
            String leftPadded = padRight(left, leftWidth);
            String rightPadded = padLeft(right, 35);
            System.out.println(leftPadded + rightPadded);
        }

        timeLeft.set(TURN_TIME_LIMIT);
        timeOut.set(false);
        inputActive.set(true);

        Thread timerThread = new Thread(() -> {
            try {
                while (timeLeft.get() > 0 && inputActive.get()) {
                    Thread.sleep(1000);
                    int t = timeLeft.decrementAndGet();
                    System.out.print("\r⏰ Turn Time Left: " + t + " seconds    ");
                    System.out.flush();
                }
                if (timeLeft.get() <= 0) {
                    timeOut.set(true);
                    inputActive.set(false);
                    System.out.println("\n⏰ Time's up! You ran out of time. Game over.");
                }
            } catch (InterruptedException e) {
                // interrupted
            }
        });
        timerThread.setDaemon(true);
        timerThread.start();

        System.out.print("\nYour choice: ");
        String userInput = scanner.nextLine().trim();

        inputActive.set(false);
        timerThread.interrupt();

        if (timeOut.get()) {
            running = false;
            break;
        }

        int choice;
        try {
            choice = Integer.parseInt(userInput);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Enter a number corresponding to a table or command.");
            pause(scanner);
            continue;
        }

        if (choice == -1) {
            running = false;
        } else if (choice == 0) {
            synchronized (orderQueue) {
                if (!orderQueue.isEmpty()) {
                    System.out.println("🔍 Next order: " + orderQueue.peek());
                } else {
                    System.out.println("📭 No orders to peek.");
                }
            }
        } else if (choice > 0) {
            Order orderToServe = null;
            synchronized (orderQueue) {
                for (Order o : orderQueue) {
                    if (o.tableNumber == choice) {
                        orderToServe = o;
                        break;
                    }
                }
                if (orderToServe != null) {
                    orderQueue.remove(orderToServe);
                    int earned = orderToServe.isKarenOrder ? 30 : 10;
                    score += earned;
                    System.out.println("✅ Served: " + orderToServe + " (+" + earned + " pts)");
                    karenActive.set(orderQueue.stream().anyMatch(o -> o.isKarenOrder));
                } else {
                    System.out.println("❌ No order found for Table " + choice + ". Try again.");
                    pause(scanner);
                    continue;
                }
            }
        } else {
            System.out.println("❌ Invalid choice. Try again.");
            pause(scanner);
            continue;
        }

        if (running && lives == 0) {
            System.out.println("💔 You ran out of lives. Game over.");
            running = false;
        }

        if (running) {
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }

    karenThread.interrupt();

    System.out.println("\n👋 Thanks for playing, " + (playerName.isEmpty() ? "player" : playerName) + "! Final Score: " + score);
    saveHighScore(playerName, score);
    displayHighScores();

    while (true) {
        System.out.println("\nWhat do you want to do next?");
        System.out.println("1. Restart");
        System.out.println("2. Change Difficulty");
        System.out.println("3. View Highscores");
        System.out.println("4. Return to Menu");
        System.out.println("5. Exit Game");
        System.out.print("Enter your choice: ");
        String input = scanner.nextLine().trim();
        switch (input) {
            case "1":
                return 1;
            case "2":
                return 2;
            case "3":
                displayHighScores();
                pause(scanner);
                break;
            case "4":
                return 3; // Return to menu
            case "5":
                return 0;
            default:
                System.out.println("❌ Invalid input. Please enter 1, 2, 3, 4, or 5.");
        }
    }
}
    static String padRight(String text, int length) {
        if (text.length() >= length) return text.substring(0, length);
        return String.format("%-" + length + "s", text);
    }

    static String padLeft(String text, int length) {
        if (text.length() >= length) return text.substring(0, length);
        return String.format("%" + length + "s", text);
    }

    static void showInstructions(Scanner scanner) {
        clearConsole();
        System.out.println("📖 Instructions:");
        System.out.println("-----------------");
        System.out.println("In this game, customers place orders at different tables.");
        System.out.println("Your task is to serve the orders before they pile up.");
        System.out.println("Each turn, new orders arrive. You serve orders by entering the table number.");
        System.out.println("Special KAREN orders earn you extra points. Don't let too many orders accumulate!");
        System.out.println("Karen orders rotate periodically, making them trickier to serve.");
        System.out.println("You have 3 lives; losing all lives ends the game.");
        System.out.println("You have " + TURN_TIME_LIMIT + " seconds per turn to enter your choice.");
        System.out.println("\nGood luck and have fun!");
        System.out.println("\nPress Enter to return to the main menu...");
        scanner.nextLine();
    }

    static void clearConsole() {
        try {
            final String os = System.getProperty("os.name");
            if (os.contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++)
                System.out.println();
        }
    }

    static void pause(Scanner scanner) {
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    static void saveHighScore(String name, int score) {
        if (name == null || name.isEmpty()) name = "Player";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE, true))) {
            writer.write(name + ":" + score);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("⚠️ Failed to save high score.");
        }
    }

    static void displayHighScores() {
        System.out.println("\n🏅 HIGH SCORES:");
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(HIGH_SCORE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null)
                lines.add(line);
        } catch (IOException e) {
            System.out.println("⚠️ No high scores found.");
            return;
        }
        lines.sort((a, b) -> {
            int scoreA = Integer.parseInt(a.split(":")[1]);
            int scoreB = Integer.parseInt(b.split(":")[1]);
            return Integer.compare(scoreB, scoreA);
        });
        for (int i = 0; i < Math.min(5, lines.size()); i++) {
            String[] parts = lines.get(i).split(":");
            System.out.println((i + 1) + ". " + parts[0] + " - " + parts[1] + " pts");
        }
    }
}