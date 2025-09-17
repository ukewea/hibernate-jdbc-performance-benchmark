package com.example.benchmark;

import com.example.benchmark.service.BenchmarkService;
import com.example.benchmark.service.DataInitializationService;
import com.example.benchmark.service.EnhancedBenchmarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BenchmarkApplication implements CommandLineRunner {

    @Autowired
    private DataInitializationService dataInitializationService;

    @Autowired
    private BenchmarkService benchmarkService;

    @Autowired
    private EnhancedBenchmarkService enhancedBenchmarkService;

    public static void main(String[] args) {
        SpringApplication.run(BenchmarkApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting Hibernate vs JdbcTemplate Benchmark Application");
        System.out.println("========================================================\n");

        // Initialize test data if not already present
        if (!dataInitializationService.hasTestData()) {
            System.out.println("Test data not found. Initializing 10,000 records...\n");
            dataInitializationService.initializeTestData();
            System.out.println("\nTest data initialization complete.\n");
        } else {
            System.out.println("Test data already exists. Proceeding with benchmark...\n");
        }

        // Run the basic benchmark
        benchmarkService.runBenchmark();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Now running ENHANCED benchmarks with optimizations...");
        System.out.println("=".repeat(60) + "\n");

        // Run the enhanced benchmark with optimizations
        enhancedBenchmarkService.runComprehensiveBenchmark();

        System.out.println("\nApplication completed successfully!");
    }
}