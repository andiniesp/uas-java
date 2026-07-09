<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <!-- 📄 HEADER -->
    <div class="d-flex flex-wrap align-center justify-space-between mb-6 ga-4">
      <div>
        <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">Kelola Kurikulum & Jadwal</h1>
        <p class="text-body-2 text-grey-darken-1">
          Manajemen master data mata kuliah beserta plot jadwal penawaran dosen di setiap semester.
        </p>
      </div>
    </div>

    <v-progress-linear v-if="loading" indeterminate color="teal-darken-4" class="mb-4 rounded-lg" />

    <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
      {{ errorMessage }}
    </v-alert>

    <!-- 📑 TAB SELECTION PREMIUM -->
    <v-tabs 
      v-model="tab" 
      color="teal-darken-4" 
      align-tabs="start"
      class="mb-6 border-bottom-custom"
    >
      <v-tab value="matkul" class="text-capitalize font-weight-bold text-body-2">
        <v-icon start>mdi-book-open-variant</v-icon> Data Mata Kuliah
      </v-tab>
      <v-tab value="penawaran" class="text-capitalize font-weight-bold text-body-2">
        <v-icon start>mdi-calendar-clock</v-icon> Penawaran Semester Ini
      </v-tab>
    </v-tabs>

    <!-- ============================================
         SECTION 1: DATA MATA KULIAH 
         ============================================ -->
    <div v-if="tab === 'matkul'">
      <div class="d-flex justify-end mb-4">
        <v-btn 
          color="teal-darken-4" 
          prepend-icon="mdi-plus" 
          @click="bukaTambahMatkul"
          class="text-capitalize px-5 rounded-pill font-weight-bold border-custom-btn"
          elevation="0"
          height="42"
        >
          Tambah Mata Kuliah
        </v-btn>
      </div>

      <v-card class="rounded-xl border-custom elevation-0 overflow-hidden bg-white">
        <v-data-table :headers="headersMatkul" :items="matkulList" item-value="id" class="custom-table">
          <template #item.kode="{ item }">
            <v-chip size="small" class="font-weight-bold px-3 bg-teal-lighten-5 text-teal-darken-4 rounded-lg">
              {{ item.kode }}
            </v-chip>
          </template>
          
          <template #item.nama="{ item }">
            <span class="font-weight-bold text-grey-darken-4 text-body-2">{{ item.nama }}</span>
          </template>

          <template #item.sks="{ item }">
            <v-chip size="small" class="font-weight-bold px-3 bg-grey-lighten-4 text-grey-darken-3">
              {{ item.sks }} SKS
            </v-chip>
          </template>

          <template #item.aksi="{ item }">
            <div class="d-flex align-center justify-center ga-1">
              <v-btn icon="mdi-pencil-outline" variant="text" size="small" color="teal-darken-3" @click="bukaEditMatkul(item)" />
              <v-btn icon="mdi-delete-outline" variant="text" size="small" color="red-darken-3" @click="hapusMatkul(item)" />
            </div>
          </template>
        </v-data-table>
      </v-card>
    </div>

    <!-- ============================================
         SECTION 2: PENAWARAN SEMESTER
         ============================================ -->
    <div v-if="tab === 'penawaran'">
      <div class="d-flex justify-end mb-4">
        <v-btn 
          color="teal-darken-4" 
          prepend-icon="mdi-calendar-plus" 
          @click="bukaTambahPenawaran"
          class="text-capitalize px-5 rounded-pill font-weight-bold border-custom-btn"
          elevation="0"
          height="42"
        >
          Tambah Penawaran
        </v-btn>
      </div>

      <v-card class="rounded-xl border-custom elevation-0 overflow-hidden bg-white">
        <v-table class="custom-table-raw">
          <thead>
            <tr>
              <th class="text-left text-teal-darken-4 font-weight-bold">Mata Kuliah</th>
              <th class="text-left text-teal-darken-4 font-weight-bold">Dosen Pengampu</th>
              <th class="text-center text-teal-darken-4 font-weight-bold">Jadwal</th>
              <th class="text-center text-teal-darken-4 font-weight-bold">Aksi</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="p in penawaranList" :key="p.id">
              <td class="font-weight-bold text-grey-darken-4 py-3">{{ namaMatkul(p.matkulId) }}</td>
              <td class="text-grey-darken-3">{{ namaDosen(p.dosenId) }}</td>
              <td class="text-center">
                <v-chip size="small" color="teal-darken-2" variant="tonal" class="font-weight-bold">
                  {{ p.hari || '-' }} {{ p.jamMulai && p.jamSelesai ? p.jamMulai.slice(0,5) + '-' + p.jamSelesai.slice(0,5) : '' }}
                </v-chip>
              </td>
              <td class="text-center">
                <v-btn icon="mdi-delete-outline" variant="text" size="small" color="red-darken-3" @click="hapusPenawaran(p)" />
              </td>
            </tr>
            <tr v-if="penawaranList.length === 0">
              <td colspan="4" class="text-center text-grey-darken-1 py-6">Belum ada penawaran jadwal kuliah aktif.</td>
            </tr>
          </tbody>
        </v-table>
      </v-card>
    </div>

    <!-- 📑 MODAL 1: DIALOG FORM MATA KULIAH -->
    <v-dialog v-model="dialogMatkul" max-width="450" persistent>
      <v-card class="pa-6 bg-page-custom rounded-xl" elevation="0">
        <div class="d-flex align-center mb-4">
          <v-avatar color="teal-lighten-5" class="mr-3" size="40">
            <v-icon color="teal-darken-4">mdi-book-plus-outline</v-icon>
          </v-avatar>
          <div>
            <h3 class="text-h6 font-weight-bold text-teal-darken-4">
              {{ isEditMatkul ? 'Edit Data Mata Kuliah' : 'Tambah Mata Kuliah' }}
            </h3>
            <p class="text-caption text-grey-darken-1">Isi detail kurikulum data akademik.</p>
          </div>
        </div>

        <div class="py-2">
          <v-text-field v-model="formMatkul.kode" label="Kode Mata Kuliah (Contoh: IF301)" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="formMatkul.nama" label="Nama Mata Kuliah" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="formMatkul.sks" type="number" label="Jumlah Bobot SKS" variant="outlined" color="teal-darken-4" class="mb-4" hide-details="auto" />
        </div>

        <div class="d-flex ga-3">
          <v-btn variant="text" color="grey-darken-2" class="text-capitalize rounded-pill font-weight-bold px-4" @click="dialogMatkul = false">Batal</v-btn>
          <v-spacer />
          <v-btn color="teal-darken-4" class="text-capitalize rounded-pill font-weight-bold px-6 border-custom-btn" elevation="0" @click="simpanMatkul">Simpan</v-btn>
        </div>
      </v-card>
    </v-dialog>

    <!-- 📑 MODAL 2: DIALOG FORM PLOT PENAWARAN DOSEN -->
    <v-dialog v-model="dialogPenawaran" max-width="460" persistent>
      <v-card class="pa-6 bg-page-custom rounded-xl" elevation="0">
        <div class="d-flex align-center mb-4">
          <v-avatar color="teal-lighten-5" class="mr-3" size="40">
            <v-icon color="teal-darken-4">mdi-calendar-plus</v-icon>
          </v-avatar>
          <div>
            <h3 class="text-h6 font-weight-bold text-teal-darken-4">Tambah Penawaran Matkul</h3>
            <p class="text-caption text-grey-darken-1">Plot dosen, hari, serta jam operasional mengajar.</p>
          </div>
        </div>

        <div class="py-2">
          <v-select
            v-model="formPenawaran.matkulId"
            :items="matkulList"
            item-title="nama"
            item-value="id"
            label="Pilih Mata Kuliah"
            variant="outlined"
            color="teal-darken-4"
            class="mb-3"
            hide-details="auto"
          />
          <v-select
            v-model="formPenawaran.dosenId"
            :items="daftarDosen"
            item-title="nama"
            item-value="id"
            label="Pilih Dosen Pengampu"
            variant="outlined"
            color="teal-darken-4"
            class="mb-3"
            hide-details="auto"
          />
          <v-text-field
            v-model="formPenawaran.semester"
            label="Semester (Contoh: Ganjil 2025/2026)"
            variant="outlined"
            color="teal-darken-4"
            class="mb-3"
            hide-details="auto"
          />
          <v-row dense>
            <v-col cols="4">
              <v-select
                v-model="formPenawaran.hari"
                :items="hariOptions"
                label="Pilih Hari"
                variant="outlined"
                color="teal-darken-4"
                class="mb-4"
                hide-details="auto"
              />
            </v-col>
            <v-col cols="4">
              <v-text-field
                v-model="formPenawaran.jamMulai"
                type="time"
                label="Jam Mulai"
                variant="outlined"
                color="teal-darken-4"
                class="mb-4"
                hide-details="auto"
              />
            </v-col>
            <v-col cols="4">
              <v-text-field
                v-model="formPenawaran.jamSelesai"
                type="time"
                label="Jam Selesai"
                variant="outlined"
                color="teal-darken-4"
                class="mb-4"
                hide-details="auto"
              />
            </v-col>
          </v-row>
        </div>

        <div class="d-flex ga-3 mt-4">
          <v-btn variant="text" color="grey-darken-2" class="text-capitalize rounded-pill font-weight-bold px-4" @click="dialogPenawaran = false">Batal</v-btn>
          <v-spacer />
          <v-btn color="teal-darken-4" class="text-capitalize rounded-pill font-weight-bold px-6 border-custom-btn" elevation="0" @click="simpanPenawaran">Simpan Penawaran</v-btn>
        </div>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { matakuliah, penawaran, admin } from '../../api/axios'

