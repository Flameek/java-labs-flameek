package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Подготовительное упражнение и обработка частей набора данных для ИСИИ. */
public final class BatchDemo {
    private BatchDemo() {}

    public record Summary(double sum, double mean) {}

    public static List<Integer> preparation() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Integer>> tasks = List.of(() -> 10, () -> 20, () -> 30);
            List<Future<Integer>> futures = new ArrayList<>(tasks.size());
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<Integer> values = new ArrayList<>(tasks.size());
            for (Future<Integer> future : futures) {
                values.add(future.get());
            }
            return values;
        } finally {
            executor.shutdown();
        }
    }

    public static Summary summarize(double[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("Empty dataset part");
        }
        double sum = 0;
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Non-finite dataset value");
            }
            sum += value;
        }
        if (!Double.isFinite(sum)) {
            throw new IllegalArgumentException("Non-finite sum");
        }
        return new Summary(sum, sum / values.length);
    }

    public static List<TaskResult<Summary>> processParts(List<double[]> parts)
            throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            return new BatchProcessor<double[], Summary>()
                    .processConcurrently(parts, BatchDemo::summarize, executor);
        } finally {
            executor.shutdown();
        }
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println(preparation());
        var parts = List.of(new double[]{2, 4}, new double[]{}, new double[]{-3, 0, 9});
        for (TaskResult<Summary> result : processParts(parts)) {
            System.out.println(result.index() + " -> "
                    + (result.isSuccess() ? result.value() : result.error().getMessage()));
        }
    }
}
