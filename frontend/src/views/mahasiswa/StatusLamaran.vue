<script setup>
import { ref, computed, onMounted } from 'vue'
import { mahasiswa } from '../../api/axios'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const idMahasiswa = user.idUser

const lamaranList = ref([])
const loading = ref(true)
const errorMessage = ref('')

const statusMap = {
  menunggu: 'Menunggu Verifikasi',
  'menunggu verifikasi': 'Menunggu Verifikasi',
  'menunggu_seleksi': 'Menunggu Seleksi',
  diterima: 'Diterima',
  ditolak: 'Ditolak Verifikasi',
  tidak_lolos: 'Tidak Lolos',
}

onMounted(async () => {
  try {
    const res = await mahasiswa.getLamaran(idMahasiswa)
    lamaranList.value = res.data.map(l => ({
      id: l.idLamaran,
      matkul: l.lowongan?.penawaran?.mataKuliah?.namaMatkul || '-',
      dosen: l.lowongan?.penawaran?.dosen?.nama || '-',
      tanggalDaftar: l.tanggalDaftar ? new Date(l.tanggalDaftar).toLocaleDateString('id-ID') : '-',
      status: statusMap[l.statusLamaran?.toLowerCase()] || l.statusLamaran || '-',
      nilaiKHS: l.nilaiMatkul || 0,
      hariWaktu: l.jadwalHari ? `${l.jadwalHari}, ${l.jadwalJamMulai || ''} - ${l.jadwalJamSelesai || ''}` : '-',
      dokumenKHS: l.dokumenKhs || '-',
      dokumenKRS: l.dokumenKrs || '-',
      catatan: '',
      alasanTolak: l.alasanPenolakan || '',
    }))
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal memuat data lamaran.'
  } finally {
    loading.value = false
  }
})

// ===== Pemetaan Warna Soft Pastel Premium & Ikon Pendukung =====
function statusConfig(status) {
  const map = {
    'Menunggu Verifikasi': { color: '#B45309', icon: 'mdi-clock-outline', bg: '#FEF3C7' }, // Amber Pastel
    'Menunggu Seleksi': { color: '#1D4ED8', icon: 'mdi-timer-sand', bg: '#DBEAFE' },     // Biru Pastel
    'Diterima': { color: '#064E3B', icon: 'mdi-check-circle-outline', bg: '#D1FAE5' },     // Hijau Emerald Pastel
    'Ditolak Verifikasi': { color: '#991B1B', icon: 'mdi-close-circle-outline', bg: '#FEE2E2' },   // Merah Pastel
    'Tidak Lolos': { color: '#991B1B', icon: 'mdi-close-circle-outline', bg: '#FEE2E2' },
  }
  return map[status] || { color: '#374151', icon: 'mdi-help-circle-outline', bg: '#F3F4F6' }
}

// ===== Logika Progress Tracking Alur Pendaftaran =====
function buildProgressSteps(lamaran) {
  const steps = [
    {
      title: 'Formulir Dikirim',
      desc: `Data pendaftaran berhasil masuk sistem - ${lamaran.tanggalDaftar}`,
    },
    {
      title: 'Verifikasi Berkas Administratif',
      desc: 'Pengecekan kesesuaian nilai KHS & KRS asli oleh Admin',
    },
    {
      title: 'Review Seleksi Dosen Pengampu',
      desc: 'Evaluasi rekam jejak akademis dan ketersediaan kelas oleh Dosen',
    },
    {
      title: 'Pengumuman Hasil Akhir',
      desc: 'Status penetapan akhir kelayakan asisten praktik di sistem',
    },
  ]

  const tahapSelesaiPerStatus = {
    'Menunggu Verifikasi': 1,
    'Menunggu Seleksi': 2,
    'Diterima': 4,
    'Tidak Lolos': 4,
    'Ditolak Verifikasi': 2,
  }

  const jumlahSelesai = tahapSelesaiPerStatus[lamaran.status] || 1
  const berhentiKarenaTolak = lamaran.status === 'Ditolak Verifikasi' || lamaran.status === 'Tidak Lolos'

  return steps.map((step, index) => {
    const nomorTahap = index + 1
    let state = 'pending'

    if (nomorTahap < jumlahSelesai) {
      state = 'done'
    } else if (nomorTahap === jumlahSelesai) {
      state = berhentiKarenaTolak ? 'rejected' : 'done'
    } else if (nomorTahap === jumlahSelesai + 1 && !berhentiKarenaTolak) {
      state = 'current'
    }

    return { ...step, state }
  })
}

