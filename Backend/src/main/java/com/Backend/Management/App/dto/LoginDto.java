package com.Backend.Management.App.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginDto {

    @Pattern(
            regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$",
            message = "Email must be valid company email"
    )
    private String email;

    @NotBlank
    @Size(min = 5,max = 20,message = "Password must be minimum of 5 letters and maximum of 20 letters")
    private String password;

}
