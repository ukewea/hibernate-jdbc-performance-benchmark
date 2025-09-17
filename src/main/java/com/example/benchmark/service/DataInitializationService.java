package com.example.benchmark.service;

import com.example.benchmark.entity.SourceData;
import com.example.benchmark.repository.SourceDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class DataInitializationService {

    @Autowired
    private SourceDataRepository sourceDataRepository;

    private final Random random = new Random();

    private final String[] departments = {"Engineering", "Sales", "Marketing", "HR", "Finance", "Operations", "Legal", "Support"};
    private final String[] statuses = {"Active", "Inactive", "Pending", "Suspended"};
    private final String[] firstNames = {"John", "Jane", "Mike", "Sarah", "David", "Lisa", "Chris", "Anna", "Tom", "Emily"};
    private final String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez"};

    @Transactional
    public void initializeTestData() {
        initializeTestData(10000);
    }

    @Transactional
    public void initializeTestData(int recordCount) {
        long currentCount = sourceDataRepository.count();

        if (currentCount >= recordCount) {
            System.out.println("Database already has " + currentCount + " records (>= " + recordCount + "). Skipping initialization.");
            return;
        }

        if (currentCount > 0 && currentCount < recordCount) {
            System.out.println("Database has " + currentCount + " records. Adding " + (recordCount - currentCount) + " more records...");
        } else {
            System.out.println("Initializing " + recordCount + " test records...");
        }

        List<SourceData> sourceDataList = new ArrayList<>();
        int startFrom = (int) currentCount + 1;

        for (int i = startFrom; i <= recordCount; i++) {
            SourceData sourceData = new SourceData(
                generateRandomName(),
                generateRandomEmail(),
                getRandomDepartment(),
                generateRandomSalary(),
                generateRandomDate(),
                getRandomStatus(),
                generateRandomDescription()
            );
            sourceDataList.add(sourceData);

            // Batch insert every 1000 records for better performance
            if ((i - startFrom + 1) % 1000 == 0) {
                sourceDataRepository.saveAll(sourceDataList);
                sourceDataList.clear();
                System.out.println("Inserted " + i + " records...");
            }
        }

        // Insert any remaining records
        if (!sourceDataList.isEmpty()) {
            sourceDataRepository.saveAll(sourceDataList);
        }

        long finalCount = sourceDataRepository.count();
        System.out.println("Test data initialization complete. Total records: " + finalCount);
    }

    private String generateRandomName() {
        String firstName = firstNames[random.nextInt(firstNames.length)];
        String lastName = lastNames[random.nextInt(lastNames.length)];
        return firstName + " " + lastName;
    }

    private String generateRandomEmail() {
        String firstName = firstNames[random.nextInt(firstNames.length)].toLowerCase();
        String lastName = lastNames[random.nextInt(lastNames.length)].toLowerCase();
        int number = random.nextInt(999) + 1;
        return firstName + "." + lastName + number + "@company.com";
    }

    private String getRandomDepartment() {
        return departments[random.nextInt(departments.length)];
    }

    private Double generateRandomSalary() {
        // Generate salary between 30,000 and 150,000
        return 30000.0 + (random.nextDouble() * 120000.0);
    }

    private LocalDateTime generateRandomDate() {
        // Generate random date within the last 2 years
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twoYearsAgo = now.minusYears(2);

        long daysBetween = java.time.Duration.between(twoYearsAgo, now).toDays();
        long randomDays = random.nextLong() % daysBetween;

        return twoYearsAgo.plusDays(Math.abs(randomDays));
    }

    private String getRandomStatus() {
        return statuses[random.nextInt(statuses.length)];
    }

    private String generateRandomDescription() {
        String[] descriptions = {
            "Experienced professional with strong technical background",
            "Team player with excellent communication skills",
            "Results-driven individual with proven track record",
            "Innovative thinker with creative problem-solving abilities",
            "Detail-oriented professional with analytical mindset",
            "Leadership experience in fast-paced environments",
            "Customer-focused with strong interpersonal skills",
            "Adaptable professional with diverse skill set"
        };

        return descriptions[random.nextInt(descriptions.length)];
    }

    public boolean hasTestData() {
        return sourceDataRepository.count() >= 10000;
    }

    public boolean hasTestData(int minRecordCount) {
        return sourceDataRepository.count() >= minRecordCount;
    }
}