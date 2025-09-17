package com.example.benchmark.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "SOURCE_DATA")
public class SourceData {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "source_seq")
    @SequenceGenerator(name = "source_seq", sequenceName = "SOURCE_DATA_SEQ", allocationSize = 1)
    private Long id;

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

    public SourceData() {}

    public SourceData(String name, String email, String department, Double salary,
                     LocalDateTime createdDate, String status, String description) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.salary = salary;
        this.createdDate = createdDate;
        this.status = status;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
}