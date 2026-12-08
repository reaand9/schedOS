package CPUScheduling.SJF;

/* -- Assigned member: Taguinod, Hazmene -- */ 

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main_SJF {

    public static class Process {
        public final String pid;
        public final int arrivalTime;
        public final int burstTime;

        public int startTime;
        public int completionTime;
        public int turnaroundTime;
        public int waitingTime;
        public int responseTime;

        public Process(String pid, int arrivalTime, int burstTime) {
            this.pid = pid;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
        }

        private double avgResponseTime;

        public double getAvgResponseTime() {
            return avgResponseTime;
        }
    }

    public static class GanttBlock {
        public final String pid; // "IDLE" when CPU waits for next arrival
        public final int startTime;
        public final int endTime;

        public GanttBlock(String pid, int startTime, int endTime) {
            this.pid = pid;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }

    private final List<Process> processes = new ArrayList<>();
    private final List<Process> executionOrder = new ArrayList<>();
    private final List<GanttBlock> ganttChart = new ArrayList<>();

    private double avgWaitingTime;
    private double avgTurnaroundTime;
    private double avgResponseTime;
    private int totalTime;

    public Main_SJF(List<Process> inputProcesses) {
        for (int i = 0; i < inputProcesses.size(); i++) {
            Process p = inputProcesses.get(i);
            String label = (p.pid == null || p.pid.trim().isEmpty()) ? ("P" + (i + 1)) : p.pid.trim();
            this.processes.add(new Process(label, p.arrivalTime, p.burstTime));
        }
    }

    public void computeSJF() {
        executionOrder.clear();
        ganttChart.clear();
        avgWaitingTime = 0.0;
        avgTurnaroundTime = 0.0;
        totalTime = 0;
        avgResponseTime = 0.0;
        int totalRt = 0;

        if (processes.isEmpty()) {
            return;
        }

        List<Process> remaining = new ArrayList<>(processes);
        int currentTime = 0;
        int totalWait = 0;
        int totalTat = 0;

        while (!remaining.isEmpty()) {
            List<Process> available = new ArrayList<>();
            for (Process p : remaining) {
                if (p.arrivalTime <= currentTime) {
                    available.add(p);
                }
            }

            if (available.isEmpty()) {
                int nextArrival = remaining.stream()
                        .mapToInt(p -> p.arrivalTime)
                        .min()
                        .orElse(currentTime);

                if (nextArrival > currentTime) {
                    ganttChart.add(new GanttBlock("IDLE", currentTime, nextArrival));
                    currentTime = nextArrival;
                }
                continue;
            }

            available.sort(Comparator
                    .comparingInt((Process p) -> p.burstTime)
                    .thenComparingInt(p -> p.arrivalTime)
                    .thenComparingInt(processes::indexOf));

            Process chosen = available.get(0);
            remaining.remove(chosen);

            chosen.startTime = currentTime;
            chosen.completionTime = chosen.startTime + chosen.burstTime;
            chosen.turnaroundTime = chosen.completionTime - chosen.arrivalTime;
            chosen.waitingTime = chosen.turnaroundTime - chosen.burstTime;

            currentTime = chosen.completionTime;
            totalWait += chosen.waitingTime;
            totalTat += chosen.turnaroundTime;

            executionOrder.add(chosen);
            ganttChart.add(new GanttBlock(chosen.pid, chosen.startTime, chosen.completionTime));

            chosen.responseTime = chosen.startTime - chosen.arrivalTime;
            totalRt += chosen.responseTime;
        }

        totalTime = currentTime;
        avgWaitingTime = (double) totalWait / processes.size();
        avgResponseTime = (double) totalRt / processes.size();
        avgTurnaroundTime = (double) totalTat / processes.size();
    }

    public List<Process> getProcesses() {
        return processes;
    }

    public List<Process> getExecutionOrder() {
        return executionOrder;
    }

    public List<GanttBlock> getGanttChart() {
        return ganttChart;
    }

    public double getAvgWaitingTime() {
        return avgWaitingTime;
    }

    public double getAvgTurnaroundTime() {
        return avgTurnaroundTime;
    }

    public double getAvgResponseTime() {
        return avgResponseTime;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public static void main(String[] args) {
        List<Process> sample = List.of(
                new Process("P1", 0, 6),
                new Process("P2", 2, 4),
                new Process("P3", 4, 2),
                new Process("P4", 5, 3)
        );

        Main_SJF sjf = new Main_SJF(sample);
        sjf.computeSJF();

        System.out.println("Execution Order:");
        for (Process p : sjf.getExecutionOrder()) {
            System.out.printf("%s | AT=%d BT=%d ST=%d CT=%d TAT=%d WT=%d RT=%d%n",
                    p.pid, p.arrivalTime, p.burstTime, p.startTime,
                    p.completionTime, p.turnaroundTime, p.waitingTime, p.responseTime);
        }
        System.out.printf("Avg Waiting Time: %.2f%n", sjf.getAvgWaitingTime());
        System.out.printf("Avg Turnaround Time: %.2f%n", sjf.getAvgTurnaroundTime());
        System.out.printf("Avg Response Time: %.2f%n", sjf.getAvgResponseTime());
    }
}