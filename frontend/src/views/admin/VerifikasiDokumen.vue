<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <!-- 📄 HEADER -->
    <div class="mb-6">
      <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">Verifikasi Dokumen Pendaftaran</h1>
      <p class="text-body-2 text-grey-darken-1">
        Periksa validitas data inputan mahasiswa dengan bukti fisik dokumen KHS/KRS yang diunggah sebelum diserahkan ke dosen.
      </p>
    </div>

    <v-progress-linear v-if="loading" indeterminate color="teal-darken-4" class="mb-4 rounded-lg" />

    <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
      {{ errorMessage }}
    </v-alert>

    <!-- 🗂️ LIST CARD VERIFIKASI PENDING -->
    <v-row>
      <v-col 
        v-for="item in lamaranPending.filter((l) => l.status === 'Menunggu Verifikasi')"
        :key="item.id"
        cols="12"
      >
        <v-card class="pa-6 rounded-xl border-custom bg-white elevation-0 mb-2">
          
          <!-- Bagian Atas: Info Pelamar -->
          <div class="d-flex flex-wrap justify-space-between align-center mb-4 ga-3">
            <div class="d-flex align-center">
              <v-avatar color="teal-lighten-5" size="44" class="mr-3">
                <v-icon color="teal-darken-4">mdi-account-badge-outline</v-icon>
              </v-avatar>
              <div>
                <h3 class="text-h6 font-weight-bold text-grey-darken-4">{{ item.nama }}</h3>
                <span class="text-caption font-weight-bold text-teal-darken-4 bg-teal-lighten-5 px-2 py-0.5 rounded">
                  NIM: {{ item.nim }}
                </span>
              </div>
            </div>
            
            <div class="text-right">
              <span class="text-caption text-grey-darken-1 d-block mb-1">Posisi Lowongan</span>
              <v-chip color="teal-darken-4" class="bg-teal-lighten-5 font-weight-bold" size="small">
                {{ item.matkul }}
              </v-chip>
            </div>
          </div>

          <v-divider class="border-light mb-4" />

          <!-- Bagian Tengah: Komparasi Data Akademik & Berkas -->
          <v-row>
            <!-- Kolom Kiri: Parameter Validasi -->
            <v-col cols="12" md="6" class="py-0 border-right-custom">
              <div class="mb-3">
                <span class="text-caption text-grey-darken-1 d-block mb-0.5">Kualifikasi Nilai Mata Kuliah</span>
                <p class="text-body-2 font-weight-bold text-grey-darken-4">
                  ★ {{ item.nilaiMatkul }} <span class="text-grey-darken-1 font-weight-medium">(Syarat Min. {{ item.syaratNilai }})</span>
                </p>
              </div>

              <v-row class="mb-1">
                <v-col cols="12" sm="6" class="py-1">
                  <span class="text-caption text-grey-darken-1 d-block">Jadwal Kuliah Mahasiswa</span>
                  <div class="text-body-2 font-weight-semibold text-grey-darken-4 mt-0.5">
                    <v-icon size="14" color="teal-darken-2" class="mr-1">mdi-calendar-user</v-icon>
                    {{ item.jadwalKuliah }}
                  </div>
                </v-col>
                <v-col cols="12" sm="6" class="py-1">
                  <span class="text-caption text-grey-darken-1 d-block">Jadwal Penugasan Asdos</span>
                  <div class="text-body-2 font-weight-semibold text-grey-darken-4 mt-0.5">
                    <v-icon size="14" color="amber-darken-3" class="mr-1">mdi-clock-alert-outline</v-icon>
                    {{ item.jadwalAsdos }}
                  </div>
                </v-col>
              </v-row>
            </v-col>

            <!-- Kolom Kanan: Unduh Berkas Penguat -->
            <v-col cols="12" md="6" class="py-0 pl-md-6">
              <span class="text-caption text-grey-darken-1 d-block mb-2">Dokumen Pendukung Hasil Upload</span>
              <div class="d-flex flex-column ga-2">
                <v-btn 
                  variant="outlined" 
                  size="small" 
                  prepend-icon="mdi-file-pdf-box" 
                  color="red-darken-4" 
                  class="text-capitalize rounded-lg justify-start font-weight-medium bg-red-lighten-5"
                  flat
                >
                  Lihat KHS: {{ item.dokumenKHS }}
                </v-btn>
                <v-btn 
                  variant="outlined" 
                  size="small" 
                  prepend-icon="mdi-file-pdf-box" 
                  color="teal-darken-4" 
                  class="text-capitalize rounded-lg justify-start font-weight-medium bg-teal-lighten-5"
                  flat
                >
                  Lihat KRS: {{ item.dokumenKRS }}
                </v-btn>
              </div>
            </v-col>
          </v-row>

          <v-divider class="border-light my-4" />

          <!-- Bagian Bawah: Tombol Keputusan -->
          <div class="d-flex ga-3">
            <v-btn 
              color="red-darken-4" 
              variant="flat" 
              prepend-icon="mdi-close-circle-outline" 
              @click="bukaTolak(item)"
              class="text-capitalize font-weight-bold rounded-pill px-5 bg-red-lighten-5"
              elevation="0"
            >
              Tolak Berkas
            </v-btn>
            <v-spacer />
            <v-btn 
              color="teal-darken-4" 
              prepend-icon="mdi-check-circle-outline" 
              @click="setujui(item)"
              class="text-capitalize font-weight-bold rounded-pill px-6 border-custom-btn"
              elevation="0"
            >
              Setujui & Loloskan
            </v-btn>
          </div>

        </v-card>
      </v-col>
    </v-row>

    <!-- 📢 STATE JIKA SEMUA BERKAS KOSONG -->
    <v-alert
      v-if="lamaranPending.filter((l) => l.status === 'Menunggu Verifikasi').length === 0"
      type="info"
      color="teal-darken-4"
      variant="tonal"
      class="rounded-xl mt-4 font-weight-medium"
    >
      <v-icon start>mdi-information-outline</v-icon>
      Luar biasa! Tidak ada antrean dokumen berkas lamaran mahasiswa yang menunggu verifikasi saat ini.
    </v-alert>

    <!-- 📑 MODAL DIALOG ALASAN PENOLAKAN PREMIUM -->
    <v-dialog v-model="dialogTolak" max-width="450" persistent>
      <v-card class="pa-6 bg-page-custom rounded-xl" elevation="0">
        <div class="d-flex align-center mb-4">
          <v-avatar color="red-lighten-5" class="mr-3" size="40">
            <v-icon color="red-darken-4">mdi-alert-circle-outline</v-icon>
          </v-avatar>
          <div>
            <h3 class="text-h6 font-weight-bold text-red-darken-4">Alasan Penolakan Berkas</h3>
            <p class="text-caption text-grey-darken-1">Alasan ini akan dikirim otomatis ke email mahasiswa.</p>
          </div>
        </div>

        <div class="py-2">
          <v-textarea
            v-model="alasanPenolakan"
            label="Tulis rincian ketidaksesuaian dokumen..."
            variant="outlined"
            color="red-darken-3"
            rows="3"
            hide-details="auto"
            class="rounded-lg"
          />
        </div>

        <div class="d-flex ga-3 mt-4">
          <v-btn variant="text" color="grey-darken-2" class="text-capitalize rounded-pill font-weight-bold px-4" @click="dialogTolak = false">Batal</v-btn>
          <v-spacer />
          <v-btn 
            color="red-darken-4" 
            class="text-capitalize rounded-pill font-weight-bold px-6 text-white" 
            elevation="0" 
            @click="konfirmasiTolak"
          >
            Tolak Lamaran
          </v-btn>
        </div>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { admin } from '../../api/axios'

