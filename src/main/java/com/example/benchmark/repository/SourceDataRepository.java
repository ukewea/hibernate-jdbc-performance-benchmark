package com.example.benchmark.repository;

import com.example.benchmark.entity.SourceData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SourceDataRepository extends JpaRepository<SourceData, Long> {

    @Query("SELECT s FROM SourceData s ORDER BY s.id")
    List<SourceData> findAllOrderedById();

    @Query("SELECT s FROM SourceData s WHERE s.id BETWEEN :startId AND :endId ORDER BY s.id")
    List<SourceData> findByIdRange(Long startId, Long endId);
}