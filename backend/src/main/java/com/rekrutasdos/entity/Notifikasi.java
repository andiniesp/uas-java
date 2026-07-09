package com.rekrutasdos.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifikasi")
public class Notifikasi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notifikasi")
    private Long idNotifikasi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lamaran", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"notifikasiList", "hibernateLazyInitializer", "handler"})
    private Lamaran lamaran;

    @Column(name = "jenis_status", length = 50)
    private String jenisStatus;

    @Column(name = "isi_email", columnDefinition = "TEXT")
    private String isiEmail;

    @Column(name = "tanggal_kirim")
    private LocalDateTime tanggalKirim;

    @Column(name = "status_kirim", nullable = false)
    private Boolean statusKirim = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getIdNotifikasi() { return idNotifikasi; }
    public void setIdNotifikasi(Long idNotifikasi) { this.idNotifikasi = idNotifikasi; }
    public Lamaran getLamaran() { return lamaran; }
    public void setLamaran(Lamaran lamaran) { this.lamaran = lamaran; }
    public String getJenisStatus() { return jenisStatus; }
    public void setJenisStatus(String jenisStatus) { this.jenisStatus = jenisStatus; }
    public String getIsiEmail() { return isiEmail; }
    public void setIsiEmail(String isiEmail) { this.isiEmail = isiEmail; }
    public LocalDateTime getTanggalKirim() { return tanggalKirim; }
    public void setTanggalKirim(LocalDateTime tanggalKirim) { this.tanggalKirim = tanggalKirim; }
    public Boolean getStatusKirim() { return statusKirim; }
    public void setStatusKirim(Boolean statusKirim) { this.statusKirim = statusKirim; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
