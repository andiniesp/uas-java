package com.rekrutasdos.dto;

public class LoginResponse {
    private Integer idUser;
    private String email;
    private String nama;
    private String role;

    public Integer getIdUser() { return idUser; }
    public void setIdUser(Integer idUser) { this.idUser = idUser; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
