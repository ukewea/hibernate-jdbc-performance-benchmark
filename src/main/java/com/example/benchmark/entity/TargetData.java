package com.example.benchmark.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "TARGET_DATA")
public class TargetData {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "target_seq")
    @SequenceGenerator(name = "target_seq", sequenceName = "TARGET_DATA_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "SOURCE_ID")
    private Long sourceId;

    @Column(name = "NAME", length = 100)
    private String name;

    @Column(name = "EMAIL", length = 150)
    private String email;

    @Column(name = "DEPARTMENT", length = 50)
    private String department;

    @Column(name = "SALARY")
    private Double salary;

    @Column(name = "CREATED_DATE")
    private LocalDateTime createdDate;

    @Column(name = "STATUS", length = 20)
    private String status;

    @Column(name = "DESCRIPTION", length = 500)
    private String description;

    @Column(name = "COPIED_DATE")
    private LocalDateTime copiedDate;

    public TargetData() {}

    public TargetData(Long sourceId, String name, String email, String department, Double salary,
                     LocalDateTime createdDate, String status, String description, LocalDateTime copiedDate) {
        this.sourceId = sourceId;
        this.name = name;
        this.email = email;
        this.department = department;
        this.salary = salary;
        this.createdDate = createdDate;
        this.status = status;
        this.description = description;
        this.copiedDate = copiedDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long sourceId) { this.sourceId = sourceId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Double getSalary() { return salary; }
    public void setSalary(Double salary) { this.salary = salary; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCopiedDate() { return copiedDate; }
    public void setCopiedDate(LocalDateTime copiedDate) { this.copiedDate = copiedDate; }
}