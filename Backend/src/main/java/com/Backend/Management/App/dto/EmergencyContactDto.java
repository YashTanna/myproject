package com.Backend.Management.App.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmergencyContactDto {

    @NotBlank(message = "Name can not be Empty")
    private String name;

    @NotBlank(message = "Relationship can not be Empty")
    private String relationship;

//    @Pattern(
//            regexp = "^\\+91[6-9]\\d{9}&",
//            message = "Phone number must be in +91XXXXXXXXXX format"
//    )
    private String phone;
}

/*
* In future if international number need to add then change the regex and replace with this :
*   regexp = "^\\+[1-9]\\d{1,14}$\n"
* */
