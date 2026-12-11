import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A mutable log of workout entries.
 *
 * <p>Abstract state: a list of workout entries in the order they were added. Each entry has a
 * unique ID that is never reused, even after the entry is removed.
 */
public final class WorkoutLog {
  // AF(this) = the list of entries in this.entries, where entries.get(0) was added first
  //            and the last element was added most recently
  // RI: entries != null
  //     && nextId >= 0
  //     && nextId > entries.get(entries.size() - 1).getId() if entries is nonempty   (fast)
  //     && no element of entries is null                                              (slow)
  //     && for all 0 <= i < entries.size() - 1:
  //          entries.get(i).getId() < entries.get(i + 1).getId()                      (slow)

  /** When true, checkRep also runs the O(n) clauses. Enable with -Dworkoutlog.slowchecks=true. */
  private static final boolean SLOW_CHECKS = Boolean.getBoolean("workoutlog.slowchecks");

  private final List<Entry> entries;
  private int nextId;

  /**
   * Creates an empty workout log.
   */
  public WorkoutLog() {
    entries = new ArrayList<Entry>();
    nextId = 0;
    checkRep();
  }

  /**
   * Adds a new workout entry to the end of this log.
   *
   * @param date the date of the workout, must not be null
   * @param exercise the exercise performed, must not be null
   * @param sets the number of sets
   * @param reps the number of reps per set
   * @param seconds the hold duration in seconds
   * @throws IllegalArgumentException if exercise is blank, if sets, reps, or seconds is negative,
   *     if exactly one of sets and reps is zero, or if both sets and seconds are zero
   * @modifies this
   * @effects appends a new entry with these values and a fresh ID to this log
   * @return the ID of the new entry, which differs from the ID of every entry ever added
   *     to this log
   */
  public int add(LocalDate date, String exercise, int sets, int reps, int seconds) {
    checkRep();
    Entry newEntry = new Entry(nextId, date, exercise, sets, reps, seconds);
    entries.add(newEntry);
    nextId++;
    checkRep();
    return newEntry.getId();
  }

  /**
   * Removes the entry with the given ID, if there is one.
   *
   * @param id the ID of the entry to remove
   * @modifies this
   * @effects removes the entry with this ID from this log, if present
   * @return true if an entry was removed, false if no entry has this ID
   */
  public boolean remove(int id) {
    checkRep();
    boolean removed = false;
    for (int i = 0; i < entries.size() && !removed; i++) {
      if (entries.get(i).getId() == id) {
        entries.remove(i);
        removed = true;
      }
    }
    checkRep();
    return removed;
  }

  /**
   * Changes a workout without changing its ID or position.
   *
   * @param id the ID to look up
   * @param date the new date, must not be null
   * @param exercise the new exercise name, must not be null
   * @param sets the new set count
   * @param reps the new reps per set
   * @param seconds the new hold duration
   * @modifies this
   * @effects replaces the matching entry if present and valid, otherwise leaves this unchanged
   * @return true if replaced, false if no entry has this ID
   * @throws IllegalArgumentException if the ID exists and the values are invalid as in add
   */
  public boolean edit(int id, LocalDate date, String exercise, int sets, int reps, int seconds) {
    checkRep();
    for (int i = 0; i < entries.size(); i++) {
      if (entries.get(i).getId() == id) {
        entries.set(i, new Entry(id, date, exercise, sets, reps, seconds));
        checkRep();
        return true;
      }
    }
    checkRep();
    return false;
  }

  /** @return a fresh list of all entries in insertion order, independent of later changes */
  public List<Entry> getEntries() {
    checkRep();
    return new ArrayList<>(entries);
  }

  /** Throws IllegalStateException if the representation invariant is violated. */
  private void checkRep() {
    // Fast clauses: O(1), always checked.
    if (entries == null) {
      throw new IllegalStateException("entries is null");
    }
    if (nextId < 0) {
      throw new IllegalStateException("nextId is negative");
    }
    if (!entries.isEmpty() && nextId <= entries.get(entries.size() - 1).getId()) {
      throw new IllegalStateException("nextId is not greater than the last entry's ID");
    }
    // Slow clauses: O(n), only checked when enabled.
    if (SLOW_CHECKS) {
      for (int i = 0; i < entries.size(); i++) {
        if (entries.get(i) == null) {
          throw new IllegalStateException("entries has a null element");
        }
        if (i > 0 && entries.get(i - 1).getId() >= entries.get(i).getId()) {
          throw new IllegalStateException("entry IDs are not strictly increasing");
        }
      }
    }
  }
}
