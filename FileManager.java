import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class FileManager {
    private static final String USERS_FILE = "users.txt";
    private static final String SCORES_FILE = "scores.txt";

    
    public static boolean usernameExists(String username) {
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[0].equals(username)) {
                    return true;
                }
            }
        } catch (IOException e) {
            
        }
        return false;
    }

    public static boolean registerUser(String username, String password) {
        if (usernameExists(username)) {
            return false;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            bw.write(username + "," + password);
            bw.newLine();
            return true;
        } catch (IOException e) {
            System.out.println("Error saving user: " + e.getMessage());
            return false;
        }
    }


    public static Player loginUser(String username, String password) {
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[0].equals(username) && parts[1].equals(password)) {
                    return new Player(username, password, getBestScore(username));
                }
            }
        } catch (IOException e) {
        
        }
        return null;
    }

    
    public static void saveScore(String username, String level, int score) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SCORES_FILE, true))) {
            bw.write(username + "," + level + "," + score);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving score: " + e.getMessage());
        }
    }


    public static int getBestScore(String username) {
        int best = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(SCORES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && parts[0].equals(username)) {
                    try {
                        int score = Integer.parseInt(parts[2]);
                        if (score > best) {
                            best = score;
                        }
                    } catch (NumberFormatException e) {
                        
                    }
                }
            }
        } catch (IOException e) {
            
        }
        return best;
    }


    public static String getLeaderboardText() {
        ArrayList<String[]> all = new ArrayList<String[]>();
        try (BufferedReader br = new BufferedReader(new FileReader(SCORES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    all.add(parts);
                }
            }
        } catch (IOException e) {
            return "No scores yet. Be the first to play!";
        }

        if (all.isEmpty()) {
            return "No scores yet. Be the first to play!";
        }

    
        for (int i = 0; i < all.size() - 1; i++) {
            for (int j = 0; j < all.size() - 1 - i; j++) {
                int a = Integer.parseInt(all.get(j)[2]);
                int b = Integer.parseInt(all.get(j + 1)[2]);
                if (a < b) {
                    String[] temp = all.get(j);
                    all.set(j, all.get(j + 1));
                    all.set(j + 1, temp);
                }
            }
        }

        String text = "";
        int count = Math.min(10, all.size());
        for (int i = 0; i < count; i++) {
            String[] p = all.get(i);
            text += (i + 1) + ". " + p[0] + "  (" + p[1] + ")  -  " + p[2] + "\n";
        }
        return text;
    }
}

