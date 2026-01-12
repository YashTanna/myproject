package com.Backend.Management.App.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(
        name = "employees",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_employee_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_employee_phone", columnNames = "phone"),
                @UniqueConstraint(name = "uk_employee_code", columnNames = "employee_code")
        }
)
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String firstName;

    private String lastName;

    @Column(nullable=false)
    private String email;

    @Column(nullable = false)
    private String phone;

    private String profilePhoto;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private String designation;

    @Column(nullable=false)
    private String employeeCode;

    @Column(nullable=false)
    @JsonIgnore
    private String passwordHash;

    @Column(nullable = false)
    private LocalDate dateOfJoining;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Column(nullable = false)
    private double baseSalary;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "employee_roles",
            joinColumns = @JoinColumn(name = "employee_id"))
    @Column(name = "role", columnDefinition = "VARCHAR(50)")
    private Set<Role> role = new HashSet<>();

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private boolean isActive;

    @JsonIgnore
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true,fetch = FetchType.LAZY)
    @BatchSize(size = 10)
    private List<LeaveRequest> leaveRequests = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true,fetch = FetchType.LAZY)
    @BatchSize(size = 10)
    private List<EmployeeLeaveBalance> leaveBalances = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id", nullable = false)
    private Address address;

    @OneToMany(mappedBy = "employee",cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    @BatchSize(size = 10)
    private List<EmergencyContact> emergencyContacts = new ArrayList<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "manager_id")
    @JsonBackReference
    private Employee manager;

    // Employees reporting to this manager
    @OneToMany(mappedBy = "manager", cascade = CascadeType.ALL, orphanRemoval = true,fetch = FetchType.LAZY)
    @JsonManagedReference
    @BatchSize(size = 10)
    private List<Employee> subordinates = new ArrayList<>();


    @Version
    private Long version;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addRole(Role role) {
        this.role.add(role);
    }

    public boolean hasRole(Role roleCheck){
        return role.contains(roleCheck);
    }

    public void addSubordinates(Employee employee){
        subordinates.add(employee);
    }
}