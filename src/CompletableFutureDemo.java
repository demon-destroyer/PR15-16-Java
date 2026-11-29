import java.util.List;
import java.util.concurrent.*;

public class CompletableFutureDemo {

    public static void run() {
        System.out.println("\n=== 3. CompletableFuture: послідовна та паралельна композиція ===");
        ExecutorService pool = Executors.newFixedThreadPool(4);

        // Послідовний ланцюжок: отримання ID -> завантаження профілю
        CompletableFuture<String> userFuture = CompletableFuture
                .supplyAsync(() -> {
                    sleep(100);
                    return "User#42";
                }, pool)
                .thenApply(user -> user + " (Active)");

        // Паралельна задача: отримання балансу
        CompletableFuture<Double> balanceFuture = CompletableFuture.supplyAsync(() -> {
            sleep(150);
            return 1250.50;
        }, pool);

        // thenCombine об'єднує результати двох незалежних задач
        CompletableFuture<String> summaryFuture = userFuture.thenCombine(
                balanceFuture,
                (user, balance) -> user + " | Баланс: $" + balance
        );
        System.out.println("thenCombine -> " + summaryFuture.join());

        // allOf чекає завершення групи паралельних задач
        List<CompletableFuture<String>> batch = List.of(
                CompletableFuture.supplyAsync(() -> { sleep(80); return "Service-A OK"; }, pool),
                CompletableFuture.supplyAsync(() -> { sleep(120); return "Service-B OK"; }, pool),
                CompletableFuture.supplyAsync(() -> { sleep(60); return "Service-C OK"; }, pool)
        );
        CompletableFuture.allOf(batch.toArray(new CompletableFuture[0])).join();
        List<String> batchResults = batch.stream().map(CompletableFuture::join).toList();
        System.out.println("allOf -> " + batchResults);

        System.out.println("\n=== 4. Таймаути, винятки та альтернативні шляхи ===");

        // Альтернативний шлях при перевищенні таймауту (completeOnTimeout)
        String timeoutResult = CompletableFuture.supplyAsync(() -> {
                    sleep(500);
                    return "Повна відповідь сервера";
                }, pool)
                .completeOnTimeout("Кешовані дані (fallback через таймаут)", 150, TimeUnit.MILLISECONDS)
                .join();
        System.out.println("Таймаут (fallback) -> " + timeoutResult);

        // Обробка винятку з переходом на резервний сценарій (exceptionally)
        String errorRecovery = CompletableFuture.<String>supplyAsync(() -> {
                    if (true) throw new IllegalStateException("Збій зовнішнього API");
                    return "Дані API";
                }, pool)
                .exceptionally(ex -> "Резервне значення після помилки: " + ex.getCause().getMessage())
                .join();
        System.out.println("Обробка винятку -> " + errorRecovery);

        // Жорсткий таймаут (orTimeout) + перехоплення через handle
        String strictTimeout = CompletableFuture.supplyAsync(() -> {
                    sleep(400);
                    return "OK";
                }, pool)
                .orTimeout(100, TimeUnit.MILLISECONDS)
                .handle((res, ex) -> ex != null ? "Перехоплено TimeoutException -> дефолтний результат" : res)
                .join();
        System.out.println("orTimeout + handle -> " + strictTimeout);

        pool.shutdown();
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
