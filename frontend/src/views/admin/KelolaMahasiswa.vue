<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <div class="d-flex flex-wrap align-center justify-space-between mb-6 ga-4">
      <div>
        <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">Kelola Data Mahasiswa</h1>
        <p class="text-body-2 text-grey-darken-1">
          Pantau profil, verifikasi semester, serta kelola hak akses aktif/nonaktif akun mahasiswa.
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
        Tambah Mahasiswa
      </v-btn>
    </div>

    <v-progress-linear v-if="loading" indeterminate color="teal-darken-4" class="mb-4 rounded-lg" />

    <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
      {{ errorMessage }}
    </v-alert>

    <v-card class="rounded-xl border-custom elevation-0 overflow-hidden bg-white">
      <v-data-table 
        :headers="headers" 
        :items="mahasiswaList" 
        item-value="id" 
        class="custom-table"
      >
        <template #item.nim="{ item }">
          <v-chip size="small" class="font-weight-bold px-3 bg-teal-lighten-5 text-teal-darken-4 rounded-lg">
            {{ item.nim }}
          </v-chip>
        </template>

        <template #item.nama="{ item }">
          <div class="d-flex flex-column py-1">
            <span class="font-weight-bold text-grey-darken-4 text-body-2">{{ item.nama }}</span>
            <span class="text-caption text-grey-darken-1">{{ item.email }}</span>
          </div>
        </template>

        <template #item.semester="{ item }">
          <v-chip size="small" class="font-weight-bold px-3 bg-grey-lighten-4 text-grey-darken-3">
            Semester {{ item.semester }}
          </v-chip>
        </template>

        <template #item.aktif="{ item }">
          <v-chip 
            :color="item.aktif ? 'teal-darken-3' : 'red-darken-3'" 
            :class="item.aktif ? 'bg-teal-lighten-5' : 'bg-red-lighten-5'"
            size="small" 
            variant="flat" 
            class="font-weight-bold px-3 rounded-lg"
          >
            <v-icon start size="14">{{ item.aktif ? 'mdi-account-check' : 'mdi-account-cancel' }}</v-icon>
            {{ item.aktif ? 'Aktif' : 'Ditangguhkan' }}
          </v-chip>
        </template>

        <template #item.aksi="{ item }">
          <div class="d-flex align-center justify-center ga-1">
            <v-btn 
              icon="mdi-pencil-outline" 
              variant="text" 
              size="small" 
              color="teal-darken-3" 
              @click="bukaEdit(item)" 
            />
            <v-btn
              :icon="item.aktif ? 'mdi-account-off-outline' : 'mdi-account-check-outline'"
              variant="text"
              size="small"
              :color="item.aktif ? 'red-darken-3' : 'teal-darken-2'"
              @click="toggleAktif(item)"
              :title="item.aktif ? 'Nonaktifkan Akun' : 'Aktifkan Akun'"
            />
            <v-btn
              icon="mdi-delete-outline"
              variant="text"
              size="small"
              color="red-darken-3"
              @click="hapusMahasiswa(item)"
              title="Hapus Mahasiswa"
            />
          </div>
        </template>
      </v-data-table>
    </v-card>

    <v-dialog v-model="showTambah" max-width="450" persistent>
      <v-card class="pa-6 bg-page-custom rounded-xl" elevation="0">
        <div class="d-flex align-center mb-4">
          <v-avatar color="teal-lighten-5" class="mr-3" size="40">
            <v-icon color="teal-darken-4">mdi-account-plus-outline</v-icon>
          </v-avatar>
          <div>
            <h3 class="text-h6 font-weight-bold text-teal-darken-4">Tambah Mahasiswa Baru</h3>
            <p class="text-caption text-grey-darken-1">Buat akun akses portal rekrutmen asdos.</p>
          </div>
        </div>

        <v-alert v-if="errorMessage" type="error" variant="tonal" class="mb-4 rounded-lg text-body-2">
          {{ errorMessage }}
        </v-alert>

        <div class="py-2">
          <v-text-field v-model="formTambah.nama" label="Nama Lengkap" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="formTambah.email" label="Alamat Email" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="formTambah.password" type="password" label="Password" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="formTambah.semester" type="number" label="Semester Berjalan" variant="outlined" color="teal-darken-4" class="mb-4" hide-details="auto" />
        </div>

        <div class="d-flex ga-3">
          <v-btn variant="text" color="grey-darken-2" class="text-capitalize rounded-pill font-weight-bold px-4" @click="showTambah = false">Batal</v-btn>
          <v-spacer />
          <v-btn color="teal-darken-4" class="text-capitalize rounded-pill font-weight-bold px-6 border-custom-btn" elevation="0" @click="simpanTambah">Simpan</v-btn>
        </div>
      </v-card>
    </v-dialog>

    <v-dialog v-model="dialog" max-width="450" persistent>
      <v-card class="pa-6 bg-page-custom rounded-xl" elevation="0">
        <div class="d-flex align-center mb-4">
          <v-avatar color="teal-lighten-5" class="mr-3" size="40">
            <v-icon color="teal-darken-4">mdi-account-edit-outline</v-icon>
          </v-avatar>
          <div>
            <h3 class="text-h6 font-weight-bold text-teal-darken-4">Edit Profil Mahasiswa</h3>
            <p class="text-caption text-grey-darken-1">Sesuaikan data akademik penunjang berkas asdos.</p>
          </div>
        </div>

        <v-alert v-if="errorMessage" type="error" variant="tonal" class="mb-4 rounded-lg text-body-2">
          {{ errorMessage }}
        </v-alert>

        <div class="py-2">
          <v-text-field v-model="form.nama" label="Nama Lengkap" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="form.email" label="Alamat Email Student" variant="outlined" color="teal-darken-4" class="mb-3" hide-details="auto" />
          <v-text-field v-model="form.semester" type="number" label="Semester Berjalan" variant="outlined" color="teal-darken-4" class="mb-4" hide-details="auto" />
        </div>

        <div class="d-flex ga-3">
          <v-btn variant="text" color="grey-darken-2" class="text-capitalize rounded-pill font-weight-bold px-4" @click="dialog = false">Batal</v-btn>
          <v-spacer />
          <v-btn color="teal-darken-4" class="text-capitalize rounded-pill font-weight-bold px-6 border-custom-btn" elevation="0" @click="simpanPerubahan">Simpan Perubahan</v-btn>
        </div>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { admin } from '../../api/axios'

