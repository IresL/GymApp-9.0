package com.gym.workload.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "trainer_monthly_workload")
@Getter
@Setter
public class TrainerMonthlyWorkload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    private boolean active;

    @Column(name = "year_value")
    private int year;

    @Column(name = "month_value") // 1-12
    private int month;

    private int totalDuration; // minutes
}
