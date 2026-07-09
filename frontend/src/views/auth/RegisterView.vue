<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { auth } from '../../api/axios'

const router = useRouter()
const name = ref('')
const email = ref('')
const role = ref('Mahasiswa')
const password = ref('')
const semester = ref(null)
const loading = ref(false)
const error = ref('')
const showAlert = ref(false)

const roleOptions = ['Mahasiswa', 'Dosen']

const roleMap = {
  Mahasiswa: 'mahasiswa',
  Dosen: 'dosen',
}

function handleRegister() {
  error.value = ''
  showAlert.value = false
  loading.value = true

  auth.register({
    email: email.value,
    password: password.value,
    nama: name.value,
    role: roleMap[role.value] || 'mahasiswa',
    semester: role.value === 'Mahasiswa' ? semester.value : null,
  })
    .then((res) => {
      const user = res.data
      localStorage.setItem('user', JSON.stringify(user))
      redirectByRole(user.role)
    })
    .catch((err) => {
      error.value = err.response?.data?.message || 'Pendaftaran gagal. Silakan coba lagi.'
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
  <!-- Full 1 layar penuh split kiri-kanan tanpa margin bawaan -->
  <v-container fluid class="pa-0 fill-height split-screen-container">
    <v-row no-gutters class="fill-height">
      
      <!-- SISI KIRI: Setengah Layar Full Hijau Pekat (Sama persis dengan Login) -->
      <v-col cols="12" md="6" class="bg-teal-darken-4 d-flex flex-column justify-between pa-12 text-white">
        <div>
          <div class="d-flex align-center mb-10">
            <v-icon icon="mdi-book-graduation-variant" size="large" color="light-green-accent-2" class="mr-2"></v-icon>
            <span class="text-subtitle-1 font-weight-bold tracking-wide">ASDOS<span class="font-weight-light text-light-green-accent-2">HUB</span></span>
          </div>
          
          <div class="mt-12 hero-text-section">
            <h1 class="text-h3 font-weight-bold mb-4 leading-tight">Bergabung<br>Bersama Kami.</h1>
            <p class="text-body-2 text-teal-lighten-4 max-w-sm">
              Daftarkan dirimu sekarang dan jadilah bagian dari agen perubahan akademik sebagai Asisten Dosen terbaik.
            </p>
          </div>
        </div>
        
        <!-- Bagian Bawah Kiri -->
        <div class="text-caption text-teal-lighten-3">
          © 2026 AsdosHub Team.
        </div>
      </v-col>

      <!-- SISI KANAN: Form Daftar Minimalis, Font Rapi & Tidak Kaku -->
      <v-col cols="12" md="6" class="bg-white-custom pa-12 d-flex flex-column justify-center align-center">
        <div class="form-wrapper w-100" style="max-width: 420px;">
          
          <div class="mb-6">
            <h2 class="text-h5 font-weight-bold text-grey-darken-4 mb-2">Buat Akun Baru</h2>
            <p class="text-body-2 text-grey-darken-1">Lengkapi data di bawah untuk mendaftar ke portal</p>
          </div>

          <!-- INPUT 1: Nama Lengkap -->
          <div class="custom-form-group">
            <label class="input-label">NAMA LENGKAP</label>
            <v-text-field
              v-model="name"
              placeholder="Masukkan nama lengkap anda"
              variant="outlined"
              density="compact"
              color="teal-darken-4"
              prepend-inner-icon="mdi-account-card-text-outline"
              class="mb-3"
              hide-details
            ></v-text-field>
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

          <!-- INPUT 2: Email -->
          <div class="custom-form-group">
            <label class="input-label">EMAIL</label>
            <v-text-field
              v-model="email"
              placeholder="Masukkan email anda"
              variant="outlined"
              density="compact"
              color="teal-darken-4"
              prepend-inner-icon="mdi-email-outline"
              class="mb-3"
              hide-details
            ></v-text-field>
          </div>

          <!-- INPUT 3: Pilihan Role (Mahasiswa/Dosen) -->
          <div class="custom-form-group">
            <label class="input-label">DAFTAR SEBAGAI</label>
            <v-select
              v-model="role"
              :items="roleOptions"
              variant="outlined"
              density="compact"
              color="teal-darken-4"
              prepend-inner-icon="mdi-account-question-outline"
              class="mb-3"
              hide-details
            ></v-select>
          </div>

          <!-- INPUT 4: Semester (khusus Mahasiswa) -->
          <div v-if="role === 'Mahasiswa'" class="custom-form-group">
            <label class="input-label">SEMESTER</label>
            <v-select
              v-model="semester"
              :items="[1,2,3,4,5,6,7,8,9,10,11,12,13,14]"
              placeholder="Pilih semester"
              variant="outlined"
              density="compact"
              color="teal-darken-4"
              prepend-inner-icon="mdi-numeric"
              class="mb-3"
              hide-details
            ></v-select>
          </div>

          <!-- INPUT 5: Password -->
          <div class="custom-form-group">
            <label class="input-label">PASSWORD</label>
            <v-text-field
              v-model="password"
              placeholder="Buat password akun"
              type="password"
              variant="outlined"
              density="compact"
              color="teal-darken-4"
              prepend-inner-icon="mdi-lock-open-outline"
              class="mb-6"
              hide-details
            ></v-text-field>
          </div>

          <!-- Tombol Kapsul Interaktif + Efek Hover Berubah Warna (Match dengan Login) -->
          <v-btn 
            block 
            size="large" 
            class="custom-btn-modern text-capitalize font-weight-bold elevation-0 mb-6"
            @click="handleRegister"
            :loading="loading"
            :disabled="loading"
          >
            Daftar Akun
          </v-btn>

          <div class="text-center text-body-2 text-grey-darken-1">
            Sudah punya akun? 
            <router-link to="/login" class="text-teal-darken-4 font-weight-bold text-decoration-none">
              Masuk di sini
            </router-link>
          </div>

        </div>
      </v-col>

    </v-row>
  </v-container>
</template>

<style scoped>
/* Google Font Plus Jakarta Sans biar tulisan luwes ga kaku */
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@300;400;500;600;700&display=swap');

.split-screen-container {
  font-family: 'Plus Jakarta Sans', sans-serif !important;
}

.bg-white-custom {
  background-color: #FDFDFB; /* Krem mati super tipis biar match */
}

/* Label kecil tipis berjarak di atas kotak input */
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

/* Desain kotak input Vuetify rounded & compact */
:deep(.v-field--variant-outlined) {
  border-radius: 10px !important;
  background-color: #FFFFFF !important;
  font-size: 14px !important;
}

:deep(.v-field__input) {
  padding-top: 8px !important;
  padding-bottom: 8px !important;
}

/* EFEK HOVER TOMBOL: Awalnya Hijau Pekat -> Dideketin jadi Lime Tulisan Hijau */
.custom-btn-modern {
  background-color: #004D40 !important;
  color: #FFFFFF !important;
  border-radius: 24px !important; /* Bentuk kapsul melengkung lucu */
  letter-spacing: 0.5px;
  transition: all 0.3s ease-in-out !important;
}

.custom-btn-modern:hover {
  background-color: #CCFF90 !important; /* Warna Lime soft */
  color: #004D40 !important; /* Tulisan berubah jadi hijau pekat */
  transform: translateY(-1px);
}
</style>