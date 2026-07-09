<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <div class="d-flex flex-wrap align-center justify-space-between mb-8 ga-4">
      <div>
        <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">Kelola Lowongan Asdos</h1>
        <p class="text-body-2 text-grey-darken-1">
          Pantau kuota, ubah status pendaftaran, atau buat lowongan baru untuk mata kuliah Anda.
        </p>
      </div>
      <v-btn 
        color="teal-darken-4" 
        prepend-icon="mdi-plus" 
        to="/dosen/lowongan/baru"
        class="text-capitalize px-6 rounded-pill font-weight-bold border-custom-btn"
        elevation="0"
        height="46"
      >
        Buat Lowongan
      </v-btn>
    </div>

    <v-progress-linear v-if="loading" indeterminate color="teal-darken-4" class="mb-4 rounded-lg" />

    <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
      {{ errorMessage }}
    </v-alert>

    <v-row class="mb-8">
      <v-col cols="12" sm="4">
        <v-card class="rounded-xl pa-5 bg-white border-custom" elevation="0">
          <div class="d-flex justify-space-between align-center">
            <div>
              <span class="text-body-2 font-weight-medium text-grey-darken-1">Total Lowongan</span>
              <h3 class="text-h4 font-weight-black mt-1 text-teal-darken-4">
                {{ lowonganList.length }}
              </h3>
            </div>
            <v-avatar color="teal-lighten-5" rounded="lg" size="48">
              <v-icon color="teal-darken-4" size="24">mdi-file-document-multiple-outline</v-icon>
            </v-avatar>
          </div>
        </v-card>
      </v-col>

      <v-col cols="12" sm="4">
        <v-card class="rounded-xl pa-5 bg-white border-custom" elevation="0">
          <div class="d-flex justify-space-between align-center">
            <div>
              <span class="text-body-2 font-weight-medium text-grey-darken-1">Total Kebutuhan Asdos</span>
              <h3 class="text-h4 font-weight-black mt-1 text-teal-darken-4">
                {{ lowonganList.reduce((acc, curr) => acc + curr.kuota, 0) }}
              </h3>
            </div>
            <v-avatar color="teal-lighten-5" rounded="lg" size="48">
              <v-icon color="teal-darken-4" size="24">mdi-account-group-outline</v-icon>
            </v-avatar>
          </div>
        </v-card>
      </v-col>

      <v-col cols="12" sm="4">
        <v-card class="rounded-xl pa-5 bg-white border-custom" elevation="0">
          <div class="d-flex justify-space-between align-center">
            <div>
              <span class="text-body-2 font-weight-medium text-grey-darken-1">Pendaftaran Aktif</span>
              <h3 class="text-h4 font-weight-black mt-1 text-teal-darken-4">
                {{ lowonganList.filter(l => l.status === 'Dibuka').length }}
              </h3>
            </div>
            <v-avatar color="green-lighten-5" rounded="lg" size="48">
              <v-icon color="green-darken-3" size="24">mdi-lock-open-variant-outline</v-icon>
            </v-avatar>
          </div>
        </v-card>
      </v-col>
    </v-row>

    <v-card class="rounded-xl border-custom elevation-0 overflow-hidden bg-white">
      <v-data-table 
        :headers="headers" 
        :items="lowonganList" 
        item-value="id"
        class="custom-table"
      >
        <template #item.matkul="{ item }">
          <div class="py-3">
            <span class="text-body-2 font-weight-bold text-grey-darken-4 d-block">{{ item.matkul }}</span>
            <span class="text-caption text-grey-darken-1 font-weight-medium">S1 Informatika</span>
          </div>
        </template>

        <template #item.kuota="{ item }">
          <v-chip size="small" class="font-weight-bold px-4 bg-grey-lighten-4 text-grey-darken-3">
            <v-icon size="14" class="mr-1">mdi-account-multiple</v-icon>
            {{ item.terisi }} / {{ item.kuota }} Orang
          </v-chip>
        </template>

        <template #item.periode="{ item }">
          <div class="text-body-2 text-grey-darken-3 d-flex align-center justify-center">
            <v-icon size="16" color="grey-darken-1" class="mr-1">mdi-calendar-range</v-icon>
            {{ item.tanggalMulai }} — {{ item.tanggalTutup }}
          </div>
        </template>

        <template #item.status="{ item }">
          <v-chip 
            :color="statusColor(item.status)" 
            :class="item.status === 'Dibuka' ? 'bg-green-lighten-5 text-green-darken-4' : 'bg-red-lighten-5 text-red-darken-4'"
            size="small" 
            variant="flat"
            class="font-weight-bold px-4 rounded-pill"
          >
            {{ item.status }}
          </v-chip>
        </template>

        <template #item.aksi="{ item }">
          <div class="d-flex align-center justify-center ga-1">
            <v-btn 
              :to="'/dosen/seleksi/' + item.id"
              icon="mdi-account-search-outline" 
              variant="text" 
              size="small" 
              color="teal-darken-3"
              title="Seleksi Kandidat"
            />
            
            <v-btn 
              icon="mdi-pencil-outline" 
              variant="text" 
              size="small" 
              color="grey-darken-2"
              title="Edit Lowongan"
              @click="editLowongan(item)" 
            />

            <v-btn
              v-if="item.status === 'Dibuka'"
              icon="mdi-lock-outline"
              variant="text"
              size="small"
              color="orange-darken-3"
              title="Tutup Pendaftaran"
              @click="tutupLowongan(item)"
            />

            <v-btn 
              icon="mdi-delete-outline" 
              variant="text" 
              size="small" 
              color="red-darken-3" 
              title="Hapus Lowongan"
              @click="hapusLowongan(item)" 
            />
          </div>
        </template>
      </v-data-table>
    </v-card>

    <!-- ✏️ MODAL EDIT LOWONGAN -->
    <v-dialog v-model="dialogEdit" max-width="500" persistent>
      <v-card class="pa-6 bg-page-custom rounded-xl" elevation="0">
        <div class="d-flex align-center mb-4">
          <v-avatar color="teal-lighten-5" class="mr-3" size="40">
            <v-icon color="teal-darken-4">mdi-pencil-outline</v-icon>
          </v-avatar>
          <div>
            <h3 class="text-h6 font-weight-bold text-teal-darken-4">Edit Lowongan</h3>
            <p class="text-caption text-grey-darken-1">Sesuaikan kuota, syarat nilai, dan periode pendaftaran.</p>
          </div>
        </div>

        <v-alert v-if="errorMessage" type="error" variant="tonal" class="mb-4 rounded-lg">
          {{ errorMessage }}
        </v-alert>

        <div class="py-2">
          <v-text-field v-model.number="editForm.kuota" label="Kuota (Orang)" type="number" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model.number="editForm.syaratNilaiMinimum" label="Syarat Nilai Minimum" type="number" step="0.1" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="editForm.tanggalBuka" label="Tanggal Buka" type="date" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="editForm.tanggalTutup" label="Tanggal Tutup" type="date" variant="outlined" color="teal-darken-4" class="mb-4" hide-details="auto" />
        </div>

        <div class="d-flex ga-3">
          <v-btn variant="text" color="grey-darken-2" class="text-capitalize rounded-pill font-weight-bold px-4" @click="dialogEdit = false">Batal</v-btn>
          <v-spacer />
          <v-btn color="teal-darken-4" class="text-capitalize rounded-pill font-weight-bold px-6 border-custom-btn" elevation="0" @click="simpanEdit">Simpan Perubahan</v-btn>
        </div>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { dosen, lowongan as lowonganApi } from '../../api/axios'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const idDosen = user.idUser

