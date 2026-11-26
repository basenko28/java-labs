package queue;

public class JobQueue {
    private final BinaryHeap<Job, String> heap = new BinaryHeap<>(Job.ORDER, Job::id);
    private long nextArrival;

    public void add(String id, long urgency, long work) {
        heap.push(new Job(id, urgency, work, nextArrival++));
    }

    public void change(String id, long urgency, long work) {
        Job old = heap.find(id);
        if (old != null) {
            heap.update(old.changed(urgency, work));
        }
    }

    public String take() {
        Job best = heap.pop();
        return best == null ? null : best.id();
    }
}
