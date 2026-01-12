package com.Backend.Management.App.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class UpdateMyProfile {

    private String firstName;
    private String lastName;
    private String phone;
    private String profilePhoto;
    private LocalDate dateOfBirth;
    private AddressDto address;
    private List<EmergencyContactDto> emergencyContacts;

}