const tab = ref('matkul')

const matkulList = ref([])
const penawaranList = ref([])
const daftarDosen = ref([])
const loading = ref(true)
const errorMessage = ref('')

const headersMatkul = [
  { title: 'Kode Matkul', key: 'kode', align: 'start' },
  { title: 'Nama Mata Kuliah', key: 'nama', align: 'start' },
  { title: 'Bobot Kredit', key: 'sks', align: 'center' },
  { title: 'Aksi Kontrol', key: 'aksi', align: 'center', sortable: false },
]

const dialogMatkul = ref(false)
const isEditMatkul = ref(false)
const formMatkul = ref({ id: null, kode: '', nama: '', sks: null })

const dialogPenawaran = ref(false)
const formPenawaran = ref({
  id: null,
  matkulId: null,
  dosenId: null,
  semester: '',
  hari: null,
})

const hariOptions = ['Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat']

onMounted(async () => {
  try {
    const [mkRes, penRes, dosenRes] = await Promise.all([
      matakuliah.getAll(),
      penawaran.getAll(),
      admin.getDosen(),
    ])
    matkulList.value = mkRes.data.map(m => ({
      id: m.idMatkul,
      kode: m.kodeMatkul,
      nama: m.namaMatkul,
      sks: m.sks,
    }))
    penawaranList.value = penRes.data.map(p => ({
      id: p.idPenawaran,
      matkulId: p.mataKuliah?.idMatkul,
      dosenId: p.dosen?.idUser,
      semester: p.semester || '',
      hari: p.hari || '-',
      jamMulai: p.jamMulai || '',
      jamSelesai: p.jamSelesai || '',
    }))
    daftarDosen.value = dosenRes.data.map(d => ({
      id: d.idUser,
      nama: d.nama,
    }))
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal memuat data.'
  } finally {
    loading.value = false
  }
})

