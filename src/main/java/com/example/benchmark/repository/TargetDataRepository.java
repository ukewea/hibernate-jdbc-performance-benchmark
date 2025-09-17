package com.example.benchmark.repository;

import com.example.benchmark.entity.TargetData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TargetDataRepository extends JpaRepository<TargetData, Long> {

    @Modifying
    @Query("DELETE FROM TargetData")
    void deleteAllData();

    @Query("SELECT COUNT(t) FROM TargetData t")
    Long countAllRecords();
}