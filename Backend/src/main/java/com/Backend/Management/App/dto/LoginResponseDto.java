package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDto {

    private Long id;

    private String name;

    @Pattern(
            regexp = "^[A-Za-z0-9._%+-]+@atyantech\\.com$",
            message = "Email must be valid company email"
    )
    private String email;

    @NotNull(message = "Role can not be null")
    private Set<Role> role;

    @NotBlank(message = "Token can not be empty")
    private String token;

}
