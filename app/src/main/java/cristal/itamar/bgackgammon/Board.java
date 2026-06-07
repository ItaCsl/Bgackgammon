package cristal.itamar.bgackgammon;

import androidx.activity.OnBackPressedDispatcherKt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Board {
    public static int BLACK = 0;
    public static int WHITE = 1;
    private final int[][] content;
    private final List<Integer> history;
    public Board(){
        this.content = new int[25][2];
        this.history = new ArrayList<>();

        content[1][BLACK] = 2;
        content[12][BLACK] = 5;
        content[17][BLACK] = 3;
        content[19][BLACK] = 5;

        content[24][WHITE] = 2;
        content[13][WHITE] = 5;
        content[8][WHITE] = 3;
        content[6][WHITE] = 5;
    }

    public Board(Board b){
        this.content = new int[25][2];
        for (int i =0; i<25; i++){
            this.content[i] = b.content[i].clone();
        }
        this.history = new ArrayList<>(b.history);
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Board board = (Board) o;
        return Arrays.deepEquals(content, board.content) && Objects.equals(history, board.history);
    }

    @Override
    public int hashCode(){
        int result = Arrays.deepHashCode(content);
        result = 31*result + Objects.hashCode(history);
        return result;
    }

    public int getContentHash(){
        return Arrays.deepHashCode(content);
    }

    public List<Integer> getHistory(){
        return this.history;
    }

    public void addToHistory(int i){
        history.add(i);
    }


    public int getPoint(int point, int player){
        return content[point][player];
    }

    public int getScored(int player){
        int scored = 0;
        for (int[] point : content){
            scored += point[player];
        }

        return 15 - scored;
    }

    public int getCaptured(int player){
        return content[0][player];
    }

    public boolean canScore(int player){
        if (getCaptured(player) > 0){return false;}
        if (player == BLACK){
            for (int i = 0; i < 19; i++){
                if (content[i][player] > 0){return false;}
            }
        } else {
            for (int i = 24; i >= 7; i--){
                if (content[i][player] > 0){return false;}
            }
        }
        return true;
    }

    public boolean isLegal(int player, int loc, int prog){
        if (player == BLACK){
            if (getCaptured(BLACK) > 0){return content[prog][WHITE] < 2;}
            if (content[loc][BLACK] < 1) {return false;}
            if (loc+prog > 24){return canScore(player);}
            return content[loc+prog][WHITE] < 2;
        } else {
            if (getCaptured(WHITE) > 0){return content[25-prog][BLACK] < 2;}
            if (content[loc][WHITE] < 1) {return false;}
            if (loc-prog < 1){return canScore(player);}
            return content[loc-prog][BLACK] < 2;
        }
    }

    public boolean move(int player, int loc, int prog){
        if(!isLegal(player, loc, prog)){return false;}
        if (player == BLACK){
            if (getCaptured(BLACK)>0) {
                content[0][BLACK] -= 1;
                content[prog][BLACK] += 1;
                if (content[prog][WHITE] == 1) {
                    content[prog][WHITE] = 0;
                    content[0][WHITE] += 1;
                }
                return true;
            }
            content[loc][BLACK] -= 1;
            if (loc+prog < 25){
                content[loc+prog][BLACK] += 1;
                if (content[loc + prog][WHITE] == 1) {
                    content[loc + prog][WHITE] = 0;
                    content[0][WHITE] += 1;
                }
                return true;
            }
        } else {
            if (getCaptured(WHITE)>0) {
                content[0][WHITE] -= 1;
                content[25-prog][WHITE] += 1;
                if (content[25-prog][BLACK] == 1) {
                    content[25-prog][BLACK] = 0;
                    content[0][BLACK] += 1;
                }
                return true;
            }
            content[loc][WHITE] -= 1;
            if (loc-prog > 0){
                content[loc-prog][WHITE] += 1;
                if (content[loc - prog][BLACK] == 1) {
                    content[loc - prog][BLACK] = 0;
                    content[0][BLACK] += 1;
                }
                return true;
            }
        }
        return true;
    }

    public boolean hasLegalMoves(int player, int[] moves){
        for (int move : moves) {
            if (move != 0){
                for (int i = 1; i < 25; i++) {
                    if (isLegal(player, i, move)) return true;
                }
            }
        }
        return false;
    }

    public int getGammonBonus(int player){
        if (player == BLACK){
            if(getScored(WHITE) == 0){
                if (getCaptured(WHITE) > 0) return 2;
                for (int i = 24; i > 18; i--){
                    if (content[i][WHITE] > 0) return 2;
                }
                return 1;
            } else {
                return 0;
            }
        } else {
            if(getScored(BLACK) == 0){
                if (getCaptured(BLACK) > 0) return 2;
                for (int i = 1; i < 7; i++){
                    if (content[i][BLACK] > 0) return 2;
                }
                return 1;
            } else {
                return 0;
            }
        }
    }


    public int isGameOver(){
        if (getScored(BLACK) == 15) return BLACK + 2*getGammonBonus(BLACK);
        if (getScored(WHITE) == 15) return WHITE + 2*getGammonBonus(WHITE);
        return -1;
    }


    private double getPip(int player){
        double sum = 0;
        if (player == BLACK){
            for (int i = 1; i < 7; i++){
                sum += (36 - Math.pow(7-i,4)/36.0)*content[i][BLACK];
            }
            for (int i = 7; i < 25; i++){
                sum += (36 + 0.025*(i-7))*content[i][BLACK];
            }
        } else {
            for (int i = 1; i < 19; i++){
                sum += (36 + 0.025*(18-i))*content[i][WHITE];
            }
            for (int i = 19; i < 25; i++){
                sum += (36 - Math.pow(i-18,4)/36.0)*content[i][WHITE];
            }

        }
        return sum;
    }


    private int getPrime(int player, int i){
        int size = 0;
        if (player == BLACK){
            while (i < 25){
                if (content[i][player] > 1) {
                    size++;
                    i++;
                } else {
                    i = 25;
                }
            }
        } else {
            while (i > 0){
                if (content[i][player] > 1){
                    size++;
                    i--;
                } else {
                    i = 0;
                }
            }
        }

        return size;
    }

    private int getLargestPrime(int player){
        int maxPrime = 0;
        int maxIndex = player == BLACK ? 24 : 1;
        if (player == BLACK){
            for (int i = 1; i < 25; i++){
                int prime = getPrime(player, i);
                if (maxPrime > prime){
                    maxPrime = prime;
                    maxIndex = i;
                }
            }
        } else {
            for (int i = 24; i > 0; i--){
                int prime = getPrime(player, i);
                if (maxPrime >= prime){
                    maxPrime = prime;
                    maxIndex = i;
                }
            }
        }
        return maxIndex;
    }

    private int getHomePrimes(int player){
        int primes = 0;
        if (player == BLACK){
            for (int i = 1; i < 7; i++){
                if (content[i][player] > 1) primes++;
            }
        } else {
            for (int i = 24; i > 18; i--){
                if (content[i][player] > 1) primes++;
            }
        }
        return primes;
    }
    private int getBlots(int player){
        int blots = 0;
        for (int i = 1; i < 25; i++){
            if (content[i][player] == 1) blots++;
        }
        return blots;
    }

    private int getFurthestPiece(int player){
        if (player == BLACK){
            for (int i = 1; i < 25; i++){
                if (content[i][BLACK] > 0) return i;
            }
        } else {
            for (int i = 24; i > 0; i--){
                if (content[i][WHITE] > 0) return i;
            }
        }
        return 0;
    }

    private boolean canPlayersInteract(){
        return (getCaptured(BLACK) == 0 && getCaptured(WHITE) == 0 && getFurthestPiece(WHITE) < getFurthestPiece(BLACK));
    }

    private float calculateBoardScore(int player){

        float pipScore = (float) getPip(player)/(36.425f*15f);
        float primeScore = (float) ((1f/259f)*Math.pow(getPrime(player, getLargestPrime(player)),4) + 258f/259f)/7f;
        float homeScore = getHomePrimes(player)/6f;
        float barScore = getCaptured(1-player)/15f;
        float blotPenalty = getBlots(player)/15f;

        float pipWeight = 0.35f;
        float primeWeight = 0.15f;
        float homeWeight = 0.25f;
        float barWeight = 0.25f;
        float blotWeight = 0.6f;

        if (!canPlayersInteract()){
            pipWeight = 1f;
            primeWeight = 0;
            homeWeight = 0;
            barWeight = 0;
            blotWeight = 0;

            pipScore = pipScore + getScored(player)/15f ;
        }

        return (
                pipWeight*pipScore
                + primeWeight*primeScore
                + homeWeight*homeScore
                + barWeight*barScore
                - blotWeight*blotPenalty
                );
    }

    public float calculateEquity(int player){
        float playerScore = calculateBoardScore(player);
        float opponentScore = calculateBoardScore(1-player);
        if (isGameOver() != -1){
            playerScore += getGammonBonus(player);
            opponentScore += getGammonBonus(1-player);
        }
        return playerScore-opponentScore;
    }
}
