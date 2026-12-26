package com.hcl.people_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "employee_skills")
public class EmployeeSkill {

    @EmbeddedId
    private EmployeeSkillId id = new EmployeeSkillId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private EmployeeProfile employeeProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "level", nullable = false)
    private Integer level;

    public EmployeeSkill() {
    }

    public EmployeeSkill(EmployeeProfile employeeProfile,
                         Skill skill,
                         Integer level) {

        this.employeeProfile = employeeProfile;
        this.skill = skill;
        this.level = level;

        this.id = new EmployeeSkillId(
                employeeProfile.getUserId(),
                skill.getId()
        );
    }

    public EmployeeSkillId getId() {
        return id;
    }

    public EmployeeProfile getEmployeeProfile() {
        return employeeProfile;
    }

    public Skill getSkill() {
        return skill;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }
}