const lamaranList = ref([])
const loading = ref(true)
const errorMessage = ref('')

const dialogTolak = ref(false)
const selectedItem = ref(null)
const alasanPenolakan = ref('')

const statusMap = {
  menunggu: 'Menunggu Verifikasi',
  'menunggu verifikasi': 'Menunggu Verifikasi',
}

onMounted(async () => {
  try {
    const res = await admin.getLamaran()
    lamaranList.value = res.data.map(l => ({
      id: l.idLamaran,
      nama: l.mahasiswa?.user?.nama || '-',
      nim: 'MHS-' + String(l.mahasiswa?.idUser || '').padStart(3, '0'),
      matkul: l.lowongan?.penawaran?.mataKuliah?.namaMatkul || '-',
      nilaiMatkul: l.nilaiMatkul || 0,
      syaratNilai: l.lowongan?.syaratNilaiMinimum || 0,
      jadwalKuliah: l.jadwalHari ? `${l.jadwalHari} ${l.jadwalJamMulai || ''}-${l.jadwalJamSelesai || ''}` : '-',
      jadwalAsdos: l.lowongan?.penawaran?.hari || '-',
      dokumenKHS: l.dokumenKhs || '-',
      dokumenKRS: l.dokumenKrs || '-',
      status: statusMap[l.statusLamaran?.toLowerCase()] || l.statusLamaran || '-',
      _raw: l,
    }))
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal memuat data lamaran.'
  } finally {
    loading.value = false
  }
})

const lamaranPending = computed(() => lamaranList.value)

async function setujui(item) {
  if (item.nilaiMatkul < item.syaratNilai) {
    await admin.verifikasiLamaran(item.id, { status: 'ditolak', alasan: 'Nilai tidak memenuhi syarat minimum.' })
    item.status = 'Ditolak Verifikasi'
    return
  }

  const hariKuliah = item.jadwalKuliah.split(' ')[0]
  if (hariKuliah === item.jadwalAsdos) {
    await admin.verifikasiLamaran(item.id, { status: 'ditolak', alasan: 'Jadwal kuliah bertabrakan.' })
    item.status = 'Ditolak Verifikasi'
    return
  }

  try {
    await admin.verifikasiLamaran(item.id, { status: 'menunggu_seleksi', alasan: null })
    item.status = 'Menunggu Seleksi'
  } catch (err) {
    console.error('Gagal verifikasi:', err)
  }
}

function bukaTolak(item) {
  selectedItem.value = item
  alasanPenolakan.value = ''
  dialogTolak.value = true
}

async function konfirmasiTolak() {
  if (!alasanPenolakan.value) return
  try {
    await admin.verifikasiLamaran(selectedItem.value.id, { status: 'ditolak', alasan: alasanPenolakan.value })
    selectedItem.value.status = 'Ditolak Verifikasi'
    dialogTolak.value = false
  } catch (err) {
    console.error('Gagal menolak:', err)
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

@media (min-width: 960px) {
  .border-right-custom {
    border-right: 1px solid #E0F2F1 !important;
  }
}

:deep(.v-field) {
  border-radius: 12px !important;
}
</style>