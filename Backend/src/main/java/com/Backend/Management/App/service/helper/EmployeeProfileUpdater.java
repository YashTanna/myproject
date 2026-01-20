package com.Backend.Management.App.service.helper;

import com.Backend.Management.App.dto.AddressDto;
import com.Backend.Management.App.dto.EmergencyContactDto;
import com.Backend.Management.App.dto.UpdateMyProfile;
import com.Backend.Management.App.model.Address;
import com.Backend.Management.App.model.EmergencyContact;
import com.Backend.Management.App.model.Employee;

public class EmployeeProfileUpdater {

    public void apply(Employee employee, UpdateMyProfile dto) {

        if (dto.getFirstName() != null) {
            employee.setFirstName(dto.getFirstName());
        }

        if (dto.getLastName() != null) {
            employee.setLastName(dto.getLastName());
        }

        if (dto.getProfilePhoto() != null) {
            employee.setProfilePhoto(dto.getProfilePhoto());
        }

        if (dto.getDateOfBirth() != null) {
            employee.setDateOfBirth(dto.getDateOfBirth());
        }

        updateAddress(employee, dto.getAddress());
        updateEmergencyContacts(employee, dto.getEmergencyContacts());
    }

    private void updateAddress(Employee employee, AddressDto dto) {
        if (dto == null) return;

        Address address = employee.getAddress();
        if (address == null) {
            address = new Address();
            employee.setAddress(address);
        }

        if (dto.getStreet() != null) address.setStreet(dto.getStreet());
        if (dto.getCity() != null) address.setCity(dto.getCity());
        if (dto.getState() != null) address.setState(dto.getState());
        if (dto.getPincode() != null) address.setPincode(dto.getPincode());
    }

    private void updateEmergencyContacts(Employee employee,
                                         java.util.List<EmergencyContactDto> dtos) {
        if (dtos == null) return;

        employee.getEmergencyContacts().clear();

        for (EmergencyContactDto dto : dtos) {
            EmergencyContact contact = new EmergencyContact();
            contact.setName(dto.getName());
            contact.setPhone(dto.getPhone());
            contact.setRelationship(dto.getRelationship());
            contact.setEmployee(employee);

            employee.getEmergencyContacts().add(contact);
        }
    }
}

