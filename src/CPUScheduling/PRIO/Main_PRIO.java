package CPUScheduling.PRIO;

/* -- Assigned member: Taguinod, Hazmene -- */

import java.util.*;

public class Main_PRIO {

    // Call this from your GUI button listener, passing the checkbox value
    public static ScheduleResult runPriorityScheduling(List<ProcessItem> inputProcesses, boolean preemptive) {
        List<ProcessItem> remaining = new ArrayList<>();
        for (ProcessItem p : inputProcesses) {
            remaining.add(p.copy());
        }

        int currentTime = 0;
        int completed = 0;
        int n = remaining.size();
        ProcessItem current = null;
        List<String> ganttOrder = new ArrayList<>();

        while (completed < n) {
            // Find all processes that have arrived by currentTime and still have remaining burst
            ProcessItem bestAvailable = null;
            for (ProcessItem p : remaining) {
                if (p.remainingBurst > 0 && p.arrivalTime <= currentTime) {
                    if (bestAvailable == null || hasHigherPriority(p, bestAvailable)) {
                        bestAvailable = p;
                    }
                }
            }

            if (bestAvailable == null) {
                current = null;
                ganttOrder.add("IDLE");
                currentTime++;
                continue;
            }

            // Non-preemptive: keep running `current` until it finishes
            // Preemptive: switch whenever `bestAvailable` has strictly higher priority than `current`
            if (!preemptive && current != null && current.remainingBurst > 0) {
                // continue with `current`
            } else {
                current = bestAvailable;
            }

            if (current.startTime == -1) {
                current.startTime = currentTime;
                current.responseTime = currentTime - current.arrivalTime;
            }

            // Record execution step (1 unit)
            ganttOrder.add(current.pid);
            current.remainingBurst--;
            currentTime++;

            if (current.remainingBurst == 0) {
                current.completionTime = currentTime;
                current.turnaroundTime = current.completionTime - current.arrivalTime;
                current.waitingTime = current.turnaroundTime - current.burstTime;
                completed++;
                current = null;
            }
        }

        return new ScheduleResult(remaining, ganttOrder);
    }

    // Adjust comparison if higher number = higher priority in your simulator
    private static boolean hasHigherPriority(ProcessItem candidate, ProcessItem currentBest) {
        if (candidate.priority != currentBest.priority) {
            return candidate.priority < currentBest.priority;
        }
        if (candidate.arrivalTime != currentBest.arrivalTime) {
            return candidate.arrivalTime < currentBest.arrivalTime;
        }
        return candidate.pid.compareTo(currentBest.pid) < 0;
    }

    // Replace or adapt with your existing Process / Result classes
    public static class ProcessItem {
        public String pid;
        public int arrivalTime;
        public int burstTime;
        public int priority;
        public int remainingBurst;
        public int startTime = -1;
        public int completionTime;
        public int turnaroundTime;
        public int waitingTime;
        public int responseTime;

        public ProcessItem(String pid, int arrivalTime, int burstTime, int priority) {
            this.pid = pid;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.priority = priority;
            this.remainingBurst = burstTime;
        }

        public ProcessItem copy() {
            return new ProcessItem(pid, arrivalTime, burstTime, priority);
        }
    }

    public static class ScheduleResult {
        public final List<ProcessItem> processes;
        public final List<String> ganttOrder;

        public ScheduleResult(List<ProcessItem> processes, List<String> ganttOrder) {
            this.processes = processes;
            this.ganttOrder = ganttOrder;
        }
    }
}