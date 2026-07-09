package com.rekrutasdos.dto;

public class RegisterRequest {
    private String email;
    private String password;
    private String nama;
    private String role;
    private Short semester;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Short getSemester() { return semester; }
    public void setSemester(Short semester) { this.semester = semester; }
}
