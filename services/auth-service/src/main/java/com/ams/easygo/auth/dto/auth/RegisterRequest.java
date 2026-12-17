package com.ams.easygo.auth.dto.auth;

import com.ams.easygo.auth.entity.enums.CustomerCategory;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record RegisterRequest(
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    String userName,

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    String password,

    CustomerCategory customerCategory,

    @NotNull(message = "Phone number is required")
    @Positive(message = "Phone number must be positive")
    Long phone,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String emailId,

    String address1,
    String address2,
    String city,
    String state,
    String country,

    @Positive(message = "Zip code must be positive")
    Long zipCode,

    @Past(message = "Date of birth must be in the past")
    LocalDate dob
) {}
