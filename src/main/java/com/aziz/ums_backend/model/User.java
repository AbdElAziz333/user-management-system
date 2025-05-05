package com.aziz.ums_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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
    @Column(nullable = false, length = 50)
    @Size(max = 50)
    private String firstName;

    @NotBlank
    @Column(nullable = false, length = 50)
    @Size(max = 50)
    private String lastName;

    @NotBlank
    @Column(nullable = false, unique = true, length = 50)
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank
    @Column(nullable = false)
    @Size(min = 8, max = 120)
    private String password;

    @Size(max = 20)
    @Pattern(regexp = "^\\+?[0-9\\-\\s]*$", message = "Invalid phone number")
    @Column(length = 20)
    private String phoneNumber;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String gender;

    @Past
    @NotNull
    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDate registeredAt;
}