<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { auth } from '../../api/axios'

const router = useRouter()
const email = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const showAlert = ref(false)

function handleLogin() {
  error.value = ''
  showAlert.value = false
  loading.value = true

  auth.login({ email: email.value, password: password.value })
    .then((res) => {
      const user = res.data
      localStorage.setItem('user', JSON.stringify(user))
      redirectByRole(user.role)
    })
    .catch((err) => {
      error.value = err.response?.data?.message || 'Login gagal. Silakan coba lagi.'
      showAlert.value = true
    })
    .finally(() => {
      loading.value = false
    })
}

function redirectByRole(role) {
  const map = {
    admin: '/admin/dosen',
    dosen: '/dosen/lowongan',
    mahasiswa: '/mahasiswa/lowongan',
  }
  router.push(map[role] || '/login')
}
</script>

<template>
  <!-- Menghilangkan semua margin/padding bawaan biar full 1 layar penuh -->
  <v-container fluid class="pa-0 fill-height split-screen-container">
    <v-row no-gutters class="fill-height">
      
      <!-- SISI KIRI: Setengah Layar Full Hijau Pekat -->
      <v-col cols="12" md="6" class="bg-teal-darken-4 d-flex flex-column justify-between pa-12 text-white">
        <div>
          <div class="d-flex align-center mb-10">
            <v-icon icon="mdi-book-graduation-variant" size="large" color="light-green-accent-2" class="mr-2"></v-icon>
            <span class="text-subtitle-1 font-weight-bold tracking-wide">ASDOS<span class="font-weight-light text-light-green-accent-2">HUB</span></span>
          </div>
          
          <div class="mt-12 hero-text-section">
            <h1 class="text-h3 font-weight-bold mb-4 leading-tight">Mulai Karir<br>Akademikmu.</h1>
            <p class="text-body-2 text-teal-lighten-4 max-w-sm">
              Sistem Portal Rekrutmen Asisten Dosen Terintegrasi. Temukan lowongan mata kuliah terbaik dan kembangkan potensimu di sini.
            </p>
          </div>
        </div>
        
        <!-- Bagian Bawah Kiri -->
        <div class="d-flex align-center gap-2 custom-badge">
          <v-avatar size="24" color="light-green-accent-2">
            <v-icon icon="mdi-leaf" size="14" color="teal-darken-4"></v-icon>
          </v-avatar>
          <span class="text-caption text-light-green-accent-2 font-weight-bold">Kelompok 3 Project</span>
        </div>
      </v-col>

      <!-- SISI KANAN: Setengah Layar Full Putih Bersih (Form Minimalis) -->
      <v-col cols="12" md="6" class="bg-white-custom pa-12 d-flex flex-column justify-center align-center">
        <div class="form-wrapper w-100" style="max-width: 420px;">
          
          <div class="mb-8">
            <h2 class="text-h5 font-weight-bold text-grey-darken-4 mb-2">Selamat Datang Kembali</h2>
            <p class="text-body-2 text-grey-darken-1">Silakan masuk menggunakan akun kamu</p>
          </div>

          <!-- Error Alert -->
          <v-alert
            v-model="showAlert"
            type="error"
            closable
            class="mb-4 rounded-lg"
            density="compact"
            variant="tonal"
            @click:close="showAlert = false"
          >
            {{ error }}
          </v-alert>

          <!-- Label Form Di Atas Input (Mirip image_ae92ae.png tapi versi rapi) -->
          <div class="custom-form-group">
            <label class="input-label">EMAIL</label>
            <v-text-field
              v-model="email"
              placeholder="Masukkan email anda"
              variant="outlined"
              density="compact"
              color="teal-darken-4"
              prepend-inner-icon="mdi-email-outline"
              class="mb-4"
              hide-details
            ></v-text-field>
          </div>

          <div class="custom-form-group">
            <label class="input-label">PASSWORD</label>
            <v-text-field
              v-model="password"
              placeholder="Masukkan password akun"
              type="password"
              variant="outlined"
              density="compact"
              color="teal-darken-4"
              prepend-inner-icon="mdi-lock-open-outline"
              class="mb-6"
              hide-details
            ></v-text-field>
          </div>

          <!-- Tombol Interaktif Sesuai Request (image_ae9346.png) -->
          <v-btn 
            block 
            size="large" 
            class="custom-btn-modern text-capitalize font-weight-bold elevation-0 mb-6"
            @click="handleLogin"
            :loading="loading"
            :disabled="loading"
          >
            Masuk ke Portal
          </v-btn>

          <div class="text-center text-body-2 text-grey-darken-1">
            Belum punya akun? 
            <router-link to="/register" class="text-teal-darken-4 font-weight-bold text-decoration-none">
              Daftar Sekarang
            </router-link>
          </div>

        </div>
      </v-col>

    </v-row>
  </v-container>
</template>

<style scoped>
/* Google Font yang gak kaku & estetik */
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@300;400;500;600;700&display=swap');

.split-screen-container {
  font-family: 'Plus Jakarta Sans', sans-serif !important;
}

.bg-white-custom {
  background-color: #FDFDFB; /* Krem mati super tipis biar ga silau */
}

/* Mengatur ukuran teks label di atas input biar mini dan ga kaku */
.input-label {
  display: block;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1px;
  color: #4A5568;
  margin-bottom: 6px;
}

.max-w-sm {
  max-width: 340px;
  line-height: 1.6;
}

.hero-text-section h1 {
  line-height: 1.2 !important;
}

/* Modifikasi kotak input Vuetify biar ga kegedean dan melengkung rapi */
:deep(.v-field--variant-outlined) {
  border-radius: 10px !important;
  background-color: #FFFFFF !important;
  font-size: 14px !important;
}

:deep(.v-field__input) {
  padding-top: 8px !important;
  padding-bottom: 8px !important;
}

/* CUSTOM BUTTON HOVER EFFECT (Awalnya Hijau Pekat -> Dideketin Jadi Lime Tulisan Hijau) */
.custom-btn-modern {
  background-color: #004D40 !important; /* teal-darken-4 */
  color: #FFFFFF !important;
  border-radius: 24px !important; /* Efek kapsul membulat lucu ala image_ae9346.png */
  letter-spacing: 0.5px;
  transition: all 0.3s ease-in-out !important;
}

.custom-btn-modern:hover {
  background-color: #CCFF90 !important; /* light-green-accent-2 (Lime soft) */
  color: #004D40 !important; /* Teks berubah jadi hijau pekat */
  transform: translateY(-1px); /* Efek melayang dikit pas dideketin */
}

.custom-badge {
  background-color: rgba(0, 77, 64, 0.4);
  padding: 8px 16px;
  border-radius: 20px;
  width: fit-content;
}
</style>