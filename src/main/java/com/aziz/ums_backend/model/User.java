package com.aziz.ums_backend.model;

import com.aziz.ums_backend.util.AuthProvider;
import com.aziz.ums_backend.util.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Email
    @NotBlank
    @Size(max = 50)
    @Column(unique = true)
    private String email;

    private String password;

//    @NotBlank
    @Size(max = 20)
    private String gender;

    @Enumerated(EnumType.STRING)
    private Role role = Role.ROLE_USER;

    private String providerId;

    @Enumerated(EnumType.STRING)
    private AuthProvider authProvider;

    @Past
//    @NotNull
    private LocalDate dateOfBirth;

    @CreatedDate
    @Column(updatable = false)
    private LocalDate registeredAt;

    @LastModifiedDate
    private LocalDate updatedAt;
}