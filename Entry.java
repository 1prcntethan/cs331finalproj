import java.time.LocalDate;
import java.util.Objects;

/**
 * A single logged workout. Immutable.
 *
 * <p>Abstract state: a workout with an ID, a date, an exercise name (nonblank), a number of
 * sets, a number of reps per set, and a hold duration in seconds. Sets and reps are either both
 * zero or both positive, and at least one of sets or seconds is positive, so every workout has
 * sets and reps, a hold, or both.
 */
public final class Entry {
  // AF(this) = the logged workout with ID = id, date = date, exercise = exercise,
  //            sets = sets, reps per set = reps, hold seconds = seconds
  // RI: id >= 0 && date != null && exercise != null && !exercise.isBlank()
  //     && sets >= 0 && reps >= 0 && seconds >= 0
  //     && (sets == 0) == (reps == 0)
  //     && (sets >= 1 || seconds >= 1)
  private final int id;
  private final LocalDate date;
  private final String exercise;
  private final int sets;
  private final int reps;
  private final int seconds;

  /**
   * Constructs an entry with the given values.
   *
   * @param id the unique id of the entry, must be nonnegative
   * @param date the date of the workout, must not be null
   * @param exercise the exercise performed, must not be null
   * @param sets the number of sets
   * @param reps the number of reps per set
   * @param seconds the hold duration in seconds
   * @throws IllegalArgumentException if id is negative, exercise is blank, or sets, reps, or seconds is negative,
   *     if exactly one of sets and reps is zero, or if both sets and seconds are zero
   */
  public Entry(int id, LocalDate date, String exercise, int sets, int reps, int seconds) {
    if (id < 0) {
      throw new IllegalArgumentException("id must be nonnegative");
    }
    Objects.requireNonNull(date);
    Objects.requireNonNull(exercise);
    if (exercise.isBlank()) {
      throw new IllegalArgumentException("exercise must not be blank");
    }
    if (sets < 0 || reps < 0 || seconds < 0) {
      throw new IllegalArgumentException("sets, reps, and seconds must be nonnegative");
    }
    if ((sets == 0) != (reps == 0)) {
      throw new IllegalArgumentException("sets and reps must both be zero or both positive");
    }
    if (sets == 0 && seconds == 0) {
      throw new IllegalArgumentException("entry needs sets and reps, a hold, or both");
    }
    this.id = id;
    this.date = date;
    this.exercise = exercise;
    this.sets = sets;
    this.reps = reps;
    this.seconds = seconds;
    checkRep();
  }

  /** Throws IllegalStateException if the representation invariant is violated. */
  private void checkRep() {
    if (id < 0
        || date == null
        || exercise == null
        || exercise.isBlank()
        || sets < 0
        || reps < 0
        || seconds < 0
        || (sets == 0) != (reps == 0)
        || (sets == 0 && seconds == 0)) {
      throw new IllegalStateException("Entry representation invariant violated");
    }
  }

  /** @return the unique id of this entry, nonnegative */
  public int getId() {
    checkRep();
    return id;
  }

  /** @return the date of this workout, never null */
  public LocalDate getDate() {
    checkRep();
    return date;
  }

  /** @return the exercise performed, never null and never blank */
  public String getExercise() {
    checkRep();
    return exercise;
  }

  /** @return the number of sets, nonnegative */
  public int getSets() {
    checkRep();
    return sets;
  }

  /** @return the number of reps per set, nonnegative */
  public int getReps() {
    checkRep();
    return reps;
  }

  /** @return the hold duration in seconds, nonnegative */
  public int getSeconds() {
    checkRep();
    return seconds;
  }
}
