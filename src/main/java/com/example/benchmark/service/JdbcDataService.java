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

@Service
public class JdbcDataService {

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
    public void copyDataWithBatch(List<Map<String, Object>> sourceData) {
        copyDataWithBatch(sourceData, 1000); // Use safe default batch size
    }

    @Transactional
    public void copyDataWithBatch(List<Map<String, Object>> sourceData, int batchSize) {
        String sql = "INSERT INTO TARGET_DATA (id, source_id, name, email, department, salary, created_date, status, description, copied_date) " +
                    "VALUES (TARGET_DATA_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // Process data in chunks to avoid memory issues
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

                    // Handle Timestamp to LocalDateTime conversion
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
                    return batch.size(); // Now returns chunk size (e.g., 1000) instead of full size
                }
            });
        }
    }

    @Transactional
    public void copyDataOneByOne(List<Map<String, Object>> sourceData) {
        String sql = "INSERT INTO TARGET_DATA (id, source_id, name, email, department, salary, created_date, status, description, copied_date) " +
                    "VALUES (TARGET_DATA_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        for (Map<String, Object> row : sourceData) {
            // Handle Timestamp to LocalDateTime conversion
            Object createdDate = row.get("CREATED_DATE");
            Timestamp createdTimestamp;
            if (createdDate instanceof Timestamp) {
                createdTimestamp = (Timestamp) createdDate;
            } else if (createdDate instanceof LocalDateTime) {
                createdTimestamp = Timestamp.valueOf((LocalDateTime) createdDate);
            } else {
                createdTimestamp = null;
            }

            jdbcTemplate.update(sql,
                ((Number) row.get("ID")).longValue(),
                row.get("NAME"),
                row.get("EMAIL"),
                row.get("DEPARTMENT"),
                ((Number) row.get("SALARY")).doubleValue(),
                createdTimestamp,
                row.get("STATUS"),
                row.get("DESCRIPTION"),
                Timestamp.valueOf(LocalDateTime.now())
            );
        }
    }

    public Long countTargetRecords() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TARGET_DATA", Long.class);
    }
}