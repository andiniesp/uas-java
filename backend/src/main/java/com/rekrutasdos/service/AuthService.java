package com.rekrutasdos.service;

import com.rekrutasdos.dto.LoginRequest;
import com.rekrutasdos.dto.LoginResponse;
import com.rekrutasdos.dto.RegisterRequest;
import com.rekrutasdos.entity.*;
import com.rekrutasdos.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final DosenRepository dosenRepository;
    private final MahasiswaRepository mahasiswaRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, AdminRepository adminRepository,
                       DosenRepository dosenRepository, MahasiswaRepository mahasiswaRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.dosenRepository = dosenRepository;
        this.mahasiswaRepository = mahasiswaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LoginResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email sudah terdaftar");
        }

        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNama(req.getNama());
        user.setRole(User.Role.valueOf(req.getRole()));
        user = userRepository.save(user);

        switch (user.getRole()) {
            case admin -> {
                Admin admin = new Admin();
                admin.setUser(user);
                adminRepository.save(admin);
            }
            case dosen -> {
                Dosen dosen = new Dosen();
                dosen.setUser(user);
                dosenRepository.save(dosen);
            }
            case mahasiswa -> {
                Mahasiswa mahasiswa = new Mahasiswa();
                mahasiswa.setUser(user);
                mahasiswa.setSemester(req.getSemester() != null ? req.getSemester() : 1);
                mahasiswaRepository.save(mahasiswa);
            }
        }

        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Email tidak ditemukan"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Password salah");
        }

        return toResponse(user);
    }

    private LoginResponse toResponse(User user) {
        LoginResponse res = new LoginResponse();
        res.setIdUser(user.getIdUser());
        res.setEmail(user.getEmail());
        res.setNama(user.getNama());
        res.setRole(user.getRole().name());
        return res;
    }
}
