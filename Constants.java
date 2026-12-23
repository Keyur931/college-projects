import java.awt.Color;

/**
 * Central place for all tunable game constants: grid dimensions, colors,
 * speeds, and the Difficulty enum that ties them together.
 */
public class Constants {

    // ---- Grid / window ----
    public static final int TILE_SIZE = 25;
    public static final int GRID_WIDTH = 30;
    public static final int GRID_HEIGHT = 20;
    public static final int SCREEN_WIDTH = TILE_SIZE * GRID_WIDTH;
    public static final int SCREEN_HEIGHT = TILE_SIZE * GRID_HEIGHT;
    public static final int HUD_HEIGHT = 40;

    // ---- Speeds (Timer delay in ms; lower = faster) ----
    public static final int SPEED_EASY = 150;
    public static final int SPEED_MEDIUM = 100;
    public static final int SPEED_HARD = 70;

    // ---- Rewinds per difficulty ----
    public static final int REWINDS_EASY = 5;
    public static final int REWINDS_MEDIUM = 3;
    public static final int REWINDS_HARD = 2;

    public static final int HARD_OBSTACLE_COUNT = 12;

    // ---- Speed Orb ----
    public static final int SPEED_ORB_DURATION_TICKS = 40;
    public static final int SPEED_BOOST_DELAY_REDUCTION = 40;
    public static final int MIN_DELAY = 25;

    // ---- Rewind history cap (avoid unbounded memory growth on long games) ----
    public static final int MAX_HISTORY = 1000;

    // ---- Colors ----
    public static final Color COLOR_BG = new Color(18, 18, 24);
    public static final Color COLOR_GRID = new Color(30, 30, 38);
    public static final Color COLOR_SNAKE_HEAD = new Color(80, 220, 120);
    public static final Color COLOR_SNAKE_BODY = new Color(40, 160, 90);
    public static final Color COLOR_OBSTACLE = new Color(95, 95, 105);

    public static final Color COLOR_NORMAL_APPLE = new Color(60, 200, 90);   // green
    public static final Color COLOR_TIME_CRYSTAL = new Color(70, 160, 240); // blue
    public static final Color COLOR_CORRUPTED_APPLE = new Color(200, 40, 40); // red
    public static final Color COLOR_SPEED_ORB = new Color(180, 80, 220);    // purple

    public static final Color COLOR_HUD_TEXT = new Color(230, 230, 235);
    public static final Color COLOR_HUD_ACCENT = new Color(70, 160, 240);

    /** Difficulty modes: base tick speed, starting rewinds, and whether obstacles spawn. */
    public enum Difficulty {
        EASY("Easy", SPEED_EASY, REWINDS_EASY, false),
        MEDIUM("Medium", SPEED_MEDIUM, REWINDS_MEDIUM, false),
        HARD("Hard", SPEED_HARD, REWINDS_HARD, true);

        public final String label;
        public final int baseDelay;
        public final int startingRewinds;
        public final boolean hasObstacles;

        Difficulty(String label, int baseDelay, int startingRewinds, boolean hasObstacles) {
            this.label = label;
            this.baseDelay = baseDelay;
            this.startingRewinds = startingRewinds;
            this.hasObstacles = hasObstacles;
        }
    }
}