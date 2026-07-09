<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <!-- 📄 HEADER & TOMBOL TAMBAH -->
    <div class="d-flex flex-wrap align-center justify-space-between mb-8 ga-4">
      <div>
        <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">Kelola Data Dosen</h1>
        <p class="text-body-2 text-grey-darken-1">
          Manajemen hak akses, verifikasi data NIDN, dan penugasan mata kuliah utama dosen.
        </p>
      </div>
      <v-btn 
        color="teal-darken-4" 
        prepend-icon="mdi-plus" 
        @click="bukaTambah"
        class="text-capitalize px-6 rounded-pill font-weight-bold border-custom-btn"
        elevation="0"
        height="46"
      >
        Tambah Dosen
      </v-btn>
    </div>

    <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
      {{ errorMessage }}
    </v-alert>

    <!-- 📊 CARD RINGKASAN STATISTIK ADMIN -->
    <v-row class="mb-8">
      <v-col cols="12" sm="6">
        <v-card class="rounded-xl pa-5 bg-white border-custom" elevation="0">
          <div class="d-flex justify-space-between align-center">
            <div>
              <span class="text-body-2 font-weight-medium text-grey-darken-1">Total Dosen Terdaftar</span>
              <h3 class="text-h4 font-weight-black mt-1 text-teal-darken-4">
                {{ dosenList.length }} Orang
              </h3>
            </div>
            <v-avatar color="teal-lighten-5" rounded="lg" size="48">
              <v-icon color="teal-darken-4" size="24">mdi-account-tie-outline</v-icon>
            </v-avatar>
          </div>
        </v-card>
      </v-col>

      <v-col cols="12" sm="6">
        <v-card class="rounded-xl pa-5 bg-white border-custom" elevation="0">
          <div class="d-flex justify-space-between align-center">
            <div>
              <span class="text-body-2 font-weight-medium text-grey-darken-1">Mata Kuliah Aktif Diampu</span>
              <h3 class="text-h4 font-weight-black mt-1 text-teal-darken-4">
                {{ dosenList.filter(d => d.matkulDiampu).length }} Matkul
              </h3>
            </div>
            <v-avatar color="green-lighten-5" rounded="lg" size="48">
              <v-icon color="green-darken-3" size="24">mdi-book-open-page-variant-outline</v-icon>
            </v-avatar>
          </div>
        </v-card>
      </v-col>
    </v-row>

    <!-- 📋 DATA TABLE PREMIUM -->
    <v-card class="rounded-xl border-custom elevation-0 overflow-hidden bg-white">
      <v-data-table 
        :headers="headers" 
        :items="dosenList" 
        item-value="id"
        class="custom-table"
      >
        <!-- Kustom Tampilan Nama Dosen -->
        <template #item.nama="{ item }">
          <div class="py-3 d-flex align-center">
            <v-avatar size="36" color="teal-lighten-5" class="mr-3 font-weight-bold text-teal-darken-4">
              {{ item.nama.charAt(0) === 'D' ? 'B' : item.nama.charAt(0) }}
            </v-avatar>
            <div>
              <span class="text-body-2 font-weight-bold text-grey-darken-4 d-block">{{ item.nama }}</span>
              <span class="text-caption text-grey-darken-1">Fakultas Informatika</span>
            </div>
          </div>
        </template>

        <!-- Kustom Tampilan NIDN -->
        <template #item.nidn="{ item }">
          <v-chip size="small" class="font-weight-bold px-3 bg-grey-lighten-4 text-grey-darken-3">
            {{ item.nidn }}
          </v-chip>
        </template>

        <!-- Kustom Tampilan Email -->
        <template #item.email="{ item }">
          <span class="text-body-2 text-teal-darken-3 font-weight-medium">{{ item.email }}</span>
        </template>

        <!-- Kustom Tampilan Matkul -->
        <template #item.matkulDiampu="{ item }">
          <span class="text-body-2 text-grey-darken-4 font-weight-bold">{{ item.matkulDiampu || '-' }}</span>
        </template>

        <!-- Kustom Kolom Aksi -->
        <template #item.aksi="{ item }">
          <div class="d-flex align-center justify-center ga-1">
            <v-btn icon="mdi-pencil-outline" variant="text" size="small" color="teal-darken-3" @click="bukaEdit(item)" />
            <v-btn icon="mdi-delete-outline" variant="text" size="small" color="red-darken-3" @click="hapusDosen(item)" />
          </div>
        </template>
      </v-data-table>
    </v-card>

    <!-- 📑 MODAL DIALOG TAMBAH/EDIT PREMIUM -->
    <v-dialog v-model="dialog" max-width="500" persistent>
      <v-card class="pa-6 bg-page-custom rounded-xl" elevation="0">
        <div class="d-flex align-center mb-4">
          <v-avatar color="teal-lighten-5" class="mr-3" size="40">
            <v-icon color="teal-darken-4">{{ isEdit ? 'mdi-account-edit-outline' : 'mdi-account-plus-outline' }}</v-icon>
          </v-avatar>
          <div>
            <h3 class="text-h6 font-weight-bold text-teal-darken-4">
              {{ isEdit ? 'Edit Data Dosen' : 'Tambah Dosen Baru' }}
            </h3>
            <p class="text-caption text-grey-darken-1">Pastikan NIDN sesuai dengan pangkalan data Dikti.</p>
          </div>
        </div>

        <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
          {{ errorMessage }}
        </v-alert>

        <div class="py-2">
          <v-text-field v-model="form.nama" label="Nama Lengkap & Gelar" variant="outlined" color="teal-darken-4" class="mb-3 rounded-lg" hide-details="auto" />
          <v-text-field v-model="form.nidn" label="NIDN" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="form.email" label="Email Instansi" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field
            v-model="form.password"
            label="Password Akses"
            :placeholder="isEdit ? 'Kosongkan jika tidak ingin diubah' : 'Masukkan password'"
            type="password"
            variant="outlined"
            color="teal-darken-4"
            class="mb-3"
            hide-details="auto"
          />
          <v-text-field
            v-model="form.matkulDiampu"
            label="Mata Kuliah Utama yang Diampu"
            variant="outlined"
            color="teal-darken-4"
            class="mb-5"
            hide-details="auto"
          />
        </div>

        <div class="d-flex ga-3">
          <v-btn variant="text" color="grey-darken-2" class="text-capitalize rounded-pill font-weight-bold px-4" @click="dialog = false">Batal</v-btn>
          <v-spacer />
          <v-btn color="teal-darken-4" class="text-capitalize rounded-pill font-weight-bold px-6 border-custom-btn" elevation="0" @click="simpanDosen">Simpan Data</v-btn>
        </div>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { admin } from '../../api/axios'

