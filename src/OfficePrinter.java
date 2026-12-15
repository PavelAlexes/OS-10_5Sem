import java.util.*;
import java.util.concurrent.*;

public class OfficePrinter {

    static final Map<String, Integer> printers = new LinkedHashMap<>();

    static {
        printers.put("FastPrinter", 1000);
        printers.put("MediumPrinter", 2000);
        printers.put("SlowlyPrinter", 3000);
    }

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        long startTime = System.currentTimeMillis();

        try {
            // Отправляем задачи и собираем Future
            List<Future<PrinterResult>> futures = new ArrayList<>();

            for (String ourPrinter : printers.keySet()) {
                Future<PrinterResult> future = executor.submit(new PrinterTask(ourPrinter));
                futures.add(future);
            }

            // Собираем результаты
            List<PrinterResult> results = new ArrayList<>();
            for (Future<PrinterResult> future : futures) {
                try {
                    PrinterResult result = future.get(); // Блокируется до получения результата
                    results.add(result);
                } catch (ExecutionException e) {
                    System.err.println("Ошибка при печати: " + e.getCause().getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Прервано ожидание результата");
                }
            }

            long endTime = System.currentTimeMillis();

            System.out.println("\nУСПЕШНАЯ ПЕЧАТЬ: ");
            results.forEach(r -> System.out.println("  - " + r.printerName));
            System.out.println("\nВРЕМЯ ВЫПОЛНЕНИЯ: " + (endTime - startTime) + " мс");
            System.out.println("\n================МОЖНО ЗАБИРАТЬ БУМАГИ================");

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
    static class PrinterResult {
        final String printerName;

        PrinterResult(String printerName) {
            this.printerName = printerName;
        }

        @Override
        public String toString() {
            return printerName;
        }
    }


    // Callable вместо Runnable - может вернуть результат и выбросить исключение
    static class PrinterTask implements Callable<PrinterResult> {
        private final String ourPrinter;

        public PrinterTask(String ourPrinter) {
            this.ourPrinter = ourPrinter;
        }

        @Override
        public PrinterResult call() throws Exception {
            String threadName = Thread.currentThread().getName();
            System.out.println(threadName + " ----НАЧАЛ ПЕЧАТЬ----: " + ourPrinter);


            Thread.sleep(printers.get(ourPrinter));

            System.out.println(threadName + " --ЗАКОНЧИЛ ПЕЧАТЬ--: " + ourPrinter);

            return new PrinterResult(ourPrinter);
        }
    }
}
