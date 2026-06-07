package cristal.itamar.bgackgammon;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;
import static cristal.itamar.bgackgammon.Board.BLACK;
import static cristal.itamar.bgackgammon.Board.WHITE;

import android.icu.lang.UCharacter;
import android.media.Image;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.w3c.dom.Text;

import java.util.List;

public class MainActivity extends AppCompatActivity {


    private BackgammonModel model;

    private int selectedDice = -1;

    private boolean flipBoard = false;

    private boolean isGameOver = false;

    private static final int[] point_ids = new int[]{
            R.id.bar_black,
            R.id.point1,
            R.id.point2,
            R.id.point3,
            R.id.point4,
            R.id.point5,
            R.id.point6,
            R.id.point7,
            R.id.point8,
            R.id.point9,
            R.id.point10,
            R.id.point11,
            R.id.point12,
            R.id.point13,
            R.id.point14,
            R.id.point15,
            R.id.point16,
            R.id.point17,
            R.id.point18,
            R.id.point19,
            R.id.point20,
            R.id.point21,
            R.id.point22,
            R.id.point23,
            R.id.point24,
            R.id.bar_white
    };

    private static final int[] dice_ids = new int[]{
            R.id.dice0,
            R.id.dice1,
            R.id.dice2,
            R.id.dice3
    };

    private static final int[] dice_drawables = new int[]{
            R.drawable.die1,
            R.drawable.die2,
            R.drawable.die3,
            R.drawable.die4,
            R.drawable.die5,
            R.drawable.die6,
            R.drawable.die1selected,
            R.drawable.die2selected,
            R.drawable.die3selected,
            R.drawable.die4selected,
            R.drawable.die5selected,
            R.drawable.die6selected,
    };

    private boolean playBot = false;

    private int roll_overlay_state = GONE;
    private int game_over_overlay_state = GONE;

    private int winner_state = -1;