const dosenList = ref([])
const loading = ref(true)

const headers = [
  { title: 'Nama Dosen', key: 'nama', align: 'start' },
  { title: 'NIDN', key: 'nidn', align: 'center' },
  { title: 'Email', key: 'email', align: 'center' },
  { title: 'Aksi', key: 'aksi', align: 'center', sortable: false },
]

const dialog = ref(false)
const isEdit = ref(false)
const errorMessage = ref('')

const form = ref({
  id: null,
  nama: '',
  nidn: '',
  email: '',
  password: '',
})

onMounted(async () => {
  try {
    const res = await admin.getDosen()
    dosenList.value = res.data.map(u => ({
      id: u.idUser,
      nama: u.nama,
      nidn: u.nidn || 'DSN-' + String(u.idUser).padStart(3, '0'),
      email: u.email,
    }))
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal memuat data dosen.'
  } finally {
    loading.value = false
  }
})

function bukaTambah() {
  isEdit.value = false
  errorMessage.value = ''
  form.value = { id: null, nama: '', nidn: '', email: '', password: '' }
  dialog.value = true
}

function bukaEdit(item) {
  isEdit.value = true
  errorMessage.value = ''
  form.value = { ...item, password: '' }
  dialog.value = true
}

async function simpanDosen() {
  if (!form.value.nama || !form.value.email) {
    errorMessage.value = 'Lengkapi data terlebih dahulu.'
    return
  }
  try {
    if (isEdit.value) {
      const res = await admin.updateDosen(form.value.id, {
        nama: form.value.nama,
        nidn: form.value.nidn,
        email: form.value.email,
        password: form.value.password || null,
      })
      const idx = dosenList.value.findIndex(d => d.id === form.value.id)
      if (idx >= 0) dosenList.value[idx] = {
        id: res.data.idUser,
        nama: res.data.nama,
        nidn: form.value.nidn,
        email: res.data.email,
      }
    } else {
      const res = await admin.createDosen({
        nama: form.value.nama,
        nidn: form.value.nidn,
        email: form.value.email,
        password: form.value.password,
      })
      dosenList.value.push({
        id: res.data.idUser,
        nama: res.data.nama,
        nidn: form.value.nidn,
        email: res.data.email,
      })
    }
    dialog.value = false
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal menyimpan data dosen.'
  }
}

async function hapusDosen(item) {
  if (confirm(`Hapus data dosen "${item.nama}"?`)) {
    try {
      await admin.deleteDosen(item.id)
      dosenList.value = dosenList.value.filter((d) => d.id !== item.id)
    } catch (err) {
      errorMessage.value = 'Gagal menghapus dosen.'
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

:deep(.v-field) {
  border-radius: 12px !important;
}
</style>