function dotColor(state) {
  if (state === 'done') return '#004D40'       // Hijau Botol ASDOSHUB
  if (state === 'current') return '#B45309'    // Amber Alert
  if (state === 'rejected') return '#991B1B'   // Merah Error
  return '#BDBDBD'                             // Abu-abu Pending
}

// ===== State Pengendali Modal Pop-up =====
const dialog = ref(false)
const selectedLamaran = ref(null)

const progressSteps = computed(() =>
  selectedLamaran.value ? buildProgressSteps(selectedLamaran.value) : []
)

function bukaRiwayat(lamaran) {
  selectedLamaran.value = lamaran
  dialog.value = true
}

function previewDokumen(namaFile) {
  alert(`Membuka berkas dokumen: ${namaFile}`)
}
</script>

<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    <v-progress-linear v-if="loading" indeterminate color="teal-darken-4" class="mb-4 rounded-lg" />

    <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
      {{ errorMessage }}
    </v-alert>

    <!-- 📄 HEADER HALAMAN -->
    <div class="mb-6">
      <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">Status Lamaran Saya</h1>
      <p class="text-body-2 text-grey-darken-1">
        Pantau real-time perkembangan tahapan seleksi berkas asisten dosen yang sudah kamu ajukan.
      </p>
    </div>

    <!-- 🗂️ BARIS KARTU RIWAYAT LAMARAN -->
    <div v-if="lamaranList.length > 0">
      <v-card
        v-for="lamaran in lamaranList"
        :key="lamaran.id"
        class="pa-5 mb-4 rounded-xl border-custom bg-white elevation-0 transition-card d-flex align-center justify-space-between flex-wrap ga-4"
        @click="bukaRiwayat(lamaran)"
      >
        <!-- Informasi Kiri -->
        <div class="d-flex align-center ga-4 flex-wrap">
          <v-avatar :style="{ backgroundColor: statusConfig(lamaran.status).bg }" size="48" class="rounded-lg">
            <v-icon :icon="statusConfig(lamaran.status).icon" :color="statusConfig(lamaran.status).color" size="24" />
          </v-avatar>
          <div>
            <h3 class="text-subtitle-1 font-weight-bold text-grey-darken-4 mb-0.5">
              {{ lamaran.matkul }}
            </h3>
            <p class="text-body-2 text-grey-darken-1 font-weight-medium mb-0">
              <v-icon size="14" class="mr-1 mt-n0.5">mdi-account-tie</v-icon>{{ lamaran.dosen }}
              <span class="mx-2 text-grey-lighten-1">•</span>
              <v-icon size="14" class="mr-1 mt-n0.5">mdi-calendar-edit</v-icon>Didaftarkan: <span class="text-grey-darken-3">{{ lamaran.tanggalDaftar }}</span>
            </p>
          </div>
        </div>

        <!-- Tag Status Kanan (Soft Pastel) -->
        <div class="d-flex align-center">
          <v-chip
            :style="{ backgroundColor: statusConfig(lamaran.status).bg, color: statusConfig(lamaran.status).color }"
            variant="flat"
            size="comfortable"
            class="font-weight-bold px-4 rounded-lg text-body-2"
          >
            {{ lamaran.status }}
          </v-chip>
        </div>
      </v-card>
    </div>

    <!-- ⚠️ JIKA DATA KOSONG -->
    <v-alert 
      v-else 
      type="info" 
      variant="tonal" 
      color="teal-darken-4"
      class="bg-teal-lighten-5 rounded-xl border-custom pa-5"
    >
      Kamu belum pernah mendaftar lowongan asdos manapun saat ini.
    </v-alert>

    <!-- 🗳️ MODAL DETAIL POP-UP (UPGRADED & LEBIH LEBAR) -->
    <v-dialog v-model="dialog" max-width="640" transition="dialog-bottom-transition">
      <v-card v-if="selectedLamaran" class="pa-6 rounded-xl border-custom" style="max-height: 88vh; overflow-y: auto;">
        
        <!-- Header Pop-up -->
        <div class="d-flex justify-space-between align-center mb-4">
          <h3 class="text-h6 font-weight-bold text-grey-darken-4">Detail Formulir Pendaftaran</h3>
          <v-btn icon="mdi-close" variant="text" color="grey-darken-1" size="small" @click="dialog = false" />
        </div>

        <v-divider class="mb-4" />

        <!-- Kotak Informasi Utama (Matkul & Dosen Terbaca Jelas) -->
        <v-card class="pa-4 mb-5 rounded-xl bg-teal-lighten-5 border-custom-inner" elevation="0">
         <!-- 🛑 PASTI MUNCUL: Menggunakan struktur paling dasar -->
