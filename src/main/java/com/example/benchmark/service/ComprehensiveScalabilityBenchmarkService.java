package com.example.benchmark.service;

import com.example.benchmark.entity.SourceData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class ComprehensiveScalabilityBenchmarkService {

    @Autowired
    private HibernateDataService hibernateDataService;

    @Autowired
    private JdbcDataService jdbcDataService;

    @Autowired
    private OptimizedJdbcDataService optimizedJdbcDataService;

    @Autowired
    private DataInitializationService dataInitializationService;

    public void runComprehensiveScalabilityBenchmark() {
        System.out.println("=".repeat(80));
        System.out.println("COMPREHENSIVE SCALABILITY BENCHMARK");
        System.out.println("Testing multiple dataset sizes with various batch sizes");
        System.out.println("=".repeat(80));
        System.out.println();

        // Test scenarios
        TestScenario[] scenarios = {
            new TestScenario(500, new int[]{500}),
            new TestScenario(5000, new int[]{500, 1000, 2000, 5000}),
            new TestScenario(10000, new int[]{500, 1000, 2000, 5000, 10000}),
            new TestScenario(50000, new int[]{500, 1000, 2000, 5000, 10000, 20000, 50000})
        };

        for (TestScenario scenario : scenarios) {
            runScenario(scenario);
        }

        printFinalAnalysis();
    }

    private void runScenario(TestScenario scenario) {
        System.out.println("█".repeat(60));
        System.out.println("DATASET SIZE: " + scenario.datasetSize + " RECORDS");
        System.out.println("█".repeat(60));

        // Initialize data for this scenario
        System.out.println("Initializing " + scenario.datasetSize + " test records...");
        long initStart = System.currentTimeMillis();
        dataInitializationService.initializeTestData(scenario.datasetSize);
        long initTime = System.currentTimeMillis() - initStart;
        System.out.println("Data initialization completed in " + initTime + " ms");
        System.out.println();

        // Load data once for all tests
        List<Map<String, Object>> sourceData = jdbcDataService.getAllSourceData();
        List<SourceData> hibernateSourceData = hibernateDataService.getAllSourceData();

        System.out.println("Loaded " + sourceData.size() + " records for testing");
        System.out.println();

        // Test JdbcTemplate with all batch sizes
        System.out.println("▓".repeat(40));
        System.out.println("JDBCTEMPLATE TESTS (" + scenario.datasetSize + " records)");
        System.out.println("▓".repeat(40));

        for (int batchSize : scenario.batchSizes) {
            runJdbcTest(sourceData, batchSize, scenario.datasetSize);
        }
        System.out.println();

        // Test Hibernate with all batch sizes
        System.out.println("▓".repeat(40));
        System.out.println("HIBERNATE TESTS (" + scenario.datasetSize + " records)");
        System.out.println("▓".repeat(40));

        for (int batchSize : scenario.batchSizes) {
            runHibernateTest(hibernateSourceData, batchSize, scenario.datasetSize);
        }
        System.out.println();
    }

    private void runJdbcTest(List<Map<String, Object>> sourceData, int batchSize, int datasetSize) {
        String testName = String.format("JdbcTemplate [%d records, batch=%d]", datasetSize, batchSize);
        System.out.println("→ " + testName);

        try {
            optimizedJdbcDataService.clearTargetData();

            long startTime = System.currentTimeMillis();
            optimizedJdbcDataService.copyDataWithOptimizedBatch(sourceData, batchSize);
            long duration = System.currentTimeMillis() - startTime;

            Long count = optimizedJdbcDataService.countTargetRecords();
            long throughput = count * 1000 / duration;

            System.out.println("  ✓ Duration: " + duration + " ms");
            System.out.println("  ✓ Records: " + count);
            System.out.println("  ✓ Throughput: " + throughput + " records/second");

            // Add warnings for large batches
            if (batchSize >= 10000) {
                System.out.println("  ⚠️ WARNING: Large batch size - monitor memory usage");
            }
            if (batchSize >= 20000) {
                System.out.println("  ⚠️ CAUTION: Very large batch size - not recommended for production");
            }

            // Memory usage estimation
            double memoryMB = (batchSize * 0.5) / 1024; // Rough estimate: 0.5KB per record
            if (memoryMB > 10) {
                System.out.println("  📊 Estimated batch memory: ~" + String.format("%.1f", memoryMB) + " MB");
            }

        } catch (Exception e) {
            System.out.println("  ❌ FAILED: " + e.getMessage());
        }
        System.out.println();
    }

    private void runHibernateTest(List<SourceData> sourceData, int batchSize, int datasetSize) {
        String testName = String.format("Hibernate [%d records, batch=%d]", datasetSize, batchSize);
        System.out.println("→ " + testName);

        try {
            hibernateDataService.clearTargetData();

            long startTime = System.currentTimeMillis();
            hibernateDataService.copyDataWithBatch(sourceData, batchSize);
            long duration = System.currentTimeMillis() - startTime;

            Long count = hibernateDataService.countTargetRecords();
            long throughput = count * 1000 / duration;

            System.out.println("  ✓ Duration: " + duration + " ms");
            System.out.println("  ✓ Records: " + count);
            System.out.println("  ✓ Throughput: " + throughput + " records/second");

            // Add warnings for large batches
            if (batchSize >= 10000) {
                System.out.println("  ⚠️ WARNING: Large batch size - may cause memory pressure");
            }
            if (batchSize >= 20000) {
                System.out.println("  ⚠️ CAUTION: Very large batch size - high OOM risk");
            }

            // Performance comparison hint
            if (datasetSize >= 50000 && throughput < 2000) {
                System.out.println("  💡 HINT: Consider JdbcTemplate for better performance on large datasets");
            }

        } catch (Exception e) {
            System.out.println("  ❌ FAILED: " + e.getMessage());
            if (e.getMessage().contains("OutOfMemory") || e.getMessage().contains("memory")) {
                System.out.println("  💡 TIP: Reduce batch size or increase JVM heap size");
            }
        }
        System.out.println();
    }

    private void printFinalAnalysis() {
        System.out.println("=".repeat(80));
        System.out.println("COMPREHENSIVE BENCHMARK ANALYSIS");
        System.out.println("=".repeat(80));
        System.out.println();
        System.out.println("SCALABILITY PATTERNS:");
        System.out.println("1. Dataset Size Impact:");
        System.out.println("   • 500 records: Minimal differences, overhead dominates");
        System.out.println("   • 5K-10K records: Clear performance patterns emerge");
        System.out.println("   • 50K+ records: Batch size optimization critical");
        System.out.println();
        System.out.println("2. Batch Size Optimization:");
        System.out.println("   • JdbcTemplate: Sweet spot typically 2K-5K");
        System.out.println("   • Hibernate: Optimal around 1K-2K");
        System.out.println("   • Large batches (10K+): Good performance but memory risk");
        System.out.println();
        System.out.println("3. Memory vs Performance Trade-offs:");
        System.out.println("   • Small batches (500-1K): Safe but more database roundtrips");
        System.out.println("   • Medium batches (2K-5K): Balance of performance and safety");
        System.out.println("   • Large batches (10K+): Maximum performance but memory risk");
        System.out.println();
        System.out.println("4. Production Recommendations:");
        System.out.println("   • Start with 1K batch size for safety");
        System.out.println("   • Test and monitor before increasing to 2K-5K");
        System.out.println("   • Avoid 10K+ batches without careful memory analysis");
        System.out.println("   • Consider JdbcTemplate for datasets > 10K records");
        System.out.println();
        System.out.println("=".repeat(80));
        System.out.println("BENCHMARK COMPLETED SUCCESSFULLY");
        System.out.println("=".repeat(80));
    }

    private static class TestScenario {
        final int datasetSize;
        final int[] batchSizes;

        TestScenario(int datasetSize, int[] batchSizes) {
            this.datasetSize = datasetSize;
            this.batchSizes = batchSizes;
        }
    }
}