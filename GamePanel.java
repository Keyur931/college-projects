import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The main game surface: owns the tick Timer, all the game objects,
 * rendering, and keyboard input. Every tick, the live state is snapshotted
 * into a GameState and pushed onto TimeManager's Stack<GameState> BEFORE
 * the snake moves - so a rewind restores the board exactly as it was
 * before the most recent move.
 */
public class GamePanel extends JPanel implements ActionListener {

    private final Constants.Difficulty difficulty;
    private final JFrame frame;

    private Snake snake;
    private Food food;
    private TimeManager timeManager;
    private ScoreManager scoreManager;
    private List<Point> obstacles;

    private Timer timer;
    private int currentBaseDelay;
    private int speedBoostTicksRemaining;
    private long tickCount;

    private boolean gameOver;
    private boolean paused;

    public GamePanel(Constants.Difficulty difficulty, JFrame frame) {
        this.difficulty = difficulty;
        this.frame = frame;

        setPreferredSize(new Dimension(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT + Constants.HUD_HEIGHT));
        setBackground(Constants.COLOR_BG);
        setFocusable(true);

        initGame();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
            }
        });
    }

    private void initGame() {
        snake = new Snake(Constants.GRID_WIDTH / 2, Constants.GRID_HEIGHT / 2);
        obstacles = difficulty.hasObstacles ? generateObstacles(Constants.HARD_OBSTACLE_COUNT) : new ArrayList<>();
        food = new Food();
        food.spawn(snake.getBody(), obstacles);

        timeManager = new TimeManager(difficulty.startingRewinds);
        scoreManager = new ScoreManager();

        currentBaseDelay = difficulty.baseDelay;
        speedBoostTicksRemaining = 0;
        tickCount = 0;
        gameOver = false;
        paused = false;

        if (timer != null) timer.stop();
        timer = new Timer(currentBaseDelay, this);
        timer.start();
    }

    private List<Point> generateObstacles(int count) {
        List<Point> obs = new ArrayList<>();
        Random rand = new Random();
        Point safeZoneCenter = new Point(Constants.GRID_WIDTH / 2, Constants.GRID_HEIGHT / 2);

        while (obs.size() < count) {
            int x = rand.nextInt(Constants.GRID_WIDTH);
            int y = rand.nextInt(Constants.GRID_HEIGHT);
            Point p = new Point(x, y);
            boolean tooCloseToStart = Math.abs(x - safeZoneCenter.x) <= 4 && Math.abs(y - safeZoneCenter.y) <= 2;
            if (!tooCloseToStart && !obs.contains(p)) {
                obs.add(p);
            }
        }
        return obs;
    }

    // 
    // Game loop
    // 

    @Override
    public void actionPerformed(ActionEvent e) {
        gameTick();
    }

    private void gameTick() {
        if (gameOver || paused) return;

        // 1. Snapshot the state BEFORE mutating anything, and push it onto
        //    the rewind stack. This is what makes rewind() possible.
        GameState snapshot = new GameState(
                snake.getBody(),
                snake.getDirection(),
                food.getPosition(),
                food.getType(),
                obstacles,
                scoreManager.getScore(),
                timeManager.getChronoCharges(),
                timeManager.getRewindsLeft(),
                speedBoostTicksRemaining,
                gameOver,
                tickCount
        );
        timeManager.recordState(snapshot);

        // 2. Check what the next head position would be.
        Point nextHead = snake.peekNextHead();
        if (isWallCollision(nextHead) || obstacles.contains(nextHead)) {
            endGame();
            return;
        }

        // 3. Move, then check self collision.
        snake.move();
        if (snake.checkSelfCollision()) {
            endGame();
            return;
        }

        // 4. Food pickup.
        if (snake.getHead().equals(food.getPosition())) {
            applyFoodEffect(food.getType());
            food.spawn(snake.getBody(), obstacles);
        }

        // 5. Tick down any active speed boost.
        if (speedBoostTicksRemaining > 0) {
            speedBoostTicksRemaining--;
            if (speedBoostTicksRemaining == 0) {
                timer.setDelay(currentBaseDelay);
            }
        }

        tickCount++;
        repaint();
    }

    private void applyFoodEffect(Food.FoodType type) {
        switch (type) {
            case NORMAL_APPLE:
                scoreManager.addScore(1);
                snake.grow();
                break;
            case TIME_CRYSTAL:
                timeManager.addChronoCharge();
                snake.grow();
                break;
            case CORRUPTED_APPLE:
                snake.shrink(2);
                break;
            case SPEED_ORB:
                snake.grow();
                speedBoostTicksRemaining = Constants.SPEED_ORB_DURATION_TICKS;
                int boosted = Math.max(Constants.MIN_DELAY, currentBaseDelay - Constants.SPEED_BOOST_DELAY_REDUCTION);
                timer.setDelay(boosted);
                break;
        }
    }

    private boolean isWallCollision(Point p) {
        return p.x < 0 || p.x >= Constants.GRID_WIDTH || p.y < 0 || p.y >= Constants.GRID_HEIGHT;
    }

    private void endGame() {
        gameOver = true;
        timer.stop();
        repaint();
    }

    //
    // Rewind
    // 

    private void performRewind() {
        if (!timeManager.canRewind()) return;

        GameState prev = timeManager.rewind();
        if (prev == null) return;

        snake.restoreBody(prev.getSnakeBody());
        snake.setDirectionRaw(prev.getDirection());
        food.restore(prev.getFoodPosition(), prev.getFoodType());
        scoreManager.setScore(prev.getScore());
        speedBoostTicksRemaining = prev.getSpeedBoostTicksRemaining();
        tickCount = prev.getTick();

        // Restore the counters that were valid at the point in time we rewound to.
        timeManager.setRewindsLeft(prev.getRewindsLeft());
        timeManager.setChronoCharges(prev.getChronoCharges());

        // If we rewound out of a game-over state, resume play.
        gameOver = false;
        if (!timer.isRunning()) timer.start();

        timer.setDelay(speedBoostTicksRemaining > 0
                ? Math.max(Constants.MIN_DELAY, currentBaseDelay - Constants.SPEED_BOOST_DELAY_REDUCTION)
                : currentBaseDelay);

        repaint();
    }

    // 
    // Input
    //

    private void handleKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                snake.setDirection(Snake.Direction.UP);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                snake.setDirection(Snake.Direction.DOWN);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                snake.setDirection(Snake.Direction.LEFT);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                snake.setDirection(Snake.Direction.RIGHT);
                break;
            case KeyEvent.VK_R:
                performRewind();
                break;
            case KeyEvent.VK_P:
                togglePause();
                break;
            case KeyEvent.VK_ENTER:
                if (gameOver) initGame();
                break;
            case KeyEvent.VK_M:
                Main.showDifficultyMenu(frame);
                break;
        }
    }

    private void togglePause() {
        if (gameOver) return;
        paused = !paused;
        repaint();
    }

    // 
    // Rendering
    // 

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2);
        drawObstacles(g2);
        drawFood(g2);
        drawSnake(g2);
        drawHud(g2);

        if (paused && !gameOver) drawOverlay(g2, "PAUSED", "Press P to resume");
        if (gameOver) drawOverlay(g2, "GAME OVER", "Press ENTER to restart  \u00b7  M for menu");
    }

    private void drawGrid(Graphics2D g2) {
        g2.setColor(Constants.COLOR_GRID);
        for (int x = 0; x <= Constants.GRID_WIDTH; x++) {
            g2.drawLine(x * Constants.TILE_SIZE, Constants.HUD_HEIGHT,
                        x * Constants.TILE_SIZE, Constants.HUD_HEIGHT + Constants.SCREEN_HEIGHT);
        }
        for (int y = 0; y <= Constants.GRID_HEIGHT; y++) {
            g2.drawLine(0, Constants.HUD_HEIGHT + y * Constants.TILE_SIZE,
                        Constants.SCREEN_WIDTH, Constants.HUD_HEIGHT + y * Constants.TILE_SIZE);
        }
    }

    private void drawObstacles(Graphics2D g2) {
        g2.setColor(Constants.COLOR_OBSTACLE);
        for (Point p : obstacles) {
            fillTile(g2, p);
        }
    }

    private void drawFood(Graphics2D g2) {
        Point p = food.getPosition();
        if (p == null) return;
        switch (food.getType()) {
            case NORMAL_APPLE:    g2.setColor(Constants.COLOR_NORMAL_APPLE); break;
            case TIME_CRYSTAL:    g2.setColor(Constants.COLOR_TIME_CRYSTAL); break;
            case CORRUPTED_APPLE: g2.setColor(Constants.COLOR_CORRUPTED_APPLE); break;
            case SPEED_ORB:       g2.setColor(Constants.COLOR_SPEED_ORB); break;
        }
        int px = p.x * Constants.TILE_SIZE;
        int py = Constants.HUD_HEIGHT + p.y * Constants.TILE_SIZE;
        g2.fillOval(px + 2, py + 2, Constants.TILE_SIZE - 4, Constants.TILE_SIZE - 4);
    }

    private void drawSnake(Graphics2D g2) {
        List<Point> body = snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            g2.setColor(i == 0 ? Constants.COLOR_SNAKE_HEAD : Constants.COLOR_SNAKE_BODY);
            fillTile(g2, body.get(i));
        }
    }

    private void fillTile(Graphics2D g2, Point p) {
        int px = p.x * Constants.TILE_SIZE;
        int py = Constants.HUD_HEIGHT + p.y * Constants.TILE_SIZE;
        g2.fillRoundRect(px + 1, py + 1, Constants.TILE_SIZE - 2, Constants.TILE_SIZE - 2, 6, 6);
    }

    private void drawHud(Graphics2D g2) {
        g2.setColor(Constants.COLOR_BG.darker());
        g2.fillRect(0, 0, Constants.SCREEN_WIDTH, Constants.HUD_HEIGHT);

        g2.setFont(new Font("Consolas", Font.BOLD, 14));
        g2.setColor(Constants.COLOR_HUD_TEXT);

        String left = String.format("Score: %d   High: %d   %s",
                scoreManager.getScore(), scoreManager.getHighScore(), difficulty.label);
        g2.drawString(left, 10, 25);

        String right = String.format("Rewinds: %d   Chrono Charges: %d",
                timeManager.getRewindsLeft(), timeManager.getChronoCharges());
        FontMetrics fm = g2.getFontMetrics();
        int rightWidth = fm.stringWidth(right);
        g2.setColor(Constants.COLOR_HUD_ACCENT);
        g2.drawString(right, Constants.SCREEN_WIDTH - rightWidth - 10, 25);

        if (speedBoostTicksRemaining > 0) {
            g2.setColor(Constants.COLOR_SPEED_ORB);
            g2.drawString("SPEED BOOST!", Constants.SCREEN_WIDTH / 2 - 45, 25);
        }
    }

    private void drawOverlay(Graphics2D g2, String title, String subtitle) {
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(0, Constants.HUD_HEIGHT, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Consolas", Font.BOLD, 32));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(title);
        g2.drawString(title, (Constants.SCREEN_WIDTH - tw) / 2, Constants.HUD_HEIGHT + Constants.SCREEN_HEIGHT / 2 - 10);

        g2.setFont(new Font("Consolas", Font.PLAIN, 16));
        fm = g2.getFontMetrics();
        int sw = fm.stringWidth(subtitle);
        g2.drawString(subtitle, (Constants.SCREEN_WIDTH - sw) / 2, Constants.HUD_HEIGHT + Constants.SCREEN_HEIGHT / 2 + 20);
    }
}