<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <div class="d-flex flex-wrap align-center justify-space-between mb-6 ga-4">
      <div>
        <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">Daftar Lowongan Asdos</h1>
        <p class="text-body-2 text-grey-darken-1">
          Pilih lowongan yang sesuai dengan kompetensi mata kuliah akademik yang kamu kuasai.
        </p>
      </div>

      <v-text-field
        v-model="search"
        placeholder="Cari mata kuliah..."
        prepend-inner-icon="mdi-magnify"
        style="max-width: 320px"
        hide-details
        density="comfortable"
        variant="outlined"
        color="teal-darken-4"
        class="bg-white rounded-lg overflow-hidden custom-search"
      />
    </div>

    <v-progress-linear v-if="loading" indeterminate color="teal-darken-4" class="mb-4 rounded-lg" />

    <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
      {{ errorMessage }}
    </v-alert>

    <v-row>
      <v-col 
        v-for="lowongan in filteredList" 
        :key="lowongan.id" 
        cols="12" 
        md="6" 
        lg="4"
      >
        <v-card class="pa-6 h-100 d-flex flex-column rounded-xl border-custom bg-white elevation-0 transition-card">
          
          <div class="d-flex justify-space-between align-center mb-4">
            <v-chip 
              :color="lowongan.terisi >= lowongan.kuota ? 'red-darken-3' : 'teal-darken-3'" 
              :class="lowongan.terisi >= lowongan.kuota ? 'bg-red-lighten-5' : 'bg-teal-lighten-5'"
              size="small" 
              variant="flat"
              class="font-weight-bold px-3 rounded-lg"
            >
              {{ lowongan.terisi >= lowongan.kuota ? 'Kuota Penuh' : lowongan.status }}
            </v-chip>
            <span class="text-caption font-weight-medium text-grey-darken-1">
              Batas Akhir: <strong class="text-grey-darken-3">{{ lowongan.tanggalTutup }}</strong>
            </span>
          </div>

          <h3 class="text-h6 font-weight-bold text-grey-darken-4 mb-1 leading-tight">
            {{ lowongan.matkul }}
          </h3>
          <p class="text-body-2 text-grey-darken-1 mb-4 font-weight-medium">
            <v-icon size="14" class="mr-1 mt-n0.5">mdi-account-tie</v-icon> {{ lowongan.dosen }}
          </p>

          <v-divider class="border-light mb-4" />

          <div class="d-flex align-center ga-3 mb-2">
            <v-avatar color="teal-lighten-5" size="28">
              <v-icon size="16" color="teal-darken-4">mdi-account-group-outline</v-icon>
            </v-avatar>
            <span class="text-body-2 text-grey-darken-3 font-weight-medium">
              Sisa Kuota: <strong>{{ lowongan.terisi }} / {{ lowongan.kuota }} Mahasiswa</strong>
            </span>
          </div>

          <div class="d-flex align-center ga-3 mb-2">
            <v-avatar color="teal-lighten-5" size="28">
              <v-icon size="16" color="teal-darken-4">mdi-school-outline</v-icon>
            </v-avatar>
            <span class="text-body-2 text-grey-darken-3 font-weight-medium">
              Syarat Nilai Batas Minimal: <strong class="text-teal-darken-4">{{ lowongan.syaratNilai }}</strong>
            </span>
          </div>

          <div class="d-flex align-center ga-3 mb-5">
            <v-avatar color="amber-lighten-5" size="28">
              <v-icon size="16" color="amber-darken-4">mdi-clock-time-four-outline</v-icon>
            </v-avatar>
            <span class="text-body-2 text-grey-darken-3 font-weight-medium">
              Jadwal Kelas: <span class="text-grey-darken-4">{{ lowongan.jadwal }}</span>
            </span>
          </div>

          <v-spacer />

         <v-btn 
         
          :color="lowongan.terisi >= lowongan.kuota ? 'grey-darken-1' : 'teal-darken-4'" 
          :disabled="lowongan.terisi >= lowongan.kuota"
          :to="`/mahasiswa/lowongan/${lowongan.id}`"
          block 
          size="large"
          append-icon="mdi-arrow-right"
          class="text-capitalize font-weight-bold rounded-pill border-custom-btn"
          elevation="0"
          height="46"
          >
            {{ lowongan.terisi >= lowongan.kuota ? 'Pendaftaran Ditutup' : 'Lihat & Daftar Sekarang' }}
          </v-btn>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { mahasiswa } from '../../api/axios'

const lowonganList = ref([])
const loading = ref(true)
const search = ref('')
const errorMessage = ref('')

onMounted(async () => {
  try {
    const res = await mahasiswa.getLowonganAktif()
    lowonganList.value = res.data.map(l => ({
      id: l.idLowongan,
      matkul: l.penawaran?.mataKuliah?.namaMatkul || '-',
      dosen: l.penawaran?.dosen?.nama || '-',
      kuota: l.kuota || 0,
      terisi: l.terisi || 0,
      syaratNilai: l.syaratNilaiMinimum || 0,
      jadwal: l.penawaran?.hari ? `${l.penawaran.hari}` : '-',
      status: l.status === 'dibuka' ? 'Dibuka' : 'Ditutup',
      tanggalTutup: l.tanggalTutup || '-',
    }))
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal memuat daftar lowongan.'
  } finally {
    loading.value = false
  }
})

const filteredList = computed(() => {
  if (!search.value) return lowonganList.value
  return lowonganList.value.filter((l) =>
    l.matkul.toLowerCase().includes(search.value.toLowerCase())
  )
})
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

.transition-card {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.transition-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 77, 64, 0.06) !important;
  border-color: #B2DFDB !important;
}

:deep(.custom-search .v-field) {
  border-radius: 12px !important;
}
</style>