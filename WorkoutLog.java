import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * A mutable log of workout entries.
 *
 * <p>Abstract state: a list of workout entries in the order they were added. Each entry has a
 * unique ID that is never reused, even after the entry is removed.
 */
public class WorkoutLog {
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
   * Finds the entries whose exercise name contains the query, ignoring case.
   *
   * @param query the text to look for, must not be null. A blank query matches every entry.
   * @return a new list of the matching entries in the order they were added, never null.
   *     Changing the returned list does not affect this log.
   */
  public List<Entry> search(String query) {
    checkRep();
    Objects.requireNonNull(query);
    String needle = query.toLowerCase(Locale.ROOT);
    List<Entry> results = new ArrayList<Entry>();
    for (Entry e : entries) {
      if (query.isBlank() || e.getExercise().toLowerCase(Locale.ROOT).contains(needle)) {
        results.add(e);
      }
    }
    return results;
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