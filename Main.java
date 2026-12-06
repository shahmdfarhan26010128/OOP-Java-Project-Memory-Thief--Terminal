import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    static final int INVALID = -1;  
    static final int BACK = -2;      

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("      MEMORY THIEF (Terminal)    ");
        System.out.println("=================================");

        boolean running = true;
        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                register();
            } else if (choice.equals("2")) {
                Player player = login();
                if (player != null) {
                    gameMenu(player);
                }
            } else if (choice.equals("0")) {
                System.out.println("Goodbye!");
                running = false;
            } else {
                System.out.println("Wrong choice, try again.");
            }
        }
    }

    static void register() {
        System.out.println("\n--- Register (type 0 to go back) ---");
        System.out.print("New username: ");
        String username = sc.nextLine().trim();
        if (username.equals("0")) {
            return;                       
        }
        System.out.print("New password: ");
        String password = sc.nextLine().trim();
        if (password.equals("0")) {
            return;                       
        }

        if (username.isEmpty() || password.isEmpty() || username.contains(",") || password.contains(",")) {
            System.out.println("Username and password cannot be empty or contain a comma.");
            return;
        }
        if (FileManager.registerUser(username, password)) {
            System.out.println("Registration successful! Now login.");
        } else {
            System.out.println("This username is already taken.");
        }
    }

    static Player login() {
        System.out.println("\n--- Login (type 0 to go back) ---");
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        if (username.equals("0")) {
            return null;                  
        }
        System.out.print("Password: ");
        String password = sc.nextLine().trim();
        if (password.equals("0")) {
            return null;                  
        }

        Player player = FileManager.loginUser(username, password);
        if (player == null) {
            System.out.println("Wrong username or password.");
        } else {
            System.out.println("Welcome, " + player.getUsername() + "!");
        }
        return player;
    }

    static void gameMenu(Player player) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Menu (" + player.getUsername() + ") ---");
            System.out.println("1. Play Easy (4x4, 2 minutes)");
            System.out.println("2. Play Hard (6x6, 5 minutes)");
            System.out.println("3. Leaderboard");
            System.out.println("4. My best score");
            System.out.println("0. Back (Logout)");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                playGame(player, 4);
            } else if (choice.equals("2")) {
                playGame(player, 6);
            } else if (choice.equals("3")) {
                System.out.println("\n===== TOP 10 =====");
                System.out.println(FileManager.getLeaderboardText());
                waitForBack();
            } else if (choice.equals("4")) {
                System.out.println("Your best score: " + player.getBestScore());
                waitForBack();
            } else if (choice.equals("0")) {
                loggedIn = false;         
            } else {
                System.out.println("Wrong choice, try again.");
            }
        }
    }

    static void waitForBack() {
        System.out.print("Press Enter to go back...");
        sc.nextLine();
    }

    
    static void printBoard(MemoryGame game, int show1, int show2) {
        int size = game.getSize();
        System.out.println();
        for (int i = 0; i < game.getTotalCards(); i++) {
            String text;
            if (game.isMatched(i) || i == show1 || i == show2) {
                text = game.getCard(i);
            } else {
                text = "" + (i + 1);
            }
            System.out.printf("%4s", text);
            if ((i + 1) % size == 0) {
                System.out.println();
            }
        }
        System.out.println();
    }

    
    static int askCard(MemoryGame game, String message, int alreadyChosen) {
        System.out.print(message);
        String text = sc.nextLine().trim();
        if (text.equals("0")) {
            return BACK;
        }
        try {
            int number = Integer.parseInt(text);
            int index = number - 1;
            if (index < 0 || index >= game.getTotalCards()) {
                System.out.println("Number must be between 1 and " + game.getTotalCards());
                return INVALID;
            }
            if (game.isMatched(index)) {
                System.out.println("That card is already matched.");
                return INVALID;
            }
            if (index == alreadyChosen) {
                System.out.println("Choose a different card.");
                return INVALID;
            }
            return index;
        } catch (NumberFormatException e) {
            System.out.println("Please type a number.");
            return INVALID;
        }
    }

    static void playGame(Player player, int size) {
        MemoryGame game = new MemoryGame();
        game.startGame(size);
        long startTime = System.currentTimeMillis();
        boolean timeUp = false;

        System.out.println("\nFind all the pairs! Time limit: " + game.getTimeLimit() + " seconds.");

        while (!game.isGameOver() && !timeUp) {
            printBoard(game, -1, -1);
            int seconds = (int) ((System.currentTimeMillis() - startTime) / 1000);
            System.out.println("Moves: " + game.getMoves() + "   Time left: " + (game.getTimeLimit() - seconds) + "s");

            int first = askCard(game, "First card (0 = back to menu): ", -1);
            if (first == INVALID) {
                continue;
            }
            if (first == BACK) {
                System.out.println("Game stopped. Going back to the menu.");
                return;                  
            }

            int second = askCard(game, "Second card (0 = choose first card again): ", first);
            if (second == INVALID || second == BACK) {
                continue;                 
            }

            boolean isMatch = game.checkMatch(first, second);
            printBoard(game, first, second);

            if (isMatch) {
                System.out.println("It's a match!");
            } else {
                System.out.println("No match. Remember them! Press Enter to continue...");
                sc.nextLine();
                
                for (int i = 0; i < 30; i++) {
                    System.out.println();
                }
            }

            seconds = (int) ((System.currentTimeMillis() - startTime) / 1000);
            if (seconds >= game.getTimeLimit()) {
                timeUp = true;
            }
        }

        int secondsUsed = (int) ((System.currentTimeMillis() - startTime) / 1000);
        if (game.isGameOver() && secondsUsed <= game.getTimeLimit()) {
            int score = game.calculateScore(secondsUsed);
            System.out.println("\n*** YOU WIN! ***");
            System.out.println("Moves: " + game.getMoves() + ", Time: " + secondsUsed + "s");
            System.out.println("Your score: " + score);

            FileManager.saveScore(player.getUsername(), size + "x" + size, score);
            if (score > player.getBestScore()) {
                player.setBestScore(score);
                System.out.println("New personal best!");
            }
        } else {
            System.out.println("\nTime is up! You lose. Try again.");
        }
    }
}
    

