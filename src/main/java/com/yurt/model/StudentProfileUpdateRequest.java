package com.yurt.model;

/**
 * Öğrencinin kendi yetkili iletişim ve adres alanlarını güncellemesi için kullanılan DTO.
 */
public class StudentProfileUpdateRequest {

    private final String email;
    private final String phone;
    private final String address;
    private final String emergencyContact;

    public StudentProfileUpdateRequest(
            String email,
            String phone,
            String address,
            String emergencyContact
    ) {
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.emergencyContact = emergencyContact;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }
}
