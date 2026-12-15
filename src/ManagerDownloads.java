import java.util.*;
import java.util.concurrent.*;

public class ManagerDownloads {

    static final Map<String, Integer> files = Map.of(
            "video.mp4", 3000,
            "file.docs", 2000,
            "picture.jpg", 1000
    );

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        long startTime = System.currentTimeMillis();

        try {
            // Отправляем задачи и собираем Future
            List<Future<DownloadResult>> futures = new ArrayList<>();

            for (String ourFile : files.keySet()) {
                Future<DownloadResult> future = executor.submit(new DownloadTask(ourFile));
                futures.add(future);
            }

            // Собираем результаты
            List<DownloadResult> results = new ArrayList<>();
            for (Future<DownloadResult> future : futures) {
                try {
                    DownloadResult result = future.get(); // Блокируется до получения результата
                    results.add(result);
                    System.out.println("Получен результат: " + result);
                } catch (ExecutionException e) {
                    System.err.println("Ошибка при загрузке: " + e.getCause().getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Прервано ожидание результата");
                }
            }

            long endTime = System.currentTimeMillis();

            System.out.println("\nЗагружено файлов: " + results.size());
            System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
            System.out.println("Успешные загрузки:");
            results.forEach(r -> System.out.println("  - " + r.fileName));

        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }
        }
    }


    // Callable вместо Runnable - может вернуть результат и выбросить исключение
    // Класс результата
    static class DownloadResult {
        final String fileName;

        DownloadResult(String fileName) {
            this.fileName = fileName;
        }

        @Override
        public String toString() {
            return fileName;
        }
    }


    // Callable вместо Runnable - может вернуть результат и выбросить исключение
    static class DownloadTask implements Callable<DownloadResult> {
        private final String ourFile;

        public DownloadTask(String ourFile) {
            this.ourFile = ourFile;
        }

        @Override
        public DownloadResult call() throws Exception {
            String threadName = Thread.currentThread().getName();
            System.out.println(threadName + " начал загрузку: " + ourFile);


            Thread.sleep(files.get(ourFile));


            String fileName = ourFile.substring(ourFile.lastIndexOf('/') + 1);

            System.out.println(threadName + " завершил загрузку: " + fileName);

            return new DownloadResult(fileName);
        }
    }
}