function bukaTambahMatkul() {
  isEditMatkul.value = false
  formMatkul.value = { id: null, kode: '', nama: '', sks: null }
  dialogMatkul.value = true
}

function bukaEditMatkul(item) {
  isEditMatkul.value = true
  formMatkul.value = { ...item }
  dialogMatkul.value = true
}

async function simpanMatkul() {
  try {
    if (isEditMatkul.value) {
      const res = await matakuliah.update(formMatkul.value.id, {
        kodeMatkul: formMatkul.value.kode,
        namaMatkul: formMatkul.value.nama,
        sks: formMatkul.value.sks,
      })
      const idx = matkulList.value.findIndex(m => m.id === formMatkul.value.id)
      if (idx >= 0) matkulList.value[idx] = { id: res.data.idMatkul, kode: res.data.kodeMatkul, nama: res.data.namaMatkul, sks: res.data.sks }
    } else {
      const res = await matakuliah.create({
        kodeMatkul: formMatkul.value.kode,
        namaMatkul: formMatkul.value.nama,
        sks: formMatkul.value.sks,
      })
      matkulList.value.push({ id: res.data.idMatkul, kode: res.data.kodeMatkul, nama: res.data.namaMatkul, sks: res.data.sks })
    }
    dialogMatkul.value = false
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal menyimpan matkul.'
  }
}