<div 
  class="pa-4 mb-5 rounded-xl d-flex align-center" 
  style="background-color: #E0F2F1 !important; border: 1px solid #B2DFDB !important;"
>
  <div style="width: 42px; height: 42px; background-color: #004D40; border-radius: 8px; display: flex; align-items: center; justify-content: center; margin-right: 12px;">
    <span style="color: white; font-size: 18px;">📚</span>
  </div>
  
  <div style="flex-grow: 1;">
    <!-- Teks dipaksa muncul dengan style inline yang sangat spesifik -->
    <h4 style="margin: 0; font-size: 16px; font-weight: 700; color: #004D40 !important;">
      {{ selectedLamaran.matkul }}
    </h4>
    <p style="margin: 0; font-size: 14px; color: #374151 !important; font-weight: 500;">
      {{ selectedLamaran.dosen }}
    </p>
  </div>
</div>
        </v-card>

        <!-- Informasi Nilai & Waktu -->
        <v-row class="mb-2">
          <v-col cols="12" sm="6">
            <p class="text-caption font-weight-bold text-grey-darken-1 mb-1">NILAI KHS TERKUNCI</p>
            <p class="text-h5 font-weight-bold text-teal-darken-4 mb-0">{{ selectedLamaran.nilaiKHS.toFixed(1) }}</p>
          </v-col>
          <v-col cols="12" sm="6">
            <p class="text-caption font-weight-bold text-grey-darken-1 mb-1">HARI & WAKTU LUANG</p>
            <p class="text-body-1 font-weight-bold text-grey-darken-4 d-flex align-center mb-0">
              <v-icon icon="mdi-clock-time-four-outline" size="18" color="teal-darken-4" class="mr-1.5" />
              {{ selectedLamaran.hariWaktu }}
            </p>
          </v-col>
        </v-row>

        <!-- Lampiran Dokumen Berkas -->
        <p class="text-caption font-weight-bold text-grey-darken-1 mt-4 mb-2">DOKUMEN TERLAMPIR</p>
        <div class="d-flex align-center justify-space-between px-4 py-3 mb-2 rounded-xl bg-grey-lighten-4 border-light">
          <div class="d-flex align-center">
            <v-icon icon="mdi-file-pdf-box" color="red-darken-2" size="24" class="mr-2" />
            <span class="text-body-2 font-weight-medium text-grey-darken-4">{{ selectedLamaran.dokumenKHS }}</span>
          </div>
          <v-btn variant="flat" size="small" color="white" class="text-teal-darken-4 font-weight-bold rounded-lg border-custom" @click="previewDokumen(selectedLamaran.dokumenKHS)">
            Preview
          </v-btn>
        </div>
        <div class="d-flex align-center justify-space-between px-4 py-3 mb-4 rounded-xl bg-grey-lighten-4 border-light">
          <div class="d-flex align-center">
            <v-icon icon="mdi-file-pdf-box" color="red-darken-2" size="24" class="mr-2" />
            <span class="text-body-2 font-weight-medium text-grey-darken-4">{{ selectedLamaran.dokumenKRS }}</span>
          </div>
          <v-btn variant="flat" size="small" color="white" class="text-teal-darken-4 font-weight-bold rounded-lg border-custom" @click="previewDokumen(selectedLamaran.dokumenKRS)">
            Preview
          </v-btn>
        </div>

        <!-- Catatan Tambahan Mahasiswa -->
        <template v-if="selectedLamaran.catatan">
          <p class="text-caption font-weight-bold text-grey-darken-1 mb-2">CATATAN TAMBAHAN KAMU</p>
          <v-textarea
            :model-value="selectedLamaran.catatan"
            variant="outlined"
            density="comfortable"
            rows="2"
            readonly
            color="teal-darken-4"
            class="mb-4 rounded-xl"
          />
        </template>

        <!-- Pesan Alasan Penolakan -->
        <v-alert
          v-if="selectedLamaran.alasanTolak"
          type="error"
          variant="flat"
          style="background-color: #FEE2E2 !important; color: #991B1B !important;"
          class="mb-4 rounded-xl font-weight-medium text-body-2"
        >
          <template #prepend>
            <v-icon icon="mdi-alert-circle-outline" class="mr-2" />
          </template>
          <strong>Alasan Penolakan:</strong> {{ selectedLamaran.alasanTolak }}
        </v-alert>

        <v-divider class="mb-4" />

        <!-- 📍 PROGRESS TRACKING TIMELINE -->
        <p class="text-caption font-weight-bold text-grey-darken-1 mb-4">STATUS PROGRESS TRACKING</p>

        <div class="timeline">
          <div v-for="(step, index) in progressSteps" :key="index" class="timeline-item">
            <div class="timeline-dot-wrapper">
              <span class="timeline-dot" :style="{ backgroundColor: dotColor(step.state) }" />
              <span v-if="index < progressSteps.length - 1" class="timeline-line" />
            </div>
            <div class="timeline-content">
              <p
                class="text-body-2 font-weight-bold mb-0"
                :style="{ color: step.state === 'pending' ? '#9E9E9E' : '#212121' }"
              >
                {{ step.title }}
                <v-icon v-if="step.state === 'rejected'" icon="mdi-close-circle" color="red-darken-2" size="14" class="ml-1" />
              </p>
              <p class="text-caption text-grey-darken-1 mb-0">{{ step.desc }}</p>
            </div>
          </div>
        </div>

      </v-card>
    </v-dialog>
  </v-container>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap');

.bg-page-custom {
  font-family: 'Plus Jakarta Sans', sans-serif !important;
}
.min-height-page { min-height: calc(100vh - 64px); }

.border-custom {
  border: 1px solid #E0F2F1 !important;
}
.border-custom-inner {
  border: 1px solid #B2DFDB !important;
}
.border-light {
  border: 1px solid #E0E0E0 !important;
}

.transition-card {
  cursor: pointer;
  border-color: #ECECE8 !important;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.transition-card:hover {
  transform: translateX(4px);
  box-shadow: 0 8px 25px rgba(0, 77, 64, 0.05) !important;
  border-color: #B2DFDB !important;
}

/* Styling Mandiri Komponen Alur Lacak */
.timeline {
  padding-left: 6px;
}
.timeline-item {
  display: flex;
  gap: 16px;
}
.timeline-dot-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 12px;
}
.timeline-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  flex-shrink: 0;
  transition: background-color 0.3s ease;
}
.timeline-line {
  width: 2px;
  flex: 1;
  background-color: #E0E0E0;
  min-height: 36px;
}
.timeline-content {
  padding-bottom: 22px;
}
</style>