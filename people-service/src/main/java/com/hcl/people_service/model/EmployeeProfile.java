package com.hcl.people_service.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "employee_profiles")
public class EmployeeProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "hourly_rate",
            nullable = false,
            precision = 12,
            scale = 2)
    private BigDecimal hourlyRate;

    @Column(name = "weekly_capacity_hours",
            nullable = false,
            precision = 5,
            scale = 2)
    private BigDecimal weeklyCapacityHours;

    public EmployeeProfile() {
    }

    public EmployeeProfile(User user,
                           BigDecimal hourlyRate,
                           BigDecimal weeklyCapacityHours) {
        this.user = user;
        this.hourlyRate = hourlyRate;
        this.weeklyCapacityHours = weeklyCapacityHours;
    }

    public Long getUserId() {
        return userId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getWeeklyCapacityHours() {
        return weeklyCapacityHours;
    }

    public void setWeeklyCapacityHours(
            BigDecimal weeklyCapacityHours) {
        this.weeklyCapacityHours = weeklyCapacityHours;
    }
}