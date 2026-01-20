package com.Backend.Management.App.service.helper;

import com.Backend.Management.App.dto.AddressDto;
import com.Backend.Management.App.dto.EmergencyContactDto;
import com.Backend.Management.App.dto.UpdateMyProfile;
import com.Backend.Management.App.model.Address;
import com.Backend.Management.App.model.EmergencyContact;
import com.Backend.Management.App.model.Employee;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmployeeProfileUpdaterTest {

    @Test
    void shouldUpdateBasicFields() {
        Employee employee = new Employee();
        UpdateMyProfile dto = new UpdateMyProfile();
        dto.setFirstName("Yash");
        dto.setLastName("Tanna");

        EmployeeProfileUpdater updater = new EmployeeProfileUpdater();
        updater.apply(employee, dto);

        assertEquals("Yash", employee.getFirstName());
        assertEquals("Tanna", employee.getLastName());
    }

    @Test
    void shouldUpdateAddressPartially() {

        Employee employee = new Employee();
        employee.setAddress(new Address());
        employee.getAddress().setCity("SVKD");

        AddressDto addressDto = new AddressDto();
        addressDto.setCity("Nadiad");

        UpdateMyProfile profileDto = new UpdateMyProfile();
        profileDto.setAddress(addressDto);

        EmployeeProfileUpdater updater = new EmployeeProfileUpdater();
        updater.apply(employee, profileDto);

        assertEquals("Nadiad", employee.getAddress().getCity());
    }

    @Test
    void shouldReplaceEmergencyContects() {

        Employee employee = new Employee();
        employee.getEmergencyContacts().add(new EmergencyContact());

        EmergencyContactDto contactDto = new EmergencyContactDto();
        contactDto.setName("Father");
        contactDto.setPhone("999");

        UpdateMyProfile dto = new UpdateMyProfile();
        dto.setEmergencyContacts(List.of(contactDto));

        EmployeeProfileUpdater updater = new EmployeeProfileUpdater();
        updater.apply(employee, dto);

        assertEquals(1, employee.getEmergencyContacts().size());
        assertEquals("Father", employee.getEmergencyContacts().get(0).getName());
    }

}