package com.aziz.ums_backend.model;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Document("pending_users")
public class PendingUser {
    @Id
    private String id;

    private String firstName;
    private String lastName;

//    @Indexed(unique = true)
    private String email;
    private String password;
    private String gender;
    private LocalDate dateOfBirth;

    @CreatedDate
    private LocalDate createdAt;
}