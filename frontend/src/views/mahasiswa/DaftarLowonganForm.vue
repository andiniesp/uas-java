<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <!-- ⬅️ TOMBOL KEMBALI PREMIUM -->
    <v-btn 
      variant="text" 
      prepend-icon="mdi-arrow-left" 
      to="/mahasiswa/lowongan" 
      class="mb-6 text-capitalize font-weight-bold text-teal-darken-4"
    >
      Kembali ke Daftar Lowongan
    </v-btn>

    <v-row>
      <!-- 📄 SEKSI KIRI: DETAIL RINGKASAN LOWONGAN -->
      <v-col cols="12" md="5">
        <v-card class="pa-6 rounded-xl border-custom bg-white elevation-0" style="position: sticky; top: 24px;">
          <v-chip color="teal-darken-3" class="bg-teal-lighten-5 font-weight-bold px-3 mb-4 rounded-lg" size="small" variant="flat">
            Status: Dibuka
          </v-chip>
          
          <h2 class="text-h5 font-weight-bold text-grey-darken-4 mb-1 leading-tight">
            {{ lowongan.matkul }}
          </h2>
          <p class="text-body-2 text-grey-darken-1 mb-5 font-weight-medium">
            <v-icon size="16" class="mr-1 mt-n0.5">mdi-account-tie</v-icon> {{ lowongan.dosen }}
          </p>

          <v-divider class="border-light mb-5" />

          <!-- Parameter Kualifikasi -->
          <div class="d-flex align-center ga-3 mb-3">
            <v-avatar color="teal-lighten-5" size="32">
              <v-icon size="18" color="teal-darken-4">mdi-account-group-outline</v-icon>
            </v-avatar>
            <span class="text-body-2 text-grey-darken-3 font-weight-medium">
              Sisa Kuota Terisi: <strong class="text-grey-darken-4">{{ lowongan.terisi }} / {{ lowongan.kuota }}</strong>
            </span>
          </div>

          <div class="d-flex align-center ga-3 mb-3">
            <v-avatar color="teal-lighten-5" size="32">
              <v-icon size="18" color="teal-darken-4">mdi-school-outline</v-icon>
            </v-avatar>
            <span class="text-body-2 text-grey-darken-3 font-weight-medium">
              Batas Syarat Nilai: <strong class="text-teal-darken-4">{{ lowongan.syaratNilai }}</strong>
            </span>
          </div>

          <div class="d-flex align-center ga-3 mb-3">
            <v-avatar color="teal-lighten-5" size="32">
              <v-icon size="18" color="teal-darken-4">mdi-clock-time-four-outline</v-icon>
            </v-avatar>
            <span class="text-body-2 text-grey-darken-3 font-weight-medium">
              Jadwal Praktikum: <span class="text-grey-darken-4">{{ lowongan.jadwal }}</span>
            </span>
          </div>

          <div class="d-flex align-center ga-3">
            <v-avatar color="amber-lighten-5" size="32">
              <v-icon size="18" color="amber-darken-4">mdi-calendar-alert-outline</v-icon>
            </v-avatar>
            <span class="text-body-2 text-grey-darken-3 font-weight-medium">
              Batas Penutupan: <span class="text-amber-darken-4 font-weight-bold">{{ lowongan.tanggalTutup }}</span>
            </span>
          </div>
        </v-card>
      </v-col>

      <!-- 📝 SEKSI KANAN: FORMULIR PENDAFTARAN MAHASISWA -->
      <v-col cols="12" md="7">
        <v-card class="pa-6 rounded-xl border-custom bg-white elevation-0">
          <h3 class="text-h6 font-weight-bold text-grey-darken-4 mb-2">Formulir Pendaftaran</h3>
          <p class="text-body-2 text-grey-darken-1 mb-5">
            Lengkapi data akademik dan unggah dokumen bukti pendukung di bawah ini dengan benar.
          </p>

          <!-- Notifikasi Feedback Sistem -->
          <v-alert v-if="errorMessage" type="error" variant="tonal" class="mb-5 rounded-lg text-body-2 font-weight-medium">
            {{ errorMessage }}
          </v-alert>
          <v-alert v-if="successMessage" type="success" variant="tonal" class="mb-5 rounded-lg text-body-2 font-weight-medium">
            {{ successMessage }}
          </v-alert>

          <!-- Input Form Menggunakan Model Data Temanmu -->
          <v-form @submit.prevent="handleSubmit">
            
            <span class="text-caption font-weight-bold text-grey-darken-3 d-block mb-1">NILAI MATA KULIAH</span>
            <v-text-field
              v-model="nilaiMatkul"
              type="number"
              placeholder="Masukkan angka nilai (Contoh: 85)"
              variant="outlined"
              color="teal-darken-4"
              density="comfortable"
              prepend-inner-icon="mdi-numeric"
              :rules="[rules.required]"
              class="mb-4 custom-field"
            />

            <span class="text-caption font-weight-bold text-grey-darken-3 d-block mb-1">JADWAL KULIAH KAMU</span>
              <v-row dense class="mb-2">
                <!-- 1. Dropdown Hari -->
                <v-col cols="12" sm="4">
                  <v-select
                    v-model="hariKuliah"
                    :items="daftarHari"
                    placeholder="Pilih Hari"
                    variant="outlined"
                    color="teal-darken-4"
                    density="comfortable"
                    prepend-inner-icon="mdi-calendar-range"
                    :rules="[rules.required]"
                    class="custom-field"
                  />
                </v-col>

                <!-- 2. Picker Jam Mulai (Modern Native Picker) -->
                <v-col cols="12" sm="4">
                  <v-text-field
                    v-model="jamMulai"
                    type="time"
                    label="Jam Mulai"
                    variant="outlined"
                    color="teal-darken-4"
                    density="comfortable"
                    prepend-inner-icon="mdi-clock-start"
                    :rules="[rules.required]"
                    class="custom-field custom-time-picker"
                  />
                </v-col>

                <!-- 3. Picker Jam Selesai (Modern Native Picker) -->
                <v-col cols="12" sm="4">
                  <v-text-field
                    v-model="jamSelesai"
                    type="time"
                    label="Jam Selesai"
                    variant="outlined"
                    color="teal-darken-4"
                    density="comfortable"
                    prepend-inner-icon="mdi-clock-end"
                    :rules="[rules.required]"
                    class="custom-field custom-time-picker"
                  />
                </v-col>
              </v-row>

            <span class="text-caption font-weight-bold text-grey-darken-3 d-block mb-1">UNGGAH KHS (BUKTI NILAI)</span>
            <v-file-input
              v-model="fileKHS"
              placeholder="Pilih file KHS (.pdf, .jpg, .png)"
              variant="outlined"
              color="teal-darken-4"
              density="comfortable"
              prepend-icon=""
              prepend-inner-icon="mdi-file-document-outline"
              accept=".pdf,.jpg,.png"
              :rules="[rules.fileRequired]"
              class="mb-4 custom-field"
            />

            <span class="text-caption font-weight-bold text-grey-darken-3 d-block mb-1">UNGGAH KRS (BUKTI JADWAL)</span>
            <v-file-input
              v-model="fileKRS"
              placeholder="Pilih file KRS (.pdf, .jpg, .png)"
              variant="outlined"
              color="teal-darken-4"
              density="comfortable"
              prepend-icon=""
              prepend-inner-icon="mdi-file-document-outline"
              accept=".pdf,.jpg,.png"
              :rules="[rules.fileRequired]"
              class="mb-6 custom-field"
            />

            <!-- Tombol Kirim Berkas -->
            <v-btn 
              type="submit" 
              color="teal-darken-4" 
              block 
              size="large" 
              :loading="loading"
              class="text-capitalize font-weight-bold rounded-pill border-custom-btn"
              elevation="0"
              height="48"
            >
              Submit Pendaftaran Berkas
            </v-btn>
          </v-form>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { lowongan as lowonganApi, mahasiswa as mahasiswaApi } from '../../api/axios'