    private float rotation_state = 0f;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_page);
        model = new BackgammonModel();
    }
    public int dpToPx(float dp) {
        float density = this.getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    public int getCheckersInPoint(int point){
        int points = 0;
        LinearLayout pointView = findViewById(point_ids[point]);
        for(int i = 0; i < pointView.getChildCount(); i++){
            points += ((LinearLayout) pointView.getChildAt(i)).getChildCount();
        }
        return points;
    }

    public int getCheckersInPoint(int point, int player){
        int points = 0;
        LinearLayout pointView = findViewById(point_ids[point]);
        char requiredTag = player == BLACK ? 'B' : 'W';
        for(int i = 0; i < pointView.getChildCount(); i++){
            LinearLayout col = (LinearLayout) pointView.getChildAt(i);
            for (int j = 0; j < col.getChildCount(); j++){
                Object tag = col.getChildAt(j).getTag();
                if (tag instanceof Character && (char) tag == requiredTag){
                    points++;
                }
            }
        }
        return points;
    }
    public void addToPoint(int point, int player){
        LinearLayout pointView = findViewById(point_ids[point]);
        if (getCheckersInPoint(point)%5 == 0){
            int v = dpToPx(64f/(pointView.getChildCount()+1));
            for(int i = 0; i < pointView.getChildCount(); i++){
                LinearLayout col = (LinearLayout) pointView.getChildAt(i);
                LinearLayout.LayoutParams colParams = (LinearLayout.LayoutParams) col.getLayoutParams();
                colParams.width = v;
                col.setLayoutParams(colParams);
            }
            LinearLayout latestCol = new LinearLayout(this);
            latestCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    v,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            latestCol.setLayoutParams(layoutParams);
            pointView.addView(latestCol);
        }
        LinearLayout latestCol = (LinearLayout) (pointView.getChildAt(pointView.getChildCount()-1));
        ImageView pieceView = new ImageView(this);
        LinearLayout.LayoutParams pieceParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0
        );
        pieceParams.weight = 1;
        pieceView.setImageResource(player == BLACK ? R.drawable.piece_black : R.drawable.piece_white);
        pieceView.setTag(player == BLACK ? 'B' : 'W');
        pieceView.setLayoutParams(pieceParams);
        pieceView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        pieceView.setAdjustViewBounds(true);
        latestCol.addView(pieceView);
    }

    public void removeFromPoint(int point, int player){
        char requiredTag = player == BLACK ? 'B' : 'W';
        LinearLayout pointView = findViewById(point_ids[point]);
        LinearLayout latestCol = (LinearLayout) (pointView.getChildAt(pointView.getChildCount()-1));
        for (int i = 0; i < latestCol.getChildCount(); i++){
            Object tag = latestCol.getChildAt(i).getTag();
            if (tag instanceof Character && (char) tag == requiredTag){
                latestCol.removeViewAt(i);
                break;
            }
        }
        if (getCheckersInPoint(point)%5 == 0){
            pointView.removeViewAt(pointView.getChildCount()-1);
            if (pointView.getChildCount() > 0){
                int v = dpToPx(64f/(pointView.getChildCount()));
                for (int i = 0; i < pointView.getChildCount(); i++){
                    LinearLayout col =  (LinearLayout) pointView.getChildAt(i);
                    LinearLayout.LayoutParams colParams = (LinearLayout.LayoutParams) col.getLayoutParams();
                    colParams.width = v;
                    col.setLayoutParams(colParams);
                }
            }
        }
    }

    public void clearBoard(){
        for (int i = 0; i < 26; i++){
            ((LinearLayout) findViewById(point_ids[i])).removeAllViews();
        }
    }



    public void updateBoard(){
        for (int i = 1; i < 25; i++){
            int virtualAmount = model.getBoard().getPoint(i, BLACK);
            int actualAmount = getCheckersInPoint(i, BLACK);
            int diff = virtualAmount - actualAmount;
            if (diff > 0){
                for (int j = 0; j < diff; j++){
                    addToPoint(i, BLACK);
                }
            } else if (diff < 0) {
                for (int j = 0; j < Math.abs(diff); j++){
                    removeFromPoint(i, BLACK);
                }
            }
        }
        for (int i = 1; i < 25; i++){
            int virtualAmount = model.getBoard().getPoint(i, WHITE);
            int actualAmount = getCheckersInPoint(i, WHITE);
            int diff = virtualAmount - actualAmount;
            if (diff > 0){
                for (int j = 0; j < diff; j++){
                    addToPoint(i, WHITE);
                }
            } else if (diff < 0) {
                for (int j = 0; j < Math.abs(diff); j++){
                    removeFromPoint(i, WHITE);
                }
            }
        }

        int virtualAmount = model.getBoard().getCaptured(BLACK);
        int actualAmount = getCheckersInPoint(0);
        int diff = virtualAmount - actualAmount;
        if (diff > 0){
            for (int j = 0; j < diff; j++){
                addToPoint(0, BLACK);
            }
        } else if (diff < 0) {
            for (int j = 0; j < Math.abs(diff); j++){
                removeFromPoint(0, BLACK);
            }
        }

        virtualAmount = model.getBoard().getCaptured(WHITE);
        actualAmount = getCheckersInPoint(25);
        diff = virtualAmount - actualAmount;
        if (diff > 0){
            for (int j = 0; j < diff; j++){
                addToPoint(25, WHITE);
            }
        } else if (diff < 0) {
            for (int j = 0; j < Math.abs(diff); j++){
                removeFromPoint(25, WHITE);
            }
        }



    }
    public void startGame(){
        isGameOver = false;
        loadActivityMain();
        model.startGame();
        findViewById(R.id.game_over_overlay).setVisibility(GONE);
        findViewById(R.id.roll_overlay).setVisibility(VISIBLE);
        roll_overlay_state = VISIBLE;
        game_over_overlay_state = GONE;
        for (int i=0; i<4; i++){
            findViewById(dice_ids[i]).setVisibility(INVISIBLE);
        }
        clearBoard();
        updateBoard();
    }

    public void onStartGameClick(View view){
        startGame();
    }

    public void loadActivityMain(){
        setContentView(R.layout.activity_main);
        for (int i = 0; i < 26; i++){
            LinearLayout pointView = findViewById(point_ids[i]);
            int finalI = i;
            pointView.setOnClickListener((v)->{
                onPointClick(finalI);
            });
        }
    }

    public void onToggleSettingsClick(View view){
        if (playBot && model.getCurrentPlayer() == WHITE) return;
        if (view.getId() == R.id.setting_button_main){
            setContentView(R.layout.settings_page);
            if (flipBoard){
                ((ImageButton) findViewById(R.id.toggle_flip_button)).setImageResource(R.drawable.flip_board_toggle_on);
            }
        } else if (view.getId() == R.id.setting_button_settings) {
            loadActivityMain();
            updateBoard();
            findViewById(R.id.game_over_overlay).setVisibility(game_over_overlay_state);
            findViewById(R.id.roll_overlay).setVisibility(roll_overlay_state);
            renderEndGameOverlay(winner_state);
            selectedDice = -1;
            for (int i = 0; i < 4; i++){
                if (model.getRolls()[i] != 0){
                    ImageView diceView = findViewById(dice_ids[i]);
                    diceView.setImageResource(dice_drawables[model.getRolls()[i]-1]);
                    diceView.setVisibility(VISIBLE);
                }
            }
            findViewById(R.id.main_frame).setRotationX(rotation_state);
        }
    }

    public void onToggleBoardFlipCLick(View view){
        ImageButton toggleButton = (ImageButton) view;
        if (flipBoard){
            toggleButton.setImageResource(R.drawable.flip_board_toggle_off);
            flipBoard = false;
        } else {
            toggleButton.setImageResource(R.drawable.flip_board_toggle_on);
            flipBoard = true;
        }
    }
    public void startSession(boolean playBot){
        loadActivityMain();
        this.playBot = playBot;
        model.startNewSession();
        startGame();
    }

    public void onStartSessionClick(View view){
        startSession(false);
    }

    public void onStartSessionBotClick(View view){
        startSession(true);
    }

    public void onPointClick(int point){
        if (playBot && model.getCurrentPlayer() == WHITE) return;
        selectPoint(point);
    }

    public void selectPoint(int point){
        if (isGameOver) return;
        if (selectedDice == -1) return;
        if (point == 0 || point == 25){
            point = 1;
        }
        if (model.move(model.getCurrentPlayer(), point, selectedDice)){
            findViewById(dice_ids[selectedDice]).setVisibility(INVISIBLE);
            selectedDice = -1;
            updateBoard();
        }
        if (!model.getBoard().hasLegalMoves(model.getCurrentPlayer(), model.getRolls())){
            if (model.getBoard().isGameOver() != -1){
                advanceTurn();
                return;
            }
            for (int move : model.getRolls()){
                if (move != 0){
                    noLegalMovesAnnouncement();
                    new Handler(Looper.getMainLooper()).postDelayed(this::advanceTurn,2250L);
                    advanceTurn();
                    return;
                }
            }
            advanceTurn();

        }
    }

    public void onDiceClick(View view){
        if (playBot && model.getCurrentPlayer() == WHITE) return;
        selectDice(view);
    }

    public void selectDice(View view){
        if (isGameOver) return;
        if (selectedDice != -1){
            ImageView prevDice = findViewById(dice_ids[selectedDice]);
            prevDice.setImageResource(dice_drawables[model.getRolls()[selectedDice]-1]);
        }
        selectedDice = Integer.parseInt((String) view.getTag());
        ImageView diceView = (ImageView) view;
        diceView.setImageResource(dice_drawables[model.getRolls()[selectedDice]+5]);
    }

    public void noLegalMovesAnnouncement(){
        findViewById(R.id.no_legal_moves_overlay).setVisibility(VISIBLE);
        new Handler(Looper.getMainLooper()).postDelayed(()->{
            findViewById(R.id.no_legal_moves_overlay).setVisibility(GONE);
        },2000L);
    }

    public void advanceTurn(){
        int winner = model.getBoard().isGameOver();
        if (winner != -1){
            endGame(winner);
            return;
        }
        for (int id : dice_ids){
            findViewById(id).setVisibility(INVISIBLE);
        }
        model.clearRolls();
        model.advancePlayer();
        if (flipBoard){
            if (model.getCurrentPlayer() == BLACK){
                findViewById(R.id.main_frame).setRotation(0f);
                rotation_state = 0f;
            } else {
                findViewById(R.id.main_frame).setRotation(180f);
                rotation_state = 180f;
            }
        }
        findViewById(R.id.roll_overlay).setVisibility(VISIBLE);
        roll_overlay_state = VISIBLE;
        if (playBot && model.getCurrentPlayer() == WHITE) playBot();
    }

    public void playBot(){
        model.roll();
        new Handler(Looper.getMainLooper()).postDelayed(this::updateRollVisuals,500L);
        Board bestState = model.determineBestBoard(model.getCurrentPlayer());
        List<Integer> history = bestState.getHistory();
        int j = 2;
        for (int i = 0; i < bestState.getHistory().size(); i++){
            int finalI = i;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                int dice = history.get(finalI)%10;
                selectDice(findViewById(dice_ids[dice]));
            },500L*j + 800L);
            j++;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                int point = history.get(finalI)/10;
                selectPoint(point);
            },500L*j + 800L);
            j++;
        }
    }

    public void endGame(int winner){
        winner_state = winner;
        isGameOver = true;
        findViewById(R.id.main_frame).setRotationX(0f);
        if (winner%2 == 0){
            model.setSessionScore(BLACK, model.getSessionScore(BLACK) + 1 + (winner+1)/2);
        } else {
            model.setSessionScore(WHITE, model.getSessionScore(WHITE) + 1 + winner/2);
        }
        findViewById(R.id.game_over_overlay).setVisibility(VISIBLE);
        game_over_overlay_state = VISIBLE;
       renderEndGameOverlay(winner);
    }

    public void renderEndGameOverlay(int winner){
        ((TextView) findViewById(R.id.winner_display)).setText(winner%2 == 0 ? R.string.black_win_message : R.string.white_win_message);
        TextView bonusDisplay = findViewById(R.id.bonus_display);
        if (winner > 1) bonusDisplay.setText(R.string.gammon_bonus_message);
        if (winner > 3) bonusDisplay.setText(R.string.backgammon_bonus_message);
        ((TextView) findViewById(R.id.black_session_score)).setText(String.valueOf(model.getSessionScore(BLACK)));
        ((TextView) findViewById(R.id.white_session_score)).setText(String.valueOf(model.getSessionScore(WHITE)));
    }

    public void onEndSessionClick(View view){
        setContentView(R.layout.end_session_layout);
        TextView finalBlackScore = findViewById(R.id.final_black_session_score);
        TextView finalWhiteScore = findViewById(R.id.final_white_session_score);
        TextView finalWinner = findViewById(R.id.final_winner_display);
        int black_score = model.getSessionScore(BLACK);
        int white_score = model.getSessionScore(WHITE);
        finalBlackScore.setText(String.valueOf(black_score));
        finalWhiteScore.setText(String.valueOf(white_score));
        if (black_score > white_score){
            finalWinner.setText(R.string.black_win_message);
        } else if (black_score < white_score) {
            finalWinner.setText(R.string.white_win_message);
        } else {
            finalWinner.setText(R.string.tie);
        }
    }

    public void onBackHomeClick(View view){
        setContentView(R.layout.home_page);
    }

    public void onRollClick(View view){
        if (playBot && model.getCurrentPlayer() == WHITE) return;
        model.roll();
        updateRollVisuals();
    }

    public void updateRollVisuals(){
        findViewById(R.id.roll_overlay).setVisibility(GONE);
        roll_overlay_state = GONE;
        for (int i = 0; i < 4; i++){
            if (model.getRolls()[i] != 0){
                ImageView diceView = findViewById(dice_ids[i]);
                diceView.setImageResource(dice_drawables[model.getRolls()[i]-1]);
                diceView.setVisibility(VISIBLE);
            }
        }
        if (!model.getBoard().hasLegalMoves(model.getCurrentPlayer(), model.getRolls())){
            noLegalMovesAnnouncement();
            new Handler(Looper.getMainLooper()).postDelayed(this::advanceTurn,2250L);
        }
    }

}