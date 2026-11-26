package queue;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public class Benchmark {
    private record Input(String[] ids, int[] urgency, int[] work, int[] changed) {
        Input(int n) {
            this(new String[n], new int[n], new int[n], new int[n]);
            Random random = new Random(42);
            for (int i = 0; i < n; i++) {
                ids[i] = "J" + i;
                urgency[i] = random.nextInt(100);
                work[i] = random.nextInt(100) + 1;
                changed[i] = random.nextInt(n);
            }
        }
    }

    private static long timeHeap(Input d, String[] answers) {
        long start = System.nanoTime();
        JobQueue queue = new JobQueue();
        for (int i = 0; i < answers.length; i++) {
            queue.add(d.ids[i], d.urgency[i], d.work[i]);
        }
        for (int i = 0; i < answers.length; i++) {
            queue.change(d.ids[d.changed[i]], d.urgency[i], d.work[i]);
        }
        for (int i = 0; i < answers.length; i++) {
            answers[i] = queue.take();
        }
        return System.nanoTime() - start;
    }

    private static long timeLinear(Input d, String[] answers) {
        long start = System.nanoTime();
        LinearJobQueue queue = new LinearJobQueue();
        for (int i = 0; i < answers.length; i++) {
            queue.add(d.ids[i], d.urgency[i], d.work[i]);
        }
        for (int i = 0; i < answers.length; i++) {
            queue.change(d.ids[d.changed[i]], d.urgency[i], d.work[i]);
        }
        for (int i = 0; i < answers.length; i++) {
            answers[i] = queue.take();
        }
        return System.nanoTime() - start;
    }

    public static void main(String[] args) {
        System.out.println("n,heap_ms,linear_ms");
        for (int n : new int[]{500, 1000, 2000, 4000, 8000}) {
            Input data = new Input(n);
            String[] heap = new String[n];
            String[] linear = new String[n];
            long[] h = new long[5];
            long[] l = new long[5];
            timeHeap(data, heap);
            timeLinear(data, linear);
            for (int i = 0; i < h.length; i++) {
                h[i] = timeHeap(data, heap);
                l[i] = timeLinear(data, linear);
                if (!Arrays.equals(heap, linear)) {
                    throw new AssertionError("Ответы отличаются при n = " + n);
                }
            }
            Arrays.sort(h);
            Arrays.sort(l);
            System.out.printf(Locale.ROOT, "%d,%.3f,%.3f%n", n, h[2] / 1e6, l[2] / 1e6);
        }
    }
}
