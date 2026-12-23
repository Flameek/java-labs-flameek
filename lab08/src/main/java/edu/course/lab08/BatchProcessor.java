package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Выполняет независимые задачи и сохраняет порядок входа в результатах. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        int index = 0;
        for (T input : inputs) {
            results.add(runTask(index++, input, function));
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        List<Future<TaskResult<R>>> futures = new ArrayList<>(inputs.size());
        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        try {
            int index = 0;
            for (T input : inputs) {
                int position = index++;
                Callable<TaskResult<R>> task = () -> runTask(position, input, function);
                futures.add(executor.submit(task));
            }

            for (Future<TaskResult<R>> future : futures) {
                results.add(future.get());
            }
            return results;
        } catch (ExecutionException exception) {
            // Обычные исключения задачи уже упакованы в TaskResult.
            if (exception.getCause() instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("Unexpected task failure", exception.getCause());
        } finally {
            if (results.size() != inputs.size()) {
                for (Future<TaskResult<R>> future : futures) {
                    if (!future.isDone()) {
                        future.cancel(true);
                    }
                }
            }
        }
    }

    private TaskResult<R> runTask(int index, T input, TaskFunction<T, R> function) {
        try {
            return TaskResult.success(index, function.apply(input));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return TaskResult.failure(index, exception);
        } catch (Exception exception) {
            return TaskResult.failure(index, exception);
        }
    }
}
