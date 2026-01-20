package com.Backend.Management.App.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangePasswordDto {

    @NotBlank(message = "Current password can not be null")
    private String currentPassword;

    @NotBlank(message = "New Password can not be null")
    @Size(min = 5, max = 20, message = "Password must be minimum of 5 letters and maximum of 20 letters")
    private String newPassword;

}