const lowonganList = ref([])
const loading = ref(true)
const errorMessage = ref('')
const dialogEdit = ref(false)
const editForm = ref({
  id: null,
  kuota: 0,
  syaratNilaiMinimum: 0,
  tanggalBuka: '',
  tanggalTutup: '',
})

const headers = [
  { title: 'Mata Kuliah', key: 'matkul', align: 'start', sortable: true },
  { title: 'Kuota Terisi', key: 'kuota', align: 'center' },
  { title: 'Periode Pendaftaran', key: 'periode', align: 'center' },
  { title: 'Status', key: 'status', align: 'center' },
  { title: 'Aksi', key: 'aksi', align: 'center', sortable: false },
]

onMounted(async () => {
  try {
    const res = await dosen.getLowongan(idDosen)
    lowonganList.value = res.data.map(l => ({
      id: l.idLowongan,
      matkul: l.penawaran?.mataKuliah?.namaMatkul || '-',
      kuota: l.kuota || 0,
      terisi: l.terisi || 0,
      tanggalMulai: l.tanggalBuka || '-',
      tanggalTutup: l.tanggalTutup || '-',
      status: l.status === 'dibuka' ? 'Dibuka' : 'Ditutup',
      _raw: l,
    }))
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal memuat data lowongan.'
  } finally {
    loading.value = false
  }
})

function statusColor(status) {
  return status === 'Dibuka' ? 'success' : 'error'
}

function editLowongan(item) {
  errorMessage.value = ''
  editForm.value = {
    id: item.id,
    kuota: item.kuota,
    syaratNilaiMinimum: item._raw?.syaratNilaiMinimum || 0,
    tanggalBuka: item.tanggalMulai || '',
    tanggalTutup: item.tanggalTutup || '',
  }
  dialogEdit.value = true
}

async function simpanEdit() {
  try {
    await lowonganApi.update(editForm.value.id, {
      kuota: editForm.value.kuota,
      syaratNilaiMinimum: editForm.value.syaratNilaiMinimum,
      tanggalBuka: editForm.value.tanggalBuka,
      tanggalTutup: editForm.value.tanggalTutup,
    })
    const idx = lowonganList.value.findIndex(l => l.id === editForm.value.id)
    if (idx >= 0) {
      lowonganList.value[idx].kuota = editForm.value.kuota
      lowonganList.value[idx].tanggalMulai = editForm.value.tanggalBuka
      lowonganList.value[idx].tanggalTutup = editForm.value.tanggalTutup
    }
    dialogEdit.value = false
  } catch (err) {
    errorMessage.value = 'Gagal menyimpan perubahan.'
  }
}

async function tutupLowongan(item) {
  try {
    await lowonganApi.update(item.id, { ...item._raw, status: 'ditutup' })
    item.status = 'Ditutup'
  } catch (err) {
    errorMessage.value = 'Gagal menutup lowongan.'
  }
}

async function hapusLowongan(item) {
  if (confirm(`Hapus lowongan "${item.matkul}"?`)) {
    try {
      await lowonganApi.delete(item.id)
      lowonganList.value = lowonganList.value.filter((l) => l.id !== item.id)
    } catch (err) {
      errorMessage.value = 'Gagal menghapus lowongan.'
    }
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

/* Kustomisasi Header Tabel agar Selaras dengan Mockup */
:deep(.v-data-table-header) {
  background-color: #F4FBF7 !important;
}
:deep(.v-data-table-header th) {
  color: #004D40 !important;
  font-weight: 700 !important;
  font-size: 0.85rem !important;
  text-transform: uppercase !important;
  letter-spacing: 0.5px !important;
  padding: 16px !important;
}

:deep(.v-data-table__tr:hover) {
  background-color: #F9FBF9 !important;
}
</style>