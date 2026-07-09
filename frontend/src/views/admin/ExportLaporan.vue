<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <!-- 📄 HEADER -->
    <div class="mb-6 text-center text-md-left">
      <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">Export Laporan Final</h1>
      <p class="text-body-2 text-grey-darken-1">
        Cetak dan unduh rekapitulasi daftar asisten dosen yang telah dinyatakan "Diterima" pada semester ini.
      </p>
    </div>

    <!-- 📊 PANEL FORM EXPORT PREMIUM -->
    <v-row justify="center" class="mt-4">
      <v-col cols="12" sm="10" md="6" lg="5">
        <v-card class="pa-8 rounded-xl border-custom bg-white elevation-0 text-center">
          
          <!-- Ikon Ilustrasi Top -->
          <v-avatar color="teal-lighten-5" size="70" class="mb-4">
            <v-icon color="teal-darken-4" size="32">mdi-file-chart-outline</v-icon>
          </v-avatar>
          
          <h3 class="text-h6 font-weight-bold text-grey-darken-4 mb-1">Format & Parameter Dokumen</h3>
          <p class="text-caption text-grey-darken-1 mb-6">Tentukan mata kuliah serta ekstensi file keluaran yang diinginkan.</p>

          <!-- 📢 ALERT STATE LOGIC -->
          <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
            {{ errorMessage }}
          </v-alert>

          <v-alert 
            v-if="notFound" 
            type="warning" 
            variant="tonal"
            class="mb-4 rounded-lg text-left text-body-2"
            density="comfortable"
          >
            <v-icon start>mdi-alert-circle-outline</v-icon>
            Tidak ada data kandidat yang berstatus "Diterima" untuk lowongan ini.
          </v-alert>

          <v-alert 
            v-if="berhasil" 
            type="success" 
            variant="tonal"
            class="mb-4 rounded-lg text-left text-body-2"
            density="comfortable"
          >
            <v-icon start>mdi-check-circle-outline</v-icon>
            Laporan berhasil diproses! Unduhan file Anda akan dimulai secara otomatis.
          </v-alert>

          <!-- ⚙️ INPUT SELECT COMPONENTS -->
          <div class="text-left">
            <span class="text-caption font-weight-bold text-teal-darken-4 d-block mb-1">Mata Kuliah / Lowongan</span>
            <v-select
              v-model="selectedLowongan"
              :items="lowonganOptions"
              item-title="nama"
              item-value="id"
              label="Pilih Mata Kuliah Asdos"
              variant="outlined"
              color="teal-darken-4"
              prepend-inner-icon="mdi-briefcase-search-outline"
              class="mb-3"
              hide-details="auto"
            />

            <v-alert type="info" variant="tonal" class="mb-6 rounded-lg text-body-2" density="comfortable">
              <v-icon start>mdi-information-outline</v-icon>
              Laporan akan diunduh dalam format <strong>CSV</strong>.
            </v-alert>
          </div>

          <!-- 📥 BUTTON TRIGGER -->
          <v-btn
            color="teal-darken-4"
            block
            size="large"
            prepend-icon="mdi-download"
            :loading="loading"
            :disabled="!selectedLowongan"
            @click="handleExport"
            class="text-capitalize font-weight-bold rounded-pill border-custom-btn"
            elevation="0"
            height="48"
          >
            Unduh Dokumen Laporan
          </v-btn>
          
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { lowongan, lamaran } from '../../api/axios'

const lowonganOptions = ref([])
const selectedLowongan = ref(null)

const loading = ref(false)
const notFound = ref(false)
const berhasil = ref(false)
const errorMessage = ref('')

const dataKandidatDiterima = ref([])

onMounted(async () => {
  try {
    const [lowRes, lamRes] = await Promise.all([
      lowongan.getAll(),
      lamaran.getAll(),
    ])
    lowonganOptions.value = lowRes.data.map(l => ({
      id: l.idLowongan,
      nama: l.penawaran?.mataKuliah?.namaMatkul || '-',
    }))
    dataKandidatDiterima.value = lamRes.data
      .filter(l => l.statusLamaran === 'diterima')
      .map(l => ({
        lowonganId: l.lowongan?.idLowongan,
        nama: l.mahasiswa?.user?.nama || '-',
        nim: 'MHS-' + String(l.mahasiswa?.idUser || '').padStart(3, '0'),
      }))
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal memuat data.'
  }
})

function handleExport() {
  notFound.value = false
  berhasil.value = false

  if (!selectedLowongan.value) return

  loading.value = true

  setTimeout(() => {
    const hasil = dataKandidatDiterima.value.filter(
      (k) => k.lowonganId === selectedLowongan.value
    )
    if (hasil.length === 0) {
      notFound.value = true
    } else {
      const csv = ['Nama,NIM', ...hasil.map(k => `${k.nama},${k.nim}`)].join('\n')
      const blob = new Blob([csv], { type: 'text/csv' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `laporan_asdos_${selectedLowongan.value}.csv`
      a.click()
      URL.revokeObjectURL(url)
      berhasil.value = true
    }
    loading.value = false
  }, 500)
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

:deep(.v-field) {
  border-radius: 12px !important;
}
</style>