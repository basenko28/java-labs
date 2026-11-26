package queue;

import static org.junit.Assert.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.Test;

public class QueueTest {
    @Test
    public void heapOperations() {
        ArrayList<Integer> data = new ArrayList<>(List.of(4, 2, 5, 1));
        BinaryHeap<Integer, Integer> min = BinaryHeap.heapify(data, Integer::compare, x -> x);
        assertEquals(1, data.get(0).intValue());
        assertEquals(1, min.peek().intValue());
        assertEquals(4, min.size());
        assertEquals(1, min.replaceTop(6).intValue());
        assertNull(min.find(1));
        assertEquals(6, min.find(6).intValue());
        for (int expected : List.of(2, 4, 5, 6)) {
            assertEquals(expected, min.pop().intValue());
        }
        assertNull(min.peek());
        assertNull(min.replaceTop(9));
        assertNull(min.pop());

        BinaryHeap<Integer, Integer> max = new BinaryHeap<>(Comparator.<Integer>reverseOrder(), x -> x);
        max.push(2);
        max.push(9);
        assertEquals(9, max.pop().intValue());
    }

    @Test
    public void rootAndInternalChanges() {
        JobQueue q = new JobQueue();
        for (int i = 0; i < 7; i++) {
            q.add("J" + i, 10 - i, 2);
        }
        q.change("J1", 20, 3); // Внутренний узел с двумя детьми поднимается в корень.
        assertEquals("J1", q.take());
        q.change("J1", 99, 0); // Работа уже извлечена.
        q.change("J0", 1, 1);  // Текущий корень опускается.
        for (int i = 2; i < 7; i++) {
            assertEquals("J" + i, q.take());
        }
        assertEquals("J0", q.take());
        assertNull(q.take());
    }

    @Test
    public void workAndArrivalBreakTies() {
        JobQueue q = new JobQueue();
        q.add("first", 1, 9);
        q.add("second", 1, 3);
        q.add("third", 1, 2);
        q.change("first", 1, 3);
        assertEquals("third", q.take());
        assertEquals("first", q.take());
        assertEquals("second", q.take());
    }

    @Test
    public void inputAndOutput() throws IOException {
        String commands = """
                {"op":"TAKE"}
                {"op":"ADD","id":7,"urgency":3,"work":2}
                {"op":"ADD","id":"7","urgency":2,"work":3}
                {"op":"TAKE"}
                {"op":"CHANGE","id":"7","urgency":4,"work":1}
                {"op":"TAKE"}
                {"op":"ADD","id":8,"urgency":1,"work":1}
                """;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (BufferedReader reader = new BufferedReader(new StringReader(commands));
             PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            Main.run(reader, out);
        }
        assertEquals(List.of("null", "7", "\"7\""), bytes.toString(StandardCharsets.UTF_8).lines().toList());
    }
}
