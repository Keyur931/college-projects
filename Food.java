import java.awt.Point;
import java.util.List;
import java.util.Random;

/**
 * A single food item on the board. Four types exist:
 *   NORMAL_APPLE    (green)  +1 score
 *   TIME_CRYSTAL    (blue)   +1 Chrono Charge (extra rewind currency)
 *   CORRUPTED_APPLE (red)    lose 2 body segments
 *   SPEED_ORB       (purple) temporary speed increase
 */
public class Food {

    public enum FoodType { NORMAL_APPLE, TIME_CRYSTAL, CORRUPTED_APPLE, SPEED_ORB }

    private Point position;
    private FoodType type;
    private final Random random = new Random();

    public Food() {
    }

    /** Place a new food item on a tile not occupied by the snake or obstacles. */
    public void spawn(List<Point> snakeBody, List<Point> obstacles) {
        Point candidate;
        do {
            int x = random.nextInt(Constants.GRID_WIDTH);
            int y = random.nextInt(Constants.GRID_HEIGHT);
            candidate = new Point(x, y);
        } while (snakeBody.contains(candidate) || obstacles.contains(candidate));

        position = candidate;
        type = rollType();
    }

    private FoodType rollType() {
        int roll = random.nextInt(100);
        if (roll < 60) return FoodType.NORMAL_APPLE;    // 60%
        if (roll < 75) return FoodType.TIME_CRYSTAL;    // 15%
        if (roll < 90) return FoodType.CORRUPTED_APPLE; // 15%
        return FoodType.SPEED_ORB;                      // 10%
    }

    public Point getPosition() { return position; }
    public FoodType getType() { return type; }

    /** Used when restoring a GameState during rewind. */
    public void restore(Point pos, FoodType t) {
        this.position = pos;
        this.type = t;
    }
}