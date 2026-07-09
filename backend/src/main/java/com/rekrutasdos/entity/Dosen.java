package com.rekrutasdos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "dosen")
public class Dosen {

    @Id
    @Column(name = "id_user")
    private Integer idUser;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_user")
    @JsonIgnore
    private User user;

    @Column(length = 30)
    private String nidn;

    @OneToMany(mappedBy = "dosen")
    @JsonIgnore
    private List<PenawaranMataKuliah> penawaranList;

    public Integer getIdUser() { return idUser; }
    public void setIdUser(Integer idUser) { this.idUser = idUser; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getNidn() { return nidn; }
    public void setNidn(String nidn) { this.nidn = nidn; }

    @JsonProperty("nama")
    public String getNama() { return user != null ? user.getNama() : null; }

    @JsonProperty("email")
    public String getEmail() { return user != null ? user.getEmail() : null; }

    public List<PenawaranMataKuliah> getPenawaranList() { return penawaranList; }
    public void setPenawaranList(List<PenawaranMataKuliah> penawaranList) { this.penawaranList = penawaranList; }
}
