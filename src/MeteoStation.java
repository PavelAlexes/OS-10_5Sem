import java.util.*;
import java.util.concurrent.*;

public class MeteoStation {

    static final List<Double> temprega = List.of(100.0, -40.0, 0.0);

    public static void main(String[] args) {

        ExecutorService executor = Executors.newFixedThreadPool(3);
        long startTime = System.currentTimeMillis();

        try {
            // Отправляем задачи и собираем Future
            List<Future<ConvertResult>> futures = new ArrayList<>();

            for (Double ourTemprega : temprega) {
                Future<ConvertResult> future = executor.submit(new ConvertTask(ourTemprega));
                futures.add(future);
            }

            // Собираем результаты
            List<ConvertResult> results = new ArrayList<>();
            for (Future<ConvertResult> future : futures) {
                try {
                    ConvertResult result = future.get(); // Блокируется до получения результата
                    results.add(result);
                    System.out.println("Получен результат: " + result);
                } catch (ExecutionException e) {
                    System.err.println("Ошибка при конвертации: " + e.getCause().getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Прервано ожидание результата");
                }
            }

            long endTime = System.currentTimeMillis();

            System.out.println("\nВремя выполнения: " + (endTime - startTime) + " мс");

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
    static class ConvertResult {
        final Double tempregaName;

        ConvertResult(Double tempregaName) {
            this.tempregaName = tempregaName;
        }

        @Override
        public String toString() {
            return String.valueOf(tempregaName) ;
        }
    }


    // Callable вместо Runnable - может вернуть результат и выбросить исключение
    static class ConvertTask implements Callable<ConvertResult> {
        private final Double ourTemprega;

        public ConvertTask(Double ourTemprega) {
            this.ourTemprega = ourTemprega;
        }

        @Override
        public ConvertResult call() throws Exception {
            String threadName = Thread.currentThread().getName();
            System.out.println(threadName + " начал конвертацию");


            Thread.sleep(500);


            Double tempregaName = ourTemprega * 9 / 5 + 32;
            System.out.println(threadName + " завершил конвертацию: " + tempregaName);

            return new ConvertResult(tempregaName);
        }
    }
}
