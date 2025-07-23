package com.aziz.ums_backend.model;

import com.aziz.ums_backend.util.enums.AuthProvider;
import com.aziz.ums_backend.util.enums.Gender;
import com.aziz.ums_backend.util.enums.Role;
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
@Builder
@EntityListeners(AuditingEntityListener.class)
public class User implements Cloneable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Column(name = "first_name")
    private String firstName;

    @Size(max = 50)
    @Column(name = "last_name")
    private String lastName;

    @Email
    @NotBlank
    @Size(max = 255)
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password")
    private String password;

    @Enumerated(EnumType.STRING)
//    @Column(name = "gender", columnDefinition = "gender_enum")
    @Column(name = "gender")
    private Gender gender;

    @Enumerated(EnumType.STRING)
//    @Column(name = "role", columnDefinition = "role_enum", nullable = false)
    @Column(name = "role", nullable = false)
    @Builder.Default
    private Role role = Role.ROLE_USER;

    @Column(name = "provider_id")
    private String providerId;

    @Enumerated(EnumType.STRING)
//    @Column(name = "auth_provider", columnDefinition = "auth_provider_enum", nullable = false)
    @Column(name = "auth_provider", nullable = false)
    private AuthProvider authProvider;

    @Past
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @CreatedDate
    @Column(name = "registered_at", updatable = false, nullable = false)
    private LocalDate registeredAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDate updatedAt;
}