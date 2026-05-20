package com.hms.dto;

import jakarta.validation.constraints.NotBlank;

public class PatientDto {
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    private String gender;
    private String contact;
    private UserDto user;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public UserDto getUser() { return user; }
    public void setUser(UserDto user) { this.user = user; }
}
