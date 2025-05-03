package com.aziz.ums_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    @Size(max = 50)
    private String firstName;

    @NotBlank
    @Column(nullable = false)
    @Size(max = 50)
    private String lastName;

    @NotBlank
    @Column(nullable = false, unique = true)
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank
    @Column(nullable = false)
    @Size(max = 120)
    private String password;

    @Size(max = 20)
    private String phoneNumber;

    @NotBlank
    @Column(nullable = false)
    @Size(max = 20)
    private String gender;

    @NotNull
    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDate registeredAt;
}