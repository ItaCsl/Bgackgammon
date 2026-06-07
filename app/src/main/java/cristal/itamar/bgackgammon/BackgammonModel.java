package cristal.itamar.bgackgammon;

import static cristal.itamar.bgackgammon.Board.BLACK;
import static cristal.itamar.bgackgammon.Board.WHITE;

import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

public class BackgammonModel {

    private static final Random rng = new Random();
    private Board board;
    private final int[] rolls;
    private int currentPlayer;
    private final int[] sessionScores;

    public BackgammonModel(){
        this.board = new Board();
        this.rolls = new int[4];
        this.currentPlayer = BLACK;
        this.sessionScores = new int[2];
    }

    public Board getBoard(){
        return board;
    }

    public int getCurrentPlayer(){
        return currentPlayer;
    }

    public int[] getRolls(){
        return rolls;
    }

    public void clearRolls(){
        for(int i = 0; i < 4; i++){
            rolls[i] = 0;
        }
    }

    public int getSessionScore(int player){
        return sessionScores[player];
    }

    public void setSessionScore(int player, int amount){
        sessionScores[player] = amount;
    }

    public boolean move(int player, int loc, int dice){
        int roll = rolls[dice];
        if (roll == 0) return false;

        if (board.move(player, loc, roll)){
            rolls[dice] = 0;
            return true;
        } else {
            return false;
        }
    }

    public void advancePlayer(){
        currentPlayer = 1 - currentPlayer;
    }

    public void roll(){
        int d1 = rng.nextInt(6)+1;
        int d2 = rng.nextInt(6)+1;

        if (d1==d2){
            for (int i =0; i<4; i++){
                rolls[i] = d1;
            }
        } else {
            rolls[0] = d1;
            rolls[1] = d2;
        }
    }

    public void startGame(){
        this.board = new Board();
        clearRolls();
        this.currentPlayer = BLACK;
    }

    public void startNewSession(){
        sessionScores[0] = 0; sessionScores[1] = 0;
        startGame();
    }

    public Board determineBestBoard(int player){
        float bestEquity = -3;
        Board bestBoard = board;
        LinkedHashSet<Board> legalStates = new LinkedHashSet<>();
        HashSet<Integer> visitedHashes = new HashSet<>();
        generateAllLegalStates(board, player, rolls, legalStates, visitedHashes);
        for (Board state : legalStates){
            float equity = state.calculateEquity(player);
            if (equity > bestEquity){
                bestEquity = equity;
                bestBoard = state;
            }
        }
        return bestBoard;
    }

    public void generateAllLegalStates(Board board, int player, int[] moves, LinkedHashSet<Board> outputs, HashSet<Integer> visitedHashes){
        int hash = board.getContentHash();
        if(visitedHashes.contains(hash)){
            return;
        }
        visitedHashes.add(hash);
        boolean foundMove = false;
        for (int i = 0; i < moves.length; i++){
            if (moves[i] == 0) continue;
            for (int j = 1; j < 25; j++){
                if (board.isLegal(player, j, moves[i])){
                    Board nextBoard = new Board(board);
                    nextBoard.move(player, j, moves[i]);
                    nextBoard.addToHistory(i+j*10);
                    int[] nextMoves = moves.clone();
                    nextMoves[i] = 0;
                    generateAllLegalStates(nextBoard, player, nextMoves, outputs, visitedHashes);
                    foundMove = true;
                }
            }
        }
        if (!foundMove){
            outputs.add(board);
        }
    }
}
