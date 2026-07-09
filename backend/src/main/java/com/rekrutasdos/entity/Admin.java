package com.rekrutasdos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "admin")
public class Admin {

    @Id
    @Column(name = "id_user")
    private Integer idUser;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_user")
    private User user;

    public Integer getIdUser() { return idUser; }
    public void setIdUser(Integer idUser) { this.idUser = idUser; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
