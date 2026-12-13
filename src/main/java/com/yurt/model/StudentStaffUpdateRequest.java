package com.yurt.model;

/**
 * Personelin mevcut öğrenci kaydını güncellemesi için kullanılan DTO.
 */
public class StudentStaffUpdateRequest {

    private final String firstName;
    private final String lastName;
    private final String email;
    private final String phone;
    private final String studentNo;
    private final String address;
    private final String department;
    private final String emergencyContact;
    private final boolean aktif;

    public StudentStaffUpdateRequest(
            String firstName,
            String lastName,
            String email,
            String phone,
            String studentNo,
            String address,
            String department,
            String emergencyContact,
            boolean aktif
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.studentNo = studentNo;
        this.address = address;
        this.department = department;
        this.emergencyContact = emergencyContact;
        this.aktif = aktif;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public String getAddress() {
        return address;
    }

    public String getDepartment() {
        return department;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public boolean isAktif() {
        return aktif;
    }
}
