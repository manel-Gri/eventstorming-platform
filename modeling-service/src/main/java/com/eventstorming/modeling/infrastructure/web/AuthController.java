package com.eventstorming.modeling.infrastructure.web;

import com.eventstorming.modeling.application.AuthService;
import com.eventstorming.modeling.application.AuthService.Session;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@SecurityRequirements
public class AuthController {

    // BCrypt ignore ce qui dépasse 72 octets : on borne donc la longueur du mot de passe.
    public record RegisterRequest(@NotBlank @Size(max = 120) String name,
                                  @NotBlank @Email @Size(max = 254) String email,
                                  @NotNull @Size(min = 8, max = 72) String password) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    public record SessionResponse(String token, Instant expiresAt, UserResponse user) {
    }

    public record UserResponse(UUID id, String name, String email) {
    }

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse register(@Valid @RequestBody RegisterRequest request) {
        return toResponse(auth.register(request.name(), request.email(), request.password()));
    }

    @PostMapping("/login")
    public SessionResponse login(@Valid @RequestBody LoginRequest request) {
        return toResponse(auth.login(request.email(), request.password()));
    }

    private static SessionResponse toResponse(Session session) {
        return new SessionResponse(session.token().value(), session.token().expiresAt(),
                new UserResponse(session.user().id(), session.user().name(), session.user().email()));
    }
}
