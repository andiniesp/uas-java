package com.rekrutasdos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "mata_kuliah")
public class MataKuliah {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_matkul")
    private Integer idMatkul;

    @Column(name = "kode_matkul", nullable = false, unique = true, length = 20)
    private String kodeMatkul;

    @Column(name = "nama_matkul", nullable = false, length = 255)
    private String namaMatkul;

    @Column(nullable = false)
    private Short sks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "mataKuliah")
    @JsonIgnore
    private List<PenawaranMataKuliah> penawaranList;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Integer getIdMatkul() { return idMatkul; }
    public void setIdMatkul(Integer idMatkul) { this.idMatkul = idMatkul; }
    public String getKodeMatkul() { return kodeMatkul; }
    public void setKodeMatkul(String kodeMatkul) { this.kodeMatkul = kodeMatkul; }
    public String getNamaMatkul() { return namaMatkul; }
    public void setNamaMatkul(String namaMatkul) { this.namaMatkul = namaMatkul; }
    public Short getSks() { return sks; }
    public void setSks(Short sks) { this.sks = sks; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<PenawaranMataKuliah> getPenawaranList() { return penawaranList; }
}
