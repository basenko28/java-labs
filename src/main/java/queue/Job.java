package queue;

import java.util.Comparator;

public record Job(String id, long urgency, long work, long arrival) {
    public static final Comparator<Job> ORDER =
            Comparator.comparingLong(Job::urgency).reversed()
                    .thenComparingLong(Job::work)
                    .thenComparingLong(Job::arrival);

    public Job changed(long urgency, long work) {
        return new Job(id, urgency, work, arrival);
    }
}
