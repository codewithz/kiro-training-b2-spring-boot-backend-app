package com.hexaware.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for user account operations.
 *
 * <p>All endpoints are versioned under {@code /api/v1/users}.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User registration and account management")
public class UserController {

    private final UserService userService;

    /**
     * Registers a new user account.
     *
     * @param request the registration payload containing first name, last name, email, and password
     * @return a {@link UserResponse} containing the persisted user's details
     * @throws com.hexaware.exception.EmailAlreadyExistsException if the email address is already registered
     */
    @Operation(summary = "Register a new user", description = "Creates a new user account. Returns 409 if the email is already in use.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User registered successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error — missing or invalid fields"),
        @ApiResponse(responseCode = "409", description = "Email address already registered")
    })
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody UserRequest request) {
        return userService.register(request);
    }
}
