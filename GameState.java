import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * GameState captures a full, immutable snapshot of the game at one tick:
 * the snake's body & direction, the food on the board, the obstacles,
 * score, and time-mechanic counters. A new GameState is pushed onto a
 * Stack<GameState> every tick (see TimeManager) so the game can rewind
 * by popping snapshots back off the stack.
 *
 * Every mutable field (lists, points) is deep-copied on construction so
 * that later mutation of the live game objects can never corrupt a
 * snapshot already sitting in the history stack.
 */
public class GameState {

    private final List<Point> snakeBody;
    private final Snake.Direction direction;
    private final Point foodPosition;
    private final Food.FoodType foodType;
    private final List<Point> obstacles;
    private final int score;
    private final int chronoCharges;
    private final int rewindsLeft;
    private final int speedBoostTicksRemaining;
    private final boolean gameOver;
    private final long tick;

    public GameState(List<Point> snakeBody,
                      Snake.Direction direction,
                      Point foodPosition,
                      Food.FoodType foodType,
                      List<Point> obstacles,
                      int score,
                      int chronoCharges,
                      int rewindsLeft,
                      int speedBoostTicksRemaining,
                      boolean gameOver,
                      long tick) {

        this.snakeBody = new ArrayList<>();
        for (Point p : snakeBody) {
            this.snakeBody.add(new Point(p));
        }

        this.direction = direction;
        this.foodPosition = (foodPosition == null) ? null : new Point(foodPosition);
        this.foodType = foodType;

        this.obstacles = new ArrayList<>();
        for (Point p : obstacles) {
            this.obstacles.add(new Point(p));
        }

        this.score = score;
        this.chronoCharges = chronoCharges;
        this.rewindsLeft = rewindsLeft;
        this.speedBoostTicksRemaining = speedBoostTicksRemaining;
        this.gameOver = gameOver;
        this.tick = tick;
    }

    public List<Point> getSnakeBody() {
        List<Point> copy = new ArrayList<>();
        for (Point p : snakeBody) copy.add(new Point(p));
        return copy;
    }

    public Snake.Direction getDirection() { return direction; }
    public Point getFoodPosition() { return foodPosition == null ? null : new Point(foodPosition); }
    public Food.FoodType getFoodType() { return foodType; }

    public List<Point> getObstacles() {
        List<Point> copy = new ArrayList<>();
        for (Point p : obstacles) copy.add(new Point(p));
        return copy;
    }

    public int getScore() { return score; }
    public int getChronoCharges() { return chronoCharges; }
    public int getRewindsLeft() { return rewindsLeft; }
    public int getSpeedBoostTicksRemaining() { return speedBoostTicksRemaining; }
    public boolean isGameOver() { return gameOver; }
    public long getTick() { return tick; }
}