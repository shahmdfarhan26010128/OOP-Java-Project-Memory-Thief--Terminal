import java.util.ArrayList;
import java.util.Collections;

public class MemoryGame implements Playable {
    private String[] cards;      
    private boolean[] matched;   
    private int size;            
    private int moves;
    private int pairsFound;
    private int timeLimit;      

    
    public void startGame() {
        startGame(4);         
    }

    @Override
    public void startGame(int gridSize) {
        size = gridSize;
        int total = size * size;
        cards = new String[total];
        matched = new boolean[total];
        moves = 0;
        pairsFound = 0;

        if (size == 4) {
            timeLimit = 120;     
        } else {
            timeLimit = 300;     
        }

    
        String letters = "ABCDEFGHIJKLMNOPQR";
        ArrayList<String> list = new ArrayList<String>();
        for (int i = 0; i < total / 2; i++) {
            list.add("" + letters.charAt(i));
            list.add("" + letters.charAt(i));
        }
        Collections.shuffle(list);   

        for (int i = 0; i < total; i++) {
            cards[i] = list.get(i);
        }
    }

    
    @Override
    public boolean checkMatch(int first, int second) {
        moves++;
        if (cards[first].equals(cards[second])) {
            matched[first] = true;
            matched[second] = true;
            pairsFound++;
            return true;
        }
        return false;
    }

    @Override
    public boolean isGameOver() {
        return pairsFound == (size * size) / 2;
    }
    public int calculateScore(int secondsUsed) {
        int score = 1000 - (moves * 10) - (secondsUsed * 2);
        if (score < 0) {
            score = 0;
        }
        return score;
    }

    public String getCard(int index)     { return cards[index]; }
    public boolean isMatched(int index)  { return matched[index]; }
    public int getMoves()                { return moves; }
    public int getSize()                 { return size; }
    public int getTotalCards()           { return size * size; }
    public int getTimeLimit()            { return timeLimit; }
    public int getPairsFound()           { return pairsFound; }
}
