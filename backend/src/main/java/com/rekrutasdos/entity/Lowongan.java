package com.rekrutasdos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "lowongan")
public class Lowongan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lowongan")
    private Integer idLowongan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_penawaran", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"lowonganList", "hibernateLazyInitializer", "handler"})
    private PenawaranMataKuliah penawaran;

    @Column(nullable = false)
    private Short kuota;

    @Column(name = "syarat_nilai_minimum")
    private Double syaratNilaiMinimum;

    @Column(name = "tanggal_buka")
    private LocalDate tanggalBuka;

    @Column(name = "tanggal_tutup")
    private LocalDate tanggalTutup;

    @Column(length = 50)
    private String status;

    @Transient
    private Integer terisi;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "lowongan")
    @JsonIgnore
    private List<Lamaran> lamaranList;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Integer getIdLowongan() { return idLowongan; }
    public void setIdLowongan(Integer idLowongan) { this.idLowongan = idLowongan; }
    public PenawaranMataKuliah getPenawaran() { return penawaran; }
    public void setPenawaran(PenawaranMataKuliah penawaran) { this.penawaran = penawaran; }
    public Short getKuota() { return kuota; }
    public void setKuota(Short kuota) { this.kuota = kuota; }
    public Double getSyaratNilaiMinimum() { return syaratNilaiMinimum; }
    public void setSyaratNilaiMinimum(Double syaratNilaiMinimum) { this.syaratNilaiMinimum = syaratNilaiMinimum; }
    public LocalDate getTanggalBuka() { return tanggalBuka; }
    public void setTanggalBuka(LocalDate tanggalBuka) { this.tanggalBuka = tanggalBuka; }
    public LocalDate getTanggalTutup() { return tanggalTutup; }
    public void setTanggalTutup(LocalDate tanggalTutup) { this.tanggalTutup = tanggalTutup; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getTerisi() { return terisi; }
    public void setTerisi(Integer terisi) { this.terisi = terisi; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<Lamaran> getLamaranList() { return lamaranList; }
}