const route = useRoute()
const router = useRouter()

const lowonganId = route.params.id
const user = JSON.parse(localStorage.getItem('user') || '{}')
const idMahasiswa = user.idUser

const lowongan = ref({
  id: lowonganId,
  matkul: '-',
  dosen: '-',
  kuota: 0,
  terisi: 0,
  syaratNilai: 0,
  jadwal: '-',
  tanggalTutup: '-',
})

const nilaiMatkul = ref(null)
const hariKuliah = ref(null)
const jamMulai = ref('')
const jamSelesai = ref('')
const daftarHari = ['Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu']
const fileKHS = ref(null)
const fileKRS = ref(null)

const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const rules = {
  required: (v) => !!v || 'Kolom input ini wajib kamu isi',
  fileRequired: (v) => !!v || 'Dokumen berkas wajib diunggah',
}

onMounted(async () => {
  try {
    const res = await lowonganApi.getById(lowonganId)
    const l = res.data
    lowongan.value = {
      id: l.idLowongan,
      matkul: l.penawaran?.mataKuliah?.namaMatkul || '-',
      dosen: l.penawaran?.dosen?.nama || '-',
      kuota: l.kuota || 0,
      terisi: l.terisi || 0,
      syaratNilai: l.syaratNilaiMinimum || 0,
      jadwal: l.penawaran?.hari || '-',
      tanggalTutup: l.tanggalTutup || '-',
    }
  } catch (err) {
    errorMessage.value = 'Gagal memuat detail lowongan.'
  }
})

