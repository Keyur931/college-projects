import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * The snake itself: a deque of grid points with the head at the front.
 * Handles movement, growth, shrinking (Corrupted Apple), and self-collision.
 */
public class Snake {

    public enum Direction { UP, DOWN, LEFT, RIGHT }

    private Deque<Point> body;
    private Direction direction;
    private boolean growPending;

    public Snake(int startX, int startY) {
        body = new ArrayDeque<>();
        body.addFirst(new Point(startX, startY));
        body.addLast(new Point(startX - 1, startY));
        body.addLast(new Point(startX - 2, startY));
        direction = Direction.RIGHT;
        growPending = false;
    }

    /** Change direction, ignoring attempts to reverse directly into the body. */
    public void setDirection(Direction newDir) {
        if (isOpposite(direction, newDir)) return;
        direction = newDir;
    }

    private boolean isOpposite(Direction a, Direction b) {
        return (a == Direction.UP && b == Direction.DOWN)
            || (a == Direction.DOWN && b == Direction.UP)
            || (a == Direction.LEFT && b == Direction.RIGHT)
            || (a == Direction.RIGHT && b == Direction.LEFT);
    }

    /** Where the head would land next tick, without mutating state. */
    public Point peekNextHead() {
        Point head = body.peekFirst();
        int nx = head.x;
        int ny = head.y;
        switch (direction) {
            case UP:    ny--; break;
            case DOWN:  ny++; break;
            case LEFT:  nx--; break;
            case RIGHT: nx++; break;
        }
        return new Point(nx, ny);
    }

    /** Advance the snake one tile in its current direction. */
    public void move() {
        Point newHead = peekNextHead();
        body.addFirst(newHead);
        if (growPending) {
            growPending = false;
        } else {
            body.removeLast();
        }
    }

    /** Mark the snake to grow by one segment on the next move(). */
    public void grow() {
        growPending = true;
    }

    /** Remove up to n segments from the tail (Corrupted Apple penalty). Never below length 1. */
    public void shrink(int n) {
        for (int i = 0; i < n && body.size() > 1; i++) {
            body.removeLast();
        }
    }

    /** True if the head overlaps any other body segment. */
    public boolean checkSelfCollision() {
        Point head = body.peekFirst();
        int overlaps = 0;
        for (Point p : body) {
            if (p.equals(head)) overlaps++;
        }
        return overlaps > 1;
    }

    public List<Point> getBody() {
        return new ArrayList<>(body);
    }

    public Point getHead() {
        return body.peekFirst();
    }

    public Direction getDirection() {
        return direction;
    }

    /** Used only when restoring from a rewound GameState - bypasses reversal checks. */
    public void setDirectionRaw(Direction d) {
        direction = d;
    }

    /** Replace the entire body (used when restoring a GameState during rewind). */
    public void restoreBody(List<Point> newBody) {
        body = new ArrayDeque<>();
        for (Point p : newBody) {
            body.addLast(new Point(p));
        }
    }
}