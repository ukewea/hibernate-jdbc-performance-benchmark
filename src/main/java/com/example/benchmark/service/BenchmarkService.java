package com.example.benchmark.service;

import com.example.benchmark.entity.SourceData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BenchmarkService {

    @Autowired
    private HibernateDataService hibernateDataService;

    @Autowired
    private JdbcDataService jdbcDataService;

    public void runBenchmark() {
        System.out.println("=== Data Copy Benchmark: Hibernate vs JdbcTemplate ===\n");

        // Test Hibernate approach
        runHibernateBenchmark();

        // Test JdbcTemplate approach
        runJdbcBenchmark();
    }

    private void runHibernateBenchmark() {
        System.out.println("--- Hibernate Approach ---");

        // Test batch operations
        System.out.println("Testing Hibernate batch operations (batch_size=1000):");
        hibernateDataService.clearTargetData();

        long startTime = System.currentTimeMillis();
        List<SourceData> sourceData = hibernateDataService.getAllSourceData();
        long readTime = System.currentTimeMillis() - startTime;

        startTime = System.currentTimeMillis();
        hibernateDataService.copyDataWithBatch(sourceData);
        long batchWriteTime = System.currentTimeMillis() - startTime;

        Long count = hibernateDataService.countTargetRecords();

        System.out.println("  Read " + sourceData.size() + " records in: " + readTime + " ms");
        System.out.println("  Batch write time: " + batchWriteTime + " ms");
        System.out.println("  Total records copied: " + count);
        System.out.println("  Total time: " + (readTime + batchWriteTime) + " ms");
        System.out.println("  Throughput: " + (count * 1000 / batchWriteTime) + " records/second\n");

        // Test one-by-one operations
        System.out.println("Testing Hibernate one-by-one operations:");
        hibernateDataService.clearTargetData();

        startTime = System.currentTimeMillis();
        sourceData = hibernateDataService.getAllSourceData();
        readTime = System.currentTimeMillis() - startTime;

        startTime = System.currentTimeMillis();
        hibernateDataService.copyDataOneByOne(sourceData);
        long oneByOneWriteTime = System.currentTimeMillis() - startTime;

        count = hibernateDataService.countTargetRecords();

        System.out.println("  Read " + sourceData.size() + " records in: " + readTime + " ms");
        System.out.println("  One-by-one write time: " + oneByOneWriteTime + " ms");
        System.out.println("  Total records copied: " + count);
        System.out.println("  Total time: " + (readTime + oneByOneWriteTime) + " ms\n");
    }

    private void runJdbcBenchmark() {
        System.out.println("--- JdbcTemplate Approach ---");

        // Test batch operations
        System.out.println("Testing JdbcTemplate batch operations (batch_size=1000):");
        jdbcDataService.clearTargetData();

        long startTime = System.currentTimeMillis();
        List<Map<String, Object>> sourceData = jdbcDataService.getAllSourceData();
        long readTime = System.currentTimeMillis() - startTime;

        startTime = System.currentTimeMillis();
        jdbcDataService.copyDataWithBatch(sourceData);
        long batchWriteTime = System.currentTimeMillis() - startTime;

        Long count = jdbcDataService.countTargetRecords();

        System.out.println("  Read " + sourceData.size() + " records in: " + readTime + " ms");
        System.out.println("  Batch write time: " + batchWriteTime + " ms");
        System.out.println("  Total records copied: " + count);
        System.out.println("  Total time: " + (readTime + batchWriteTime) + " ms");
        System.out.println("  Throughput: " + (count * 1000 / batchWriteTime) + " records/second\n");

        // Test one-by-one operations
        System.out.println("Testing JdbcTemplate one-by-one operations:");
        jdbcDataService.clearTargetData();

        startTime = System.currentTimeMillis();
        sourceData = jdbcDataService.getAllSourceData();
        readTime = System.currentTimeMillis() - startTime;

        startTime = System.currentTimeMillis();
        jdbcDataService.copyDataOneByOne(sourceData);
        long oneByOneWriteTime = System.currentTimeMillis() - startTime;

        count = jdbcDataService.countTargetRecords();

        System.out.println("  Read " + sourceData.size() + " records in: " + readTime + " ms");
        System.out.println("  One-by-one write time: " + oneByOneWriteTime + " ms");
        System.out.println("  Total records copied: " + count);
        System.out.println("  Total time: " + (readTime + oneByOneWriteTime) + " ms\n");

        System.out.println("=== Benchmark Complete ===");
    }
}