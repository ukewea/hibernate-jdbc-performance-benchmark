package com.example.benchmark.service;

import com.example.benchmark.entity.SourceData;
import com.example.benchmark.entity.TargetData;
import com.example.benchmark.repository.SourceDataRepository;
import com.example.benchmark.repository.TargetDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class HibernateDataService {

    @Autowired
    private SourceDataRepository sourceDataRepository;

    @Autowired
    private TargetDataRepository targetDataRepository;

    @Transactional
    public void clearTargetData() {
        targetDataRepository.deleteAllData();
    }

    public List<SourceData> getAllSourceData() {
        return sourceDataRepository.findAllOrderedById();
    }

    @Transactional
    public void copyDataWithBatch(List<SourceData> sourceData) {
        copyDataWithBatch(sourceData, 1000); // Use safe default batch size
    }

    @Transactional
    public void copyDataWithBatch(List<SourceData> sourceData, int batchSize) {
        LocalDateTime now = LocalDateTime.now();

        // Process data in chunks to avoid memory issues and respect Hibernate batch_size
        for (int i = 0; i < sourceData.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, sourceData.size());
            List<SourceData> batch = sourceData.subList(i, endIndex);

            List<TargetData> targetList = new ArrayList<>();
            for (SourceData source : batch) {
                TargetData target = new TargetData(
                    source.getId(),
                    source.getName(),
                    source.getEmail(),
                    source.getDepartment(),
                    source.getSalary(),
                    source.getCreatedDate(),
                    source.getStatus(),
                    source.getDescription(),
                    now
                );
                targetList.add(target);
            }

            targetDataRepository.saveAll(targetList);

            // Clear the persistence context to avoid memory accumulation
            targetDataRepository.flush();
        }
    }

    @Transactional
    public void copyDataOneByOne(List<SourceData> sourceData) {
        LocalDateTime now = LocalDateTime.now();

        for (SourceData source : sourceData) {
            TargetData target = new TargetData(
                source.getId(),
                source.getName(),
                source.getEmail(),
                source.getDepartment(),
                source.getSalary(),
                source.getCreatedDate(),
                source.getStatus(),
                source.getDescription(),
                now
            );
            targetDataRepository.save(target);
        }
    }

    public Long countTargetRecords() {
        return targetDataRepository.countAllRecords();
    }
}