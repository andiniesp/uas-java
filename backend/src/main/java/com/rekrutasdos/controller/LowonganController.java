package com.rekrutasdos.controller;

import com.rekrutasdos.entity.Lowongan;
import com.rekrutasdos.service.LowonganService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/lowongan")
public class LowonganController {

    private final LowonganService lowonganService;

    public LowonganController(LowonganService lowonganService) {
        this.lowonganService = lowonganService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(lowonganService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(lowonganService.findById(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Lowongan lowongan) {
        return ResponseEntity.ok(lowonganService.create(lowongan));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Lowongan lowongan) {
        return ResponseEntity.ok(lowonganService.update(id, lowongan));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        lowonganService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Berhasil menghapus lowongan"));
    }
}