const mahasiswaList = ref([])
const loading = ref(true)

const headers = [
  { title: 'Email', key: 'email', align: 'start' },
  { title: 'Mahasiswa', key: 'nama', align: 'start' },
  { title: 'Tingkat', key: 'semester', align: 'center' },
  { title: 'Status Akun', key: 'aktif', align: 'center' },
  { title: 'Aksi Kontrol', key: 'aksi', align: 'center', sortable: false },
]

const dialog = ref(false)
const errorMessage = ref('')
const showTambah = ref(false)
const form = ref({ id: null, nama: '', email: '', password: '', semester: null })
const formTambah = ref({ nama: '', email: '', password: '', semester: null })

onMounted(async () => {
  try {
    const res = await admin.getMahasiswa()
    mahasiswaList.value = res.data.map(u => ({
      id: u.idUser,
      email: u.email,
      nama: u.nama,
      semester: u.semester || 1,
      aktif: true,
    }))
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal memuat data mahasiswa.'
  } finally {
    loading.value = false
  }
})

function bukaEdit(item) {
  errorMessage.value = ''
  form.value = { ...item }
  dialog.value = true
}

function bukaTambah() {
  errorMessage.value = ''
  formTambah.value = { nama: '', email: '', password: '', semester: null }
  showTambah.value = true
}

async function simpanTambah() {
  if (!formTambah.value.nama || !formTambah.value.email || !formTambah.value.password || !formTambah.value.semester) {
    errorMessage.value = 'Data tidak boleh ada yang dikosongkan.'
    return
  }
  try {
    const res = await admin.createMahasiswa({
      nama: formTambah.value.nama,
      email: formTambah.value.email,
      password: formTambah.value.password,
      semester: formTambah.value.semester,
    })
    mahasiswaList.value.push({ id: res.data.idUser, nama: res.data.nama, email: res.data.email, semester: formTambah.value.semester, aktif: true })
    showTambah.value = false
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal menambah mahasiswa.'
  }
}

async function simpanPerubahan() {
  if (!form.value.nama || !form.value.email || !form.value.semester) {
    errorMessage.value = 'Data tidak boleh ada yang dikosongkan.'
    return
  }
  try {
    await admin.updateMahasiswa(form.value.id, {
      nama: form.value.nama,
      email: form.value.email,
      semester: form.value.semester,
    })
    const index = mahasiswaList.value.findIndex((m) => m.id === form.value.id)
    if (index >= 0) mahasiswaList.value[index] = { ...form.value }
    dialog.value = false
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Gagal menyimpan perubahan.'
  }
}

async function toggleAktif(item) {
  const aksiTeks = item.aktif ? 'menonaktifkan' : 'mengaktifkan kembali'
  if (confirm(`Apakah Anda yakin ingin ${aksiTeks} akun ${item.nama}?`)) {
    item.aktif = !item.aktif
  }
}

async function hapusMahasiswa(item) {
  if (confirm(`Hapus data mahasiswa "${item.nama}"?`)) {
    try {
      await admin.deleteMahasiswa(item.id)
      mahasiswaList.value = mahasiswaList.value.filter((m) => m.id !== item.id)
    } catch (err) {
      errorMessage.value = 'Gagal menghapus mahasiswa.'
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

/* Header Table Styling */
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