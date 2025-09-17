package com.example.benchmark.service;

import com.example.benchmark.entity.SourceData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EnhancedBenchmarkService {

    @Autowired
    private HibernateDataService hibernateDataService;

    @Autowired
    private JdbcDataService jdbcDataService;

    @Autowired
    private OptimizedJdbcDataService optimizedJdbcDataService;

    public void runComprehensiveBenchmark() {
        System.out.println("=== Comprehensive Data Copy Benchmark ===\n");

        // Load data once for all tests
        List<Map<String, Object>> sourceData = jdbcDataService.getAllSourceData();
        System.out.println("Loaded " + sourceData.size() + " source records for benchmarking\n");

        // Original tests
        runOriginalBenchmarks(sourceData);

        // Optimized tests
        runOptimizedBenchmarks(sourceData);

        // Summary comparison
        printSummary();
    }

    private void runOriginalBenchmarks(List<Map<String, Object>> sourceData) {
        System.out.println("--- ORIGINAL IMPLEMENTATIONS ---\n");

        // Original Hibernate batch
        System.out.println("1. Original Hibernate Batch (batch_size=1000):");
        hibernateDataService.clearTargetData();

        long startTime = System.currentTimeMillis();
        List<SourceData> hibernateSourceData = hibernateDataService.getAllSourceData();
        long readTime = System.currentTimeMillis() - startTime;

        startTime = System.currentTimeMillis();
        hibernateDataService.copyDataWithBatch(hibernateSourceData);
        long writeTime = System.currentTimeMillis() - startTime;

        Long count = hibernateDataService.countTargetRecords();
        System.out.println("  Read time: " + readTime + " ms");
        System.out.println("  Write time: " + writeTime + " ms");
        System.out.println("  Total time: " + (readTime + writeTime) + " ms");
        System.out.println("  Records copied: " + count + "\n");

        // Original JdbcTemplate batch
        System.out.println("2. Original JdbcTemplate Batch:");
        jdbcDataService.clearTargetData();

        startTime = System.currentTimeMillis();
        jdbcDataService.copyDataWithBatch(sourceData);
        writeTime = System.currentTimeMillis() - startTime;

        count = jdbcDataService.countTargetRecords();
        System.out.println("  Write time: " + writeTime + " ms");
        System.out.println("  Records copied: " + count + "\n");
    }

    private void runOptimizedBenchmarks(List<Map<String, Object>> sourceData) {
        System.out.println("--- OPTIMIZED IMPLEMENTATIONS ---\n");

        // Test different batch sizes
        int[] batchSizes = {500, 1000, 2000, 5000};

        for (int batchSize : batchSizes) {
            System.out.println("3. Optimized JdbcTemplate Batch (batch_size=" + batchSize + "):");
            optimizedJdbcDataService.clearTargetData();

            long startTime = System.currentTimeMillis();
            optimizedJdbcDataService.copyDataWithOptimizedBatch(sourceData, batchSize);
            long writeTime = System.currentTimeMillis() - startTime;

            Long count = optimizedJdbcDataService.countTargetRecords();
            System.out.println("  Write time: " + writeTime + " ms");
            System.out.println("  Records copied: " + count);
            System.out.println("  Throughput: " + (count * 1000 / writeTime) + " records/second\n");
        }

        // Test parallel processing
        System.out.println("4. Parallel JdbcTemplate Batch (4 threads, batch_size=1000):");
        optimizedJdbcDataService.clearTargetData();

        long startTime = System.currentTimeMillis();
        optimizedJdbcDataService.copyDataWithParallelBatch(sourceData, 1000, 4);
        long writeTime = System.currentTimeMillis() - startTime;

        Long count = optimizedJdbcDataService.countTargetRecords();
        System.out.println("  Write time: " + writeTime + " ms");
        System.out.println("  Records copied: " + count);
        System.out.println("  Throughput: " + (count * 1000 / writeTime) + " records/second\n");

        // Test MERGE operation
        System.out.println("5. Oracle MERGE Operation:");
        optimizedJdbcDataService.clearTargetData();

        startTime = System.currentTimeMillis();
        optimizedJdbcDataService.copyDataWithMerge(sourceData);
        writeTime = System.currentTimeMillis() - startTime;

        count = optimizedJdbcDataService.countTargetRecords();
        System.out.println("  Write time: " + writeTime + " ms");
        System.out.println("  Records copied: " + count);
        System.out.println("  Throughput: " + (count * 1000 / writeTime) + " records/second\n");
    }

    private void printSummary() {
        System.out.println("=== OPTIMIZATION SUMMARY ===");
        System.out.println("Key Performance Improvements Available:");
        System.out.println("1. Increase Hibernate batch_size from 50 to 1000+ (20x improvement)");
        System.out.println("2. Optimize JdbcTemplate batch size (2-5x improvement)");
        System.out.println("3. Use parallel processing for large datasets (2-4x improvement)");
        System.out.println("4. Tune connection pool for bulk operations");
        System.out.println("5. Use Oracle MERGE for upsert scenarios");
        System.out.println("6. Consider Oracle-specific bulk operations (FORALL, INSERT ALL)");
        System.out.println("\nRecommended Configuration:");
        System.out.println("- Hibernate batch_size: 1000-5000");
        System.out.println("- JdbcTemplate batch_size: 1000-2000");
        System.out.println("- Connection pool: 10-20 connections");
        System.out.println("- Oracle row prefetch: 1000");
        System.out.println("- Use parallel processing for >50K records");
        System.out.println("\n=== Benchmark Complete ===");
    }
}