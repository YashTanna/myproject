package com.Backend.Management.App.dto;

import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
public class UpdateMyProfile {

    private String firstName;
    private String lastName;
    private String phone;
    private String profilePhoto;
    private LocalDate dateOfBirth;
    private AddressDto address;
    private List<EmergencyContactDto> emergencyContacts;

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setProfilePhoto(String profilePhoto) {
        this.profilePhoto = profilePhoto;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setAddress(AddressDto address) {
        this.address = address;
    }

    public void setEmergencyContacts(List<EmergencyContactDto> emergencyContacts) {
        this.emergencyContacts = emergencyContacts;
    }
}
