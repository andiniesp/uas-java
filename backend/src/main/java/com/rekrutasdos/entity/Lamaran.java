package com.rekrutasdos.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "lamaran")
public class Lamaran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lamaran")
    private Long idLamaran;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lowongan", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"lamaranList", "hibernateLazyInitializer", "handler"})
    private Lowongan lowongan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mahasiswa", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"lamaranList", "hibernateLazyInitializer", "handler"})
    private Mahasiswa mahasiswa;

    @Column(name = "dokumen_khs", length = 255)
    private String dokumenKhs;

    @Column(name = "dokumen_krs", length = 255)
    private String dokumenKrs;

    @Column(name = "nilai_matkul")
    private Double nilaiMatkul;

    @Column(name = "jadwal_hari", length = 20)
    private String jadwalHari;

    @Column(name = "jadwal_jam_mulai")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime jadwalJamMulai;

    @Column(name = "jadwal_jam_selesai")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime jadwalJamSelesai;

    @Column(name = "nilai_seleksi")
    private Double nilaiSeleksi;

    @Column(name = "nilai_akhir")
    private Double nilaiAkhir;

    @Column(name = "status_lamaran", length = 50)
    private String statusLamaran;

    @Column(name = "alasan_penolakan", length = 255)
    private String alasanPenolakan;

    @Column(name = "tanggal_daftar")
    private LocalDateTime tanggalDaftar;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "lamaran")
    @JsonIgnore
    private List<Notifikasi> notifikasiList;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getIdLamaran() { return idLamaran; }
    public void setIdLamaran(Long idLamaran) { this.idLamaran = idLamaran; }
    public Lowongan getLowongan() { return lowongan; }
    public void setLowongan(Lowongan lowongan) { this.lowongan = lowongan; }
    public Mahasiswa getMahasiswa() { return mahasiswa; }
    public void setMahasiswa(Mahasiswa mahasiswa) { this.mahasiswa = mahasiswa; }
    public String getDokumenKhs() { return dokumenKhs; }
    public void setDokumenKhs(String dokumenKhs) { this.dokumenKhs = dokumenKhs; }
    public String getDokumenKrs() { return dokumenKrs; }
    public void setDokumenKrs(String dokumenKrs) { this.dokumenKrs = dokumenKrs; }
    public Double getNilaiMatkul() { return nilaiMatkul; }
    public void setNilaiMatkul(Double nilaiMatkul) { this.nilaiMatkul = nilaiMatkul; }
    public String getJadwalHari() { return jadwalHari; }
    public void setJadwalHari(String jadwalHari) { this.jadwalHari = jadwalHari; }
    public LocalTime getJadwalJamMulai() { return jadwalJamMulai; }
    public void setJadwalJamMulai(LocalTime jadwalJamMulai) { this.jadwalJamMulai = jadwalJamMulai; }
    public LocalTime getJadwalJamSelesai() { return jadwalJamSelesai; }
    public void setJadwalJamSelesai(LocalTime jadwalJamSelesai) { this.jadwalJamSelesai = jadwalJamSelesai; }
    public Double getNilaiSeleksi() { return nilaiSeleksi; }
    public void setNilaiSeleksi(Double nilaiSeleksi) { this.nilaiSeleksi = nilaiSeleksi; }
    public Double getNilaiAkhir() { return nilaiAkhir; }
    public void setNilaiAkhir(Double nilaiAkhir) { this.nilaiAkhir = nilaiAkhir; }
    public String getStatusLamaran() { return statusLamaran; }
    public void setStatusLamaran(String statusLamaran) { this.statusLamaran = statusLamaran; }
    public String getAlasanPenolakan() { return alasanPenolakan; }
    public void setAlasanPenolakan(String alasanPenolakan) { this.alasanPenolakan = alasanPenolakan; }
    public LocalDateTime getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(LocalDateTime tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<Notifikasi> getNotifikasiList() { return notifikasiList; }
}
