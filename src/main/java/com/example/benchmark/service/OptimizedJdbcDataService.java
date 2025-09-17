package com.example.benchmark.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

@Service
public class OptimizedJdbcDataService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Transactional
    public void clearTargetData() {
        jdbcTemplate.update("DELETE FROM TARGET_DATA");
    }

    public List<Map<String, Object>> getAllSourceData() {
        return jdbcTemplate.queryForList(
            "SELECT id, name, email, department, salary, created_date, status, description " +
            "FROM SOURCE_DATA ORDER BY id"
        );
    }

    @Transactional
    public void copyDataWithOptimizedBatch(List<Map<String, Object>> sourceData) {
        copyDataWithOptimizedBatch(sourceData, 1000); // Default batch size of 1000
    }

    @Transactional
    public void copyDataWithOptimizedBatch(List<Map<String, Object>> sourceData, int batchSize) {
        String sql = "INSERT INTO TARGET_DATA (id, source_id, name, email, department, salary, created_date, status, description, copied_date) " +
                    "VALUES (TARGET_DATA_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        for (int i = 0; i < sourceData.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, sourceData.size());
            List<Map<String, Object>> batch = sourceData.subList(i, endIndex);

            jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps, int j) throws SQLException {
                    Map<String, Object> row = batch.get(j);
                    ps.setLong(1, ((Number) row.get("ID")).longValue());
                    ps.setString(2, (String) row.get("NAME"));
                    ps.setString(3, (String) row.get("EMAIL"));
                    ps.setString(4, (String) row.get("DEPARTMENT"));
                    ps.setDouble(5, ((Number) row.get("SALARY")).doubleValue());

                    // Handle Timestamp conversion
                    Object createdDate = row.get("CREATED_DATE");
                    if (createdDate instanceof Timestamp) {
                        ps.setTimestamp(6, (Timestamp) createdDate);
                    } else if (createdDate instanceof LocalDateTime) {
                        ps.setTimestamp(6, Timestamp.valueOf((LocalDateTime) createdDate));
                    } else {
                        ps.setTimestamp(6, null);
                    }

                    ps.setString(7, (String) row.get("STATUS"));
                    ps.setString(8, (String) row.get("DESCRIPTION"));
                    ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
                }

                @Override
                public int getBatchSize() {
                    return batch.size();
                }
            });
        }
    }

    @Transactional
    public void copyDataWithParallelBatch(List<Map<String, Object>> sourceData) {
        copyDataWithParallelBatch(sourceData, 1000, 4); // Default: 1000 batch size, 4 threads
    }

    @Transactional
    public void copyDataWithParallelBatch(List<Map<String, Object>> sourceData, int batchSize, int parallelism) {
        ForkJoinPool customThreadPool = new ForkJoinPool(parallelism);
        try {
            CompletableFuture<Void>[] futures = IntStream.range(0, (sourceData.size() + batchSize - 1) / batchSize)
                .mapToObj(i -> {
                    int startIndex = i * batchSize;
                    int endIndex = Math.min(startIndex + batchSize, sourceData.size());
                    List<Map<String, Object>> batch = sourceData.subList(startIndex, endIndex);

                    return CompletableFuture.runAsync(() -> {
                        processBatchChunk(batch, i);
                    }, customThreadPool);
                })
                .toArray(CompletableFuture[]::new);

            CompletableFuture.allOf(futures).join();
        } finally {
            customThreadPool.shutdown();
        }
    }

    private void processBatchChunk(List<Map<String, Object>> batch, int chunkIndex) {
        String sql = "INSERT INTO TARGET_DATA (id, source_id, name, email, department, salary, created_date, status, description, copied_date) " +
                    "VALUES (TARGET_DATA_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Map<String, Object> row = batch.get(i);
                ps.setLong(1, ((Number) row.get("ID")).longValue());
                ps.setString(2, (String) row.get("NAME"));
                ps.setString(3, (String) row.get("EMAIL"));
                ps.setString(4, (String) row.get("DEPARTMENT"));
                ps.setDouble(5, ((Number) row.get("SALARY")).doubleValue());

                Object createdDate = row.get("CREATED_DATE");
                if (createdDate instanceof Timestamp) {
                    ps.setTimestamp(6, (Timestamp) createdDate);
                } else if (createdDate instanceof LocalDateTime) {
                    ps.setTimestamp(6, Timestamp.valueOf((LocalDateTime) createdDate));
                } else {
                    ps.setTimestamp(6, null);
                }

                ps.setString(7, (String) row.get("STATUS"));
                ps.setString(8, (String) row.get("DESCRIPTION"));
                ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            }

            @Override
            public int getBatchSize() {
                return batch.size();
            }
        });
    }

    @Transactional
    public void copyDataWithMerge(List<Map<String, Object>> sourceData) {
        String sql = """
            MERGE INTO TARGET_DATA t
            USING (SELECT ? as source_id, ? as name, ? as email, ? as department,
                          ? as salary, ? as created_date, ? as status, ? as description,
                          ? as copied_date FROM dual) s
            ON (t.source_id = s.source_id)
            WHEN NOT MATCHED THEN
            INSERT (id, source_id, name, email, department, salary, created_date, status, description, copied_date)
            VALUES (TARGET_DATA_SEQ.NEXTVAL, s.source_id, s.name, s.email, s.department,
                    s.salary, s.created_date, s.status, s.description, s.copied_date)
            """;

        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Map<String, Object> row = sourceData.get(i);
                ps.setLong(1, ((Number) row.get("ID")).longValue());
                ps.setString(2, (String) row.get("NAME"));
                ps.setString(3, (String) row.get("EMAIL"));
                ps.setString(4, (String) row.get("DEPARTMENT"));
                ps.setDouble(5, ((Number) row.get("SALARY")).doubleValue());

                Object createdDate = row.get("CREATED_DATE");
                if (createdDate instanceof Timestamp) {
                    ps.setTimestamp(6, (Timestamp) createdDate);
                } else if (createdDate instanceof LocalDateTime) {
                    ps.setTimestamp(6, Timestamp.valueOf((LocalDateTime) createdDate));
                } else {
                    ps.setTimestamp(6, null);
                }

                ps.setString(7, (String) row.get("STATUS"));
                ps.setString(8, (String) row.get("DESCRIPTION"));
                ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            }

            @Override
            public int getBatchSize() {
                return sourceData.size();
            }
        });
    }

    public Long countTargetRecords() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TARGET_DATA", Long.class);
    }
}