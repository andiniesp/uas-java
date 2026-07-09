package com.rekrutasdos.controller;

import com.rekrutasdos.entity.*;
import com.rekrutasdos.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dosen")
    public ResponseEntity<?> getAllDosen() {
        return ResponseEntity.ok(adminService.getAllDosen());
    }

    @PostMapping("/dosen")
    public ResponseEntity<?> createDosen(@RequestBody Map<String, Object> body) {
        User user = new User();
        user.setEmail(body.get("email").toString());
        user.setPassword(body.get("password").toString());
        user.setNama(body.get("nama").toString());
        String nidn = body.get("nidn") != null ? body.get("nidn").toString() : null;
        return ResponseEntity.ok(adminService.createDosen(user, nidn));
    }

    @PutMapping("/dosen/{id}")
    public ResponseEntity<?> updateDosen(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        User user = new User();
        user.setNama(body.get("nama").toString());
        user.setEmail(body.get("email").toString());
        if (body.containsKey("password") && body.get("password") != null) {
            user.setPassword(body.get("password").toString());
        }
        String nidn = body.get("nidn") != null ? body.get("nidn").toString() : null;
        return ResponseEntity.ok(adminService.updateDosen(id, user, nidn));
    }

    @DeleteMapping("/dosen/{id}")
    public ResponseEntity<?> deleteDosen(@PathVariable Integer id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "Berhasil menghapus dosen"));
    }

    @GetMapping("/mahasiswa")
    public ResponseEntity<?> getAllMahasiswa() {
        return ResponseEntity.ok(adminService.getAllMahasiswa());
    }

    @PostMapping("/mahasiswa")
    public ResponseEntity<?> createMahasiswa(@RequestBody Map<String, Object> body) {
        User user = new User();
        user.setEmail(body.get("email").toString());
        user.setPassword(body.get("password").toString());
        user.setNama(body.get("nama").toString());
        Short semester = body.get("semester") != null ? Short.valueOf(body.get("semester").toString()) : 1;
        return ResponseEntity.ok(adminService.createMahasiswa(user, semester));
    }

    @PutMapping("/mahasiswa/{id}")
    public ResponseEntity<?> updateMahasiswa(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        User user = new User();
        user.setNama(body.get("nama").toString());
        user.setEmail(body.get("email").toString());
        if (body.containsKey("password") && body.get("password") != null) {
            user.setPassword(body.get("password").toString());
        }
        Short semester = body.get("semester") != null ? Short.valueOf(body.get("semester").toString()) : 1;
        return ResponseEntity.ok(adminService.updateMahasiswa(id, user, semester));
    }

    @DeleteMapping("/mahasiswa/{id}")
    public ResponseEntity<?> deleteMahasiswa(@PathVariable Integer id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "Berhasil menghapus mahasiswa"));
    }

    @GetMapping("/lamaran")
    public ResponseEntity<?> getAllLamaran() {
        return ResponseEntity.ok(adminService.getAllLamaran());
    }

    @PutMapping("/lamaran/{id}/verifikasi")
    public ResponseEntity<?> verifikasiLamaran(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        String alasan = body.get("alasan");
        return ResponseEntity.ok(adminService.verifikasiLamaran(id, status, alasan));
    }
}
