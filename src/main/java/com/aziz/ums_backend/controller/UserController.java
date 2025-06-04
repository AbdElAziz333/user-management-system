package com.aziz.ums_backend.controller;

import com.aziz.ums_backend.dto.CurrentUserDto;
import com.aziz.ums_backend.dto.RegisterRequest;
import com.aziz.ums_backend.dto.RegisterResponse;
import com.aziz.ums_backend.dto.UpdateRequest;
import com.aziz.ums_backend.model.User;
import com.aziz.ums_backend.repository.UserRepository;
import com.aziz.ums_backend.service.UserService;
import com.aziz.ums_backend.util.ResponseKey;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService service;
    private final UserRepository repository;

    @GetMapping("/myprofile")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        Optional<User> userOptional = repository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            CurrentUserDto dto = new CurrentUserDto(
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail(),
                    user.getPhoneNumber(),
                    user.getGender(),
                    user.getDateOfBirth(),
                    user.getRegisteredAt()
            );

            return ResponseEntity.ok(dto);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RegisterResponse>> getAllUsers() {
        List<RegisterResponse> users = service.getAllUsers();

        return users.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegisterResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getUserById(id));
    }

    @PostMapping
    public ResponseEntity<ResponseKey> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registerUser(registerRequest));
    }

    @PutMapping
    public ResponseEntity<ResponseKey> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateRequest updateRequest) {
        return ResponseEntity.ok(service.updateUser(id, updateRequest));
    }

//    @PutMapping("/update/{id}")
//    public ResponseEntity<?> updateAuthenticatedUser(@RequestBody RegisterRequest registerRequest, @AuthenticationPrincipal UserDetails userDetails) {
//        User existingUser = repository.findByEmail(userDetails.getUsername())
//                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
//
//        service.applyUpdatedFields(existingUser, registerRequest);
//        repository.save(existingUser);
//
//        return ResponseEntity.ok("User Updated Successfully");
//    }

    @DeleteMapping
//    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseKey deleteUser(@PathVariable Long id) {
        return service.deleteUser(id);
    }
}