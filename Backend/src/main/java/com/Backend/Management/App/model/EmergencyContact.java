package com.Backend.Management.App.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "emergency_contact")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class EmergencyContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String relationship;

    @Column(nullable = false)
    private String phone;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id")
    private Employee employee;
}
