package com.example.benchmark;

import com.example.benchmark.service.BenchmarkService;
import com.example.benchmark.service.DataInitializationService;
import com.example.benchmark.service.EnhancedBenchmarkService;
import com.example.benchmark.service.ComprehensiveScalabilityBenchmarkService;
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

    @Autowired
    private ComprehensiveScalabilityBenchmarkService comprehensiveScalabilityBenchmarkService;

    public static void main(String[] args) {
        SpringApplication.run(BenchmarkApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting COMPREHENSIVE SCALABILITY Benchmark Application");
        System.out.println("=========================================================\n");
        System.out.println("This benchmark will test multiple dataset sizes with various batch sizes:");
        System.out.println("• 500 rows (batch: 500)");
        System.out.println("• 5,000 rows (batches: 500, 1000, 2000, 5000)");
        System.out.println("• 10,000 rows (batches: 500, 1000, 2000, 5000, 10000)");
        System.out.println("• 50,000 rows (batches: 500, 1000, 2000, 5000, 10000, 20000, 50000)");
        System.out.println("\nEstimated run time: 15-30 minutes\n");

        // Run the comprehensive scalability benchmark
        comprehensiveScalabilityBenchmarkService.runComprehensiveScalabilityBenchmark();

        System.out.println("\nApplication completed successfully!");
    }
}