package com.Backend.Management.App.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AddressDto {

    @NotBlank(message = "Street can not be Empty")
    private String street;

    @NotBlank(message = "City can not be Empty")
    private String city;

    @NotBlank(message = "State can not be Empty")
    private String state;

    @NotBlank(message = "Pincode can not be Empty")
    private String pincode;

    @NotBlank(message = "Country can not be Empty")
    private String country;

}
