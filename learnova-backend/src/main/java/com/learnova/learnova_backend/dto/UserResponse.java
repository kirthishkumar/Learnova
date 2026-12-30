
package com.learnova.learnova_backend.dto;

public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private String role;
    private boolean tutorApproved;

    public UserResponse(Long id, String fullName, String email,
                        String role, boolean tutorApproved) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.tutorApproved = tutorApproved;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isTutorApproved() { return tutorApproved; }
}