async function handleSubmit() {
  errorMessage.value = ''
  successMessage.value = ''

  if (!nilaiMatkul.value || !hariKuliah.value || !jamMulai.value || !jamSelesai.value || !fileKHS.value || !fileKRS.value) {
    errorMessage.value = 'Mohon lengkapi semua data formulir dan unggah dokumen terlebih dahulu.'
    return
  }

  loading.value = true
  try {
    const formData = new FormData()
    formData.append('nilaiMatkul', Number(nilaiMatkul.value))
    formData.append('jadwalHari', hariKuliah.value)
    formData.append('jadwalJamMulai', jamMulai.value)
    formData.append('jadwalJamSelesai', jamSelesai.value)
    formData.append('dokumenKhs', fileKHS.value)
    formData.append('dokumenKrs', fileKRS.value)
    await mahasiswaApi.daftarLowonganWithUpload(idMahasiswa, lowonganId, formData)
    successMessage.value = 'Pendaftaran berhasil dikirim! Menunggu proses verifikasi admin.'
    setTimeout(() => router.push('/mahasiswa/status'), 1500)
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Terjadi kesalahan sistem saat mengirim data.'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap');


.bg-page-custom {
  font-family: 'Plus Jakarta Sans', sans-serif !important;
}
.min-height-page { min-height: calc(100vh - 64px); }

.border-custom {
  border: 1px solid #E0F2F1 !important;
}

.border-custom-btn {
  background-color: #004D40 !important;
  color: #CCFF90 !important;
}

.border-light {
  border-color: #ECEFF1 !important;
}

.leading-tight {
  line-height: 1.3 !important;
}

:deep(.custom-field .v-field) {
  border-radius: 12px !important;
}

/* Menghilangkan trigger bawaan browser yang berantakan & menggantinya dengan gaya minimalis premium */
.custom-time-picker :deep(input[type="time"]::-webkit-calendar-picker-indicator) {
  background: transparent;
  bottom: 0;
  color: transparent;
  cursor: pointer;
  height: auto;
  left: 0;
  position: absolute;
  right: 0;
  top: 0;
  width: auto;
}
</style>