package queue;

import java.util.ArrayList;

class LinearJobQueue {
    private final ArrayList<Job> jobs = new ArrayList<>();
    private long nextArrival;

    void add(String id, long urgency, long work) {
        jobs.add(new Job(id, urgency, work, nextArrival++));
    }

    void change(String id, long urgency, long work) {
        for (int i = 0; i < jobs.size(); i++) {
            Job job = jobs.get(i);
            if (job.id().equals(id)) {
                jobs.set(i, job.changed(urgency, work));
                return;
            }
        }
    }

    String take() {
        if (jobs.isEmpty()) {
            return null;
        }
        int best = 0;
        for (int i = 1; i < jobs.size(); i++) {
            if (Job.ORDER.compare(jobs.get(i), jobs.get(best)) < 0) {
                best = i;
            }
        }
        return jobs.remove(best).id();
    }
}
