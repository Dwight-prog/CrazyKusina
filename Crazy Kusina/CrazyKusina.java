import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class CrazyKusina {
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
    int totalTimeLimitSeconds = 150; // Default: 2:30 for Easy
    switch (difficulty) {
        case 2:
            minOrders = 1;
            maxOrders = 2;
            totalTimeLimitSeconds = 210; // 3:30 for Medium
            break;
        case 3:
            minOrders = 2;
            maxOrders = 3;
            totalTimeLimitSeconds = 270; // 4:30 for Hard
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

         System.out.println("""
           █ █     █                                             ▒▓ ▓                                                                  █ ▓     █       
        ████ ▓█ █▒▒█                                           ██▒▒▒▓▓█▓                                                            ████ ▓█ █▒▒█       
        █   ▒▒▒█░ ▒██                                          █      ▓█                                                            ▓░  ▓░▒█▒ ░██      
  ▒█████  ██▓███████▓▓██░                                      █▓▓▓ █░▒█       ▒█████▓                                        ▒█████░ ██▓████████▓██░  
      ░ ████████░   ░█ ██                                       █  ░  █        ██   ██                                            ░░████████░   ░█ ██  
    ██████▓█   ████████                                          ░▓░▓▒         ███████                                          ██████▓█   ████████    
  █░▒░ ░█▒████████████▒▓██                                     ▓██  ▒███         ██                                           █▒▒░ ░█▓████████████▒▓██ 
████████▒█  ▓██▒ ▒█▒ ░█▓███                                   ███████████    █████████████░                                 ████████▓█  ███▓░▒█▒ ░█▓███
     ██  █▓██  █ ░ ███▓█░                                    ████▓█████▓██   █▒▒▒░     ▒██                                       ██  █▒██  █ ░ ███▓█▒  
         █ █▓ ░█ ░ █                                         █ █████████▓█   █▒███▓▓█▓▒███                                           █ ██ ░█ ░ █       
            ████████                                    ░█░░               ░            ▓█▒                                             ████████       
                                                         █████████████████████████████████                                                             
                                                           █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒██▓█                                                                
                                                           ████████████████████████████                                                                
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
             █████████████████       █████████████████▓                                              █████████████████▓    █████████████████░          
             █               █       █               █▓                    ░██                       █               ▒▓    █               █           
             █               █       █               █▓            ▓███▓█████████████▓░              █               ▒▓    █               █░          
             █               █       █               █▒           ██████████▓██████▓████             █               ▒▓    █               █░          
             █               █       █               █▒             ███▓▓▓▓▓▓▓▓▓▓█████               █               ▒▓    █               █░          
             █               █       █               █▒              █▓▓▓▓▓▓█▓▓▓▓▓▓██                █               ▒▓    █               █░          
             █               █       █               █▓              ██▓▓▓▓▓▓▓▓▓▓▓▓█▒                █               ▒▓    █               █░          
             █               █       █               ▓▒              █▓▓▓▓▓████▓▓▓▓██                █               ▒▒    █               █           
             █▒▒▒▒▒▒▒▒▒▒▒▒▒▒░█       ██░▒▒▒▒▒▒▒▒▒▒▒▒░█░           █████████▓▓▓▓██▓▓▓███              ██░▒▒▒▒▒▒▒▒▒▒▒▒░█▒    █░▒▒▒▒▒▒▒▒▒▒▒▒▒ █           
                                                                  ████████▓▓▓▓▓▓███████▒                                                               
                                                                         ███▓▓███                                                                      
   ███████████████▓      ███████████████░       ███████████████▒           ████            ████████████████      ███████████████▒      ███████████████ 
  █               ▒█    █               █      █               █                          █                █    █               █▓    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █      1        ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █                █    █               █      █               █                          █                █    █               █▒    █               █
  █████████████████     █████████████████      █████████████████                          ░████████████████▓    ▓████████████████     ████████████████▓
                                                                                                                                                       
""");    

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

                    // Show ASCII art if table number is 1
                    if (orderToServe.tableNumber == 1) {
                        System.out.println("""
                           █ █     █                                             ▒▓ ▓                                                                  █ ▓     █       
                        ████ ▓█ █▒▒█                                           ██▒▒▒▓▓█▓                                                            ████ ▓█ █▒▒█       
                        █   ▒▒▒█░ ▒██                                          █      ▓█                                                            ▓░  ▓░▒█▒ ░██      
              ▒█████  ██▓███████▓▓██░                                      █▓▓▓ █░▒█       ▒█████▓                                        ▒█████░ ██▓████████▓██░  
          ░ ████████░   ░█ ██                                       █  ░  █        ██   ██                                            ░░████████░   ░█ ██  
        ██████▓█   ████████                                          ░▓░▓▒         ███████                                          ██████▓█   ████████    
      █░▒░ ░█▒████████████▒▓██                                     ▓██  ▒███         ██                                           █▒▒░ ░█▓████████████▒▓██ 
    ████████▒█  ▓██▒ ▒█▒ ░█▓███                                   ███████████    █████████████░                                 ████████▓█  ███▓░▒█▒ ░█▓███
         ██  █▓██  █ ░ ███▓█░                                    ████▓█████▓██   █▒▒▒░     ▒██                                       ██  █▒██  █ ░ ███▓█▒  
             █ █▓ ░█ ░ █                                         █ █████████▓█   █▒███▓▓█▓▒███                                           █ ██ ░█ ░ █       
                ████████                                    ░█░░               ░            ▓█▒                                             ████████       
                                                 █████████████████████████████████                                                             
                                                   █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒██▓█                                                                
                                                   ████████████████████████████                                                                
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
             █████████████████       █████████████████▓                                              █████████████████▓    █████████████████░          
             █               █       █               █▓                    ░██                       █               ▒▓    █               █           
             █               █       █               █▓            ▓███▓█████████████▓░              █               ▒▓    █               █░          
             █               █       █               █▒           ██████████▓██████▓████             █               ▒▓    █               █░          
             █               █       █               █▒             ███▓▓▓▓▓▓▓▓▓▓█████               █               ▒▓    █               █░          
             █               █       █               █▒              █▓▓▓▓▓▓█▓▓▓▓▓▓██                █               ▒▓    █               █░          
             █               █       █               █▓              ██▓▓▓▓▓▓▓▓▓▓▓▓█▒                █               ▒▓    █               █░          
             █               █       █               ▓▒              █▓▓▓▓▓████▓▓▓▓██                █               ▒▒    █               █           
             █▒▒▒▒▒▒▒▒▒▒▒▒▒▒░█       ██░▒▒▒▒▒▒▒▒▒▒▒▒░█░           █████████▓▓▓▓██▓▓▓███              ██░▒▒▒▒▒▒▒▒▒▒▒▒░█▒    █░▒▒▒▒▒▒▒▒▒▒▒▒▒ █           
                                                                  ████████▓▓▓▓▓▓███████▒                                                               
                                                                         ███▓▓███                                                                      
   ███████████████▓      ███████████████░       ███████████████▒           ████            ████████████████      ███████████████▒      ███████████████ 
  █               ▒█    █               █      █               █                          █                █    █               █▓    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █                █    █               █      █               █                          █                █    █               █▒    █               █
  █████████████████     █████████████████      █████████████████                          ░████████████████▓    ▓████████████████     ████████████████▓
                                                                                                                                                       
""");    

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

                    // Show ASCII art if table number is 1
                    if (orderToServe.tableNumber == 1) {
                        System.out.println("""
                           █ █     █                                             ▒▓ ▓                                                                  █ ▓     █       
                        ████ ▓█ █▒▒█                                           ██▒▒▒▓▓█▓                                                            ████ ▓█ █▒▒█       
                        █   ▒▒▒█░ ▒██                                          █      ▓█                                                            ▓░  ▓░▒█▒ ░██      
              ▒█████  ██▓███████▓▓██░                                      █▓▓▓ █░▒█       ▒█████▓                                        ▒█████░ ██▓████████▓██░  
          ░ ████████░   ░█ ██                                       █  ░  █        ██   ██                                            ░░████████░   ░█ ██  
        ██████▓█   ████████                                          ░▓░▓▒         ███████                                          ██████▓█   ████████    
      █░▒░ ░█▒████████████▒▓██                                     ▓██  ▒███         ██                                           █▒▒░ ░█▓████████████▒▓██ 
    ████████▒█  ▓██▒ ▒█▒ ░█▓███                                   ███████████    █████████████░                                 ████████▓█  ███▓░▒█▒ ░█▓███
         ██  █▓██  █ ░ ███▓█░                                    ████▓█████▓██   █▒▒▒░     ▒██                                       ██  █▒██  █ ░ ███▓█▒  
             █ █▓ ░█ ░ █                                         █ █████████▓█   █▒███▓▓█▓▒███                                           █ ██ ░█ ░ █       
                ████████                                    ░█░░               ░            ▓█▒                                             ████████       
                                                 █████████████████████████████████                                                             
                                                   █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒██▓█                                                                
                                                   ████████████████████████████                                                                
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
             █████████████████       █████████████████▓                                              █████████████████▓    █████████████████░          
             █               █       █               █▓                    ░██                       █               ▒▓    █               █           
             █               █       █               █▓            ▓███▓█████████████▓░              █               ▒▓    █               █░          
             █               █       █               █▒           ██████████▓██████▓████             █               ▒▓    █               █░          
             █               █       █               █▒             ███▓▓▓▓▓▓▓▓▓▓█████               █               ▒▓    █               █░          
             █               █       █               █▒              █▓▓▓▓▓▓█▓▓▓▓▓▓██                █               ▒▓    █               █░          
             █               █       █               █▓              ██▓▓▓▓▓▓▓▓▓▓▓▓█▒                █               ▒▓    █               █░          
             █               █       █               ▓▒              █▓▓▓▓▓████▓▓▓▓██                █               ▒▒    █               █           
             █▒▒▒▒▒▒▒▒▒▒▒▒▒▒░█       ██░▒▒▒▒▒▒▒▒▒▒▒▒░█░           █████████▓▓▓▓██▓▓▓███              ██░▒▒▒▒▒▒▒▒▒▒▒▒░█▒    █░▒▒▒▒▒▒▒▒▒▒▒▒▒ █           
                                                                  ████████▓▓▓▓▓▓███████▒                                                               
                                                                         ███▓▓███                                                                      
   ███████████████▓      ███████████████░       ███████████████▒           ████            ████████████████      ███████████████▒      ███████████████ 
  █               ▒█    █               █      █               █                          █                █    █               █▓    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █               ▒█    █               █      █               █                          █                █    █               █▒    █               █
  █                █    █               █      █               █                          █                █    █               █▒    █               █
  █████████████████     █████████████████      █████████████████                          ░████████████████▓    ▓████████████████     ████████████████▓
                                                                                                                                                       
""");    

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

                    // Show ASCII art if table number is 1
                    if (orderToServe.tableNumber == 1) {
                        System.out.println("""
                 █ █     █                                             ▒▓ ▓                                                                  █ ▓     █       
            ████ ▓█ █▒▒█                                           ██▒▒▒▓▓█▓                                                            ████ ▓█ █▒▒█       
            █   ▒▒▒█░ ▒██                                          █      ▓█                                                            ▓░  ▓░▒█▒ ░██      
      ▒█████  ██▓███████▓▓██░                                      █▓▓▓ █░▒█       ▒█████▓                                        ▒█████░ ██▓████████▓██░  
          ░ ████████░   ░█ ██                                       █  ░  █        ██   ██                                            ░░████████░   ░█ ██  
        ██████▓█   ████████                                          ░▓░▓▒         ███████                                          ██████▓█   ████████    
      █░▒░ ░█▒████████████▒▓██                                     ▓██  ▒███         ██                                           █▒▒░ ░█▓████████████▒▓██ 
    ████████▒█  ▓██▒ ▒█▒ ░█▓███                                   ███████████    █████████████░                                 ████████▓█  ███▓░▒█▒ ░█▓███
         ██  █▓██  █ ░ ███▓█░                                    ████▓█████▓██   █▒▒▒░     ▒██                                       ██  █▒██  █ ░ ███▓█▒  
             █ █▓ ░█ ░ █                                         █ █████████▓█   █▒███▓▓█▓▒███                                           █ ██ ░█ ░ █       
                ████████                                    ░█░░               ░            ▓█▒                                             ████████       
                                                 █████████████████████████████████                                                             
                                                   █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒██▓█                                                                
                                                   ████████████████████████████                                                                
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
                                                                                                                                                       
             █████████████████       █████████████████▓                                              █████████████████▓    █████████████████░          
             █               █       █               █▓                    ░██                       █               ▒▓    █               █           
             █               █       █               █▓            ▓███▓█████████████▓░              █               ▒▓    █               █░          
             █               █       █               █▒           ██████████▓██████▓████             █               ▒▓    █               █░          
             █               █       █               █▒             ███▓▓▓▓▓▓▓▓▓▓█████               █               ▒▓    █               █░          