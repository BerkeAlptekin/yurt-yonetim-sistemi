package com.yurt.model;

/**
 * Personelin yeni öğrenci kaydı oluştururken kullandığı istek DTO'su.
 */
public class StudentRegistrationRequest {

    private final String username;
    private final String email;
    private final String plainPassword;
    private final String firstName;
    private final String lastName;
    private final String phone;
    private final String studentNo;
    private final String address;
    private final String department;
    private final String emergencyContact;
    private final String enrollmentDate;

    public StudentRegistrationRequest(
            String username,
            String email,
            String plainPassword,
            String firstName,
            String lastName,
            String phone,
            String studentNo,
            String address,
            String department,
            String emergencyContact,
            String enrollmentDate
    ) {
        this.username = username;
        this.email = email;
        this.plainPassword = plainPassword;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.studentNo = studentNo;
        this.address = address;
        this.department = department;
        this.emergencyContact = emergencyContact;
        this.enrollmentDate = enrollmentDate;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPlainPassword() {
        return plainPassword;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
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

    public String getEnrollmentDate() {
        return enrollmentDate;
    }
}
