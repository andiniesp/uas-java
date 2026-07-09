package com.rekrutasdos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "mahasiswa")
public class Mahasiswa {

    @Id
    @Column(name = "id_user")
    private Integer idUser;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_user")
    private User user;

    @Column(nullable = false)
    private Short semester;

    @OneToMany(mappedBy = "mahasiswa")
    @JsonIgnore
    private List<Lamaran> lamaranList;

    public Integer getIdUser() { return idUser; }
    public void setIdUser(Integer idUser) { this.idUser = idUser; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    @JsonProperty("nama")
    public String getNama() { return user != null ? user.getNama() : null; }

    @JsonProperty("email")
    public String getEmail() { return user != null ? user.getEmail() : null; }

    public Short getSemester() { return semester; }
    public void setSemester(Short semester) { this.semester = semester; }
    public List<Lamaran> getLamaranList() { return lamaranList; }
    public void setLamaranList(List<Lamaran> lamaranList) { this.lamaranList = lamaranList; }
}
