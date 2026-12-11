package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import com.mantodea.minecrpg.MineCrpg;

public final class NavMeshBuildStats {
    private final long startTime = System.nanoTime();

    private final ArrayList<Stage> stages = new ArrayList<>();

    private final LinkedHashMap<String, Object> buildInfo = new LinkedHashMap<>();

    private String failure;

    private boolean finished;

    private Stage currentStage;

    public void addBuildInfo(String key, Object value) {
        buildInfo.put(key, value);
    }

    public void addMetric(String key, Object value) {
        if (currentStage == null)
            throw new IllegalStateException("No active build stage");

        currentStage.metrics.put(key, value);
    }

    public <T> T measure(String name, Supplier<T> action) {
        var stage = new Stage(name);

        stages.add(stage);

        currentStage = stage;

        try {
            return action.get();
        }
        catch (RuntimeException | Error exception) {
            stage.failure = exception.getClass().getSimpleName() + ": " + exception.getMessage();
        
            failure = name + " failed: " + stage.failure;

            throw exception;
        }
        finally {
            stage.elapsedNanos = System.nanoTime() - stage.startTime;
            
            stage.memoryAfter = usedMemory();
        }
    }

    public void finish() {
        if (finished)
            return;

        finished = true;

        var totalNanos = System.nanoTime() - startTime;

        var report = new StringBuilder(2048);

        report.append("\n========== NavMesh Build Statistics ==========\n");

        for (var entry : buildInfo.entrySet())
            report.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");

        report.append('\n');

        for (var stage : stages) {
            report.append(stage.name).append('\n');

            report.append("  Time: ").append(formatTime(stage.elapsedNanos)).append('\n');
            
            report.append("  Memory Before: ").append(formatMemory(stage.memoryBefore)).append('\n');
            
            report.append("  Memory After: ").append(formatMemory(stage.memoryAfter)).append('\n');
        
            for (var entry : stage.metrics.entrySet())
                report.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append('\n');

            if (stage.failure != null)
                report.append("  Failure: ").append(stage.failure).append('\n');
        }

        report.append("\nTotal Time: ").append(formatTime(totalNanos)).append('\n');
        
        report.append("Result: ").append(failure == null ? "SUCCESS" : "FAILED").append('\n');

        if (failure != null)
            report.append("Failure: ").append(failure).append('\n');

        report.append("===============================================\n");

        MineCrpg.LOGGER.info(report.toString());
    }

    private static long usedMemory() {
        var runtime = Runtime.getRuntime();

        return runtime.totalMemory() - runtime.freeMemory();
    }

    private static String formatTime(long nanos) {
        return String.format(Locale.ROOT, "%.3f ms", nanos / 1_000_000.0);
    }

    private static String formatMemory(long bytes) {
        return String.format(Locale.ROOT, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private static final class Stage {
        private final String name;

        private final long startTime = System.nanoTime();

        private final long memoryBefore = usedMemory();

        private final Map<String, Object> metrics = new LinkedHashMap<>();

        private long elapsedNanos;

        private long memoryAfter;

        private String failure;

        private Stage(String name) {
            this.name = name;
        }
    }
}
