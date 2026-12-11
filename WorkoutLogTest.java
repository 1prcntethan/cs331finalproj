import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WorkoutLogTest {
  private static final LocalDate DAY = LocalDate.of(2026, 12, 11);
  private final WorkoutLog log = new WorkoutLog();

  @Test void holdOnly() {
    Entry e = new Entry(0, DAY, "Plank", 0, 0, 1);
    assertEquals(0, e.getId());
    assertEquals(DAY, e.getDate());
    assertEquals("Plank", e.getExercise());
    assertEquals(0, e.getSets());
    assertEquals(0, e.getReps());
    assertEquals(1, e.getSeconds());
  }

  @Test void setsOnly() {
    Entry e = new Entry(7, DAY.minusDays(1), "Dips", 3, 8, 0);
    assertEquals(7, e.getId());
    assertEquals(DAY.minusDays(1), e.getDate());
    assertEquals("Dips", e.getExercise());
    assertEquals(3, e.getSets());
    assertEquals(8, e.getReps());
    assertEquals(0, e.getSeconds());
  }

  @ParameterizedTest
  @CsvSource({"-1,1,0", "1,-1,0", "1,1,-1", "0,1,2", "1,0,2", "0,0,0"})
  void invalidNumbers(int sets, int reps, int seconds) {
    assertThrows(IllegalArgumentException.class, () -> log.add(DAY, "A", sets, reps, seconds));
    assertTrue(log.getEntries().isEmpty());
  }

  @Test void invalidIdentity() {
    assertThrows(IllegalArgumentException.class, () -> new Entry(-1, DAY, "A", 1, 1, 0));
    assertThrows(IllegalArgumentException.class, () -> log.add(DAY, "  ", 1, 1, 0));
    assertThrows(NullPointerException.class, () -> log.add(null, "A", 1, 1, 0));
    assertThrows(NullPointerException.class, () -> log.add(DAY, null, 1, 1, 0));
  }

  // Neither lookup loop runs on an empty log.
  @Test void emptyLog() {
    assertFalse(log.remove(0));
    assertFalse(log.edit(0, DAY, "A", 1, 1, 0));
    assertTrue(log.getEntries().isEmpty());
  }

  // Both loops run once. Removing the last entry must not free its ID.
  @Test void singleEntry() {
    int id = log.add(DAY, "A", 1, 1, 0);
    List<Entry> snapshot = log.getEntries();
    assertTrue(log.edit(id, DAY, "B", 0, 0, 3));
    assertEquals("A", snapshot.get(0).getExercise());
    assertEquals("B", log.getEntries().get(0).getExercise());
    assertTrue(log.remove(id));
    assertTrue(log.getEntries().isEmpty());
    assertNotEquals(id, log.add(DAY, "C", 1, 1, 1));
  }

  // Multiple iterations, both a later match and a miss.
  @Test void middleEntry() {
    int first = log.add(DAY, "A", 1, 1, 0);
    int middle = log.add(DAY, "B", 1, 1, 0);
    int last = log.add(DAY, "C", 1, 1, 0);
    assertTrue(log.edit(middle, DAY.minusDays(1), "D", 2, 3, 4));
    List<Entry> entries = log.getEntries();
    assertEquals(first, entries.get(0).getId());
    Entry changed = entries.get(1);
    assertEquals(middle, changed.getId());
    assertEquals(DAY.minusDays(1), changed.getDate());
    assertEquals("D", changed.getExercise());
    assertEquals(2, changed.getSets());
    assertEquals(3, changed.getReps());
    assertEquals(4, changed.getSeconds());
    assertEquals(last, entries.get(2).getId());
    assertTrue(log.remove(middle));
    assertFalse(log.remove(middle));
    assertFalse(log.edit(middle, DAY, "E", 1, 1, 0));
    assertEquals(List.of(entries.get(0), entries.get(2)), log.getEntries());
    entries.clear();
    assertEquals(2, log.getEntries().size());
  }

  @Test void rejectedEditKeepsOriginal() {
    int id = log.add(DAY, "A", 1, 1, 0);
    assertThrows(IllegalArgumentException.class, () -> log.edit(id, DAY, "B", 0, 1, 0));
    assertEquals("A", log.getEntries().get(0).getExercise());
  }
}
