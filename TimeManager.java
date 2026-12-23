import java.util.Stack;

/**
 * Owns the rewind history stack plus the two time-related currencies:
 *   - rewindsLeft:   free rewinds granted by the chosen Difficulty
 *   - chronoCharges: extra rewinds earned by collecting Time Crystals
 *
 * A GameState is pushed every tick via recordState(). rewind() pops the
 * most recent snapshot, restores the game to that earlier state, and then
 * applies the rewind cost to the counters that were valid at that point.
 *
 * This keeps the board and the available rewind resources in sync after a
 * rewind, without letting a rewind refund itself or reintroduce already
 * spent charges. The snapshot still records the historical numbers for debug
 * and HUD tracing, but the live counters are updated to the post-rewind
 * state rather than the pre-rewind one.
 */
public class TimeManager {

    private Stack<GameState> history;
    private int rewindsLeft;
    private int chronoCharges;

    public TimeManager(int startingRewinds) {
        this.history = new Stack<>();
        this.rewindsLeft = startingRewinds;
        this.chronoCharges = 0;
    }

    /** Push a snapshot of the current tick onto the history stack. */
    public void recordState(GameState state) {
        history.push(state);
        if (history.size() > Constants.MAX_HISTORY) {
            history.removeElementAt(0); // drop the oldest snapshot to cap memory use
        }
    }

    public boolean canRewind() {
        return !history.isEmpty() && (rewindsLeft > 0 || chronoCharges > 0);
    }

    /**
     * Pop the most recent snapshot off the stack and apply the rewind cost to
     * the state that will exist after jumping back in time.
     *
     * The historical snapshot reflects the state before the rewind action.
     * After the rewind, the counters should be the same historical values minus
     * the one charge spent to perform the rewind, so the board and HUD remain
     * consistent with each other.
     */
    public GameState rewind() {
        if (!canRewind()) return null;

        GameState previous = history.pop();

        int remainingRewinds = previous.getRewindsLeft();
        int remainingChrono = previous.getChronoCharges();

        if (remainingRewinds > 0) {
            remainingRewinds--;
        } else {
            remainingChrono--;
        }

        this.rewindsLeft = remainingRewinds;
        this.chronoCharges = remainingChrono;
        return previous;
    }

    public void addChronoCharge() {
        chronoCharges++;
    }

    public void setChronoCharges(int value) {
        this.chronoCharges = value;
    }

    public void setRewindsLeft(int value) {
        this.rewindsLeft = value;
    }

    public int getChronoCharges() { return chronoCharges; }
    public int getRewindsLeft() { return rewindsLeft; }
    public int getHistorySize() { return history.size(); }
}