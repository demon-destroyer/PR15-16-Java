import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ScalabilityBenchmark {

    public static void run() throws InterruptedException {
        System.out.println("\n=== 5. Оцінка масштабованості (FixedPool vs WorkStealingPool) ===");
        int[] taskCounts = {20, 100, 300, 600};
        int cores = Runtime.getRuntime().availableProcessors();

        System.out.printf("%-10s | %-18s | %-18s%n", "Задач", "FixedPool (ms)", "WorkStealing (ms)");
        System.out.println("-----------------------------------------------------");

        for (int count : taskCounts) {
            long fixedTime = measure(Executors.newFixedThreadPool(cores), count);
            long stealingTime = measure(Executors.newWorkStealingPool(), count);
            System.out.printf("%-10d | %-18d | %-18d%n", count, fixedTime, stealingTime);
        }
    }

    private static long measure(ExecutorService pool, int taskCount) throws InterruptedException {
        List<Callable<Long>> tasks = new ArrayList<>(taskCount);
        for (int i = 0; i < taskCount; i++) {
            tasks.add(() -> {
                // Імітація CPU-навантаження (обчислення суми)
                long sum = 0;
                for (int j = 0; j < 200_000; j++) {
                    sum += (j * 31L) % 97;
                }
                return sum;
            });
        }

        long start = System.nanoTime();
        pool.invokeAll(tasks);
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        pool.shutdown();
        return elapsedMs;
    }
}
