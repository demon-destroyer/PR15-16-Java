import java.util.*;
import java.util.concurrent.*;

public class ExecutorAndMapDemo {

    public static void run() throws InterruptedException, ExecutionException {
        System.out.println("=== 1 & 2. ExecutorService + ConcurrentHashMap ===");
        int threads = Runtime.getRuntime().availableProcessors();
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        // Потокобезпечна мапа для підрахунку оброблених задач за категоріями
        ConcurrentHashMap<String, Integer> categoryStats = new ConcurrentHashMap<>();
        String[] categories = {"AUTH", "PAYMENT", "SEARCH", "REPORT"};

        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            int taskId = i;
            String category = categories[i % categories.length];
            tasks.add(() -> {
                Thread.sleep(50); // Імітація роботи
                // merge() виконується атомарно для конкретного ключа
                categoryStats.merge(category, 1, Integer::sum);
                return "Task-" + taskId + " [" + category + "] -> " + Thread.currentThread().getName();
            });
        }

        // invokeAll запускає всі задачі та чекає їх завершення
        List<Future<String>> futures = pool.invokeAll(tasks);
        for (Future<String> f : futures) {
            System.out.println(f.get());
        }

        System.out.println("Агрегована статистика: " + categoryStats);
        pool.shutdown();
    }
}
