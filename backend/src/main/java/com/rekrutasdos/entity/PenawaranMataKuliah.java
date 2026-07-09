package com.rekrutasdos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "penawaran_mata_kuliah")
public class PenawaranMataKuliah {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_penawaran")
    private Integer idPenawaran;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_matkul", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"penawaranList", "hibernateLazyInitializer", "handler"})
    private MataKuliah mataKuliah;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_dosen", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"penawaranList", "hibernateLazyInitializer", "handler"})
    private Dosen dosen;

    @Column(nullable = false, length = 20)
    private String semester;

    @Column(length = 20)
    private String hari;

    @Column(name = "jam_mulai")
    private LocalTime jamMulai;

    @Column(name = "jam_selesai")
    private LocalTime jamSelesai;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "penawaran")
    @JsonIgnore
    private List<Lowongan> lowonganList;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Integer getIdPenawaran() { return idPenawaran; }
    public void setIdPenawaran(Integer idPenawaran) { this.idPenawaran = idPenawaran; }
    public MataKuliah getMataKuliah() { return mataKuliah; }
    public void setMataKuliah(MataKuliah mataKuliah) { this.mataKuliah = mataKuliah; }
    public Dosen getDosen() { return dosen; }
    public void setDosen(Dosen dosen) { this.dosen = dosen; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getHari() { return hari; }
    public void setHari(String hari) { this.hari = hari; }
    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public void setJamSelesai(LocalTime jamSelesai) { this.jamSelesai = jamSelesai; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<Lowongan> getLowonganList() { return lowonganList; }
}