async function hapusMatkul(item) {
  if (confirm('Hapus mata kuliah ' + item.nama + '?')) {
    try {
      await matakuliah.delete(item.id)
      matkulList.value = matkulList.value.filter((m) => m.id !== item.id)
    } catch (err) {
      errorMessage.value = err.response?.data?.message || 'Gagal menghapus matkul.'
    }
  }
}

function bukaTambahPenawaran() {
  formPenawaran.value = { id: null, matkulId: null, dosenId: null, semester: '', hari: null, jamMulai: '', jamSelesai: '' }
  dialogPenawaran.value = true
}

async function simpanPenawaran() {
  try {
    const body = {
      mataKuliah: { idMatkul: formPenawaran.value.matkulId },
      dosen: { idUser: formPenawaran.value.dosenId },
      semester: formPenawaran.value.semester,
      hari: formPenawaran.value.hari,
    }
    if (formPenawaran.value.jamMulai) body.jamMulai = formPenawaran.value.jamMulai
    if (formPenawaran.value.jamSelesai) body.jamSelesai = formPenawaran.value.jamSelesai
    const res = await penawaran.create(body)
    penawaranList.value.push({
      id: res.data.idPenawaran,
      matkulId: formPenawaran.value.matkulId,
      dosenId: formPenawaran.value.dosenId,
      semester: formPenawaran.value.semester,
      hari: formPenawaran.value.hari,
      jamMulai: formPenawaran.value.jamMulai,
      jamSelesai: formPenawaran.value.jamSelesai,
    })
    dialogPenawaran.value = false
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal menyimpan penawaran.'
  }
}

function namaMatkul(id) {
  const found = matkulList.value.find((m) => m.id === id)
  return found ? found.nama : '-'
}

function namaDosen(id) {
  const found = daftarDosen.value.find((d) => d.id === id)
  return found ? found.nama : '-'
}

async function hapusPenawaran(item) {
  if (confirm('Hapus plot penawaran jadwal ini?')) {
    try {
      await penawaran.delete(item.id)
      penawaranList.value = penawaranList.value.filter((p) => p.id !== item.id)
    } catch (err) {
      console.error('Gagal menghapus penawaran:', err)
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

.border-bottom-custom {
  border-bottom: 2px solid #E0F2F1 !important;
}

.border-custom {
  border: 1px solid #E0F2F1 !important;
}

.border-custom-btn {
  background-color: #004D40 !important;
  color: #CCFF90 !important;
}

/* Header Table Kurikulum & Penawaran */
:deep(.v-data-table-header), .custom-table-raw thead {
  background-color: #F4FBF7 !important;
}
:deep(.v-data-table-header th), .custom-table-raw th {
  color: #004D40 !important;
  font-weight: 700 !important;
  font-size: 0.85rem !important;
  text-transform: uppercase !important;
  letter-spacing: 0.5px !important;
  padding: 16px !important;
}

.custom-table-raw th {
  height: 56px;
}

.custom-table-raw td {
  border-bottom: 1px solid #E0F2F1;
  padding: 12px 16px;
  font-size: 0.875rem;
}

:deep(.v-data-table__tr:hover), .custom-table-raw tbody tr:hover {
  background-color: #F9FBF9 !important;
}

:deep(.v-field) {
  border-radius: 12px !important;
}
</style>