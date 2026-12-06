public class Player extends User {
    private int bestScore;

    public Player(String username, String password, int bestScore) {
        super(username, password); 
        this.bestScore = bestScore;
    }

    public int getBestScore() {
        return bestScore;
    }

    public void setBestScore(int bestScore) {
        this.bestScore = bestScore;
    }
}
