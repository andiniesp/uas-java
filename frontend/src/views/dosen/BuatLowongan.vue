<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <!-- HEADER FORMULIR -->
    <div class="mb-6 max-width-form mx-auto">
      <v-btn variant="text" prepend-icon="mdi-arrow-left" to="/dosen/lowongan" class="mb-2 text-capitalize font-weight-bold text-teal-darken-4 pa-0">
        Kembali ke Kelola Lowongan
      </v-btn>
      <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">
        Buat Lowongan Baru
      </h1>
      <p class="text-body-2 text-grey-darken-1">
        Pilih mata kuliah yang diampu dan tentukan syarat pendaftarannya.
      </p>
    </div>

    <!-- CARD FORMULIR UTAMA -->
    <v-card class="rounded-xl border-custom elevation-0 pa-6 bg-white max-width-form mx-auto">
      
      <!-- Notifikasi Alert yang Elegan -->
      <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
        {{ errorMessage }}
      </v-alert>
      <v-alert v-if="successMessage" type="success" variant="flat" class="mb-4 rounded-lg bg-green-lighten-5 text-green-darken-4">
        {{ successMessage }}
      </v-alert>

      <v-form @submit.prevent="handleSubmit">
        
        <!-- 1. PILIH PENAWARAN MATA KULIAH -->
        <div class="mb-5">
          <label class="text-subtitle-2 font-weight-bold text-teal-darken-4 d-block mb-2">Penawaran Mata Kuliah</label>
          <v-select
            v-model="form.idPenawaran"
            :items="daftarPenawaran"
            item-title="nama"
            item-value="id"
            placeholder="Pilih penawaran mata kuliah"
            variant="outlined"
            density="comfortable"
            prepend-inner-icon="mdi-book-outline"
            color="teal-darken-4"
            :rules="[rules.required]"
            class="rounded-lg"
          />
        </div>

        <!-- 2. JUMLAH KUOTA -->
        <div class="mb-5">
          <label class="text-subtitle-2 font-weight-bold text-teal-darken-4 d-block mb-2">Kuota Asisten (Orang)</label>
          <v-text-field
            v-model.number="form.kuota"
            type="number"
            placeholder="Contoh: 3"
            variant="outlined"
            density="comfortable"
            prepend-inner-icon="mdi-account-group-outline"
            color="teal-darken-4"
            :rules="[rules.required, rules.positive]"
            class="rounded-lg"
          />
        </div>

        <!-- 3. SYARAT NILAI MINIMUM -->
        <div class="mb-5">
          <label class="text-subtitle-2 font-weight-bold text-teal-darken-4 d-block mb-2">Syarat Nilai Minimum</label>
          <v-text-field
            v-model="form.syaratNilaiMinimum"
            placeholder="Contoh: 80 atau 3.5"
            variant="outlined"
            density="comfortable"
            prepend-inner-icon="mdi-numeric"
            color="teal-darken-4"
            :rules="[rules.required]"
            class="rounded-lg"
          />
        </div>

        <!-- 4. PERIODE TANGGAL -->
        <v-row>
          <v-col cols="12" sm="6" class="py-0 mb-5">
            <label class="text-subtitle-2 font-weight-bold text-teal-darken-4 d-block mb-2">Tanggal Mulai</label>
            <v-text-field
              v-model="form.tanggalMulai"
              type="date"
              variant="outlined"
              density="comfortable"
              color="teal-darken-4"
              :rules="[rules.required]"
              class="rounded-lg"
            />
          </v-col>
          <v-col cols="12" sm="6" class="py-0 mb-5">
            <label class="text-subtitle-2 font-weight-bold text-teal-darken-4 d-block mb-2">Tanggal Selesai</label>
            <v-text-field
              v-model="form.tanggalSelesai"
              type="date"
              variant="outlined"
              density="comfortable"
              color="teal-darken-4"
              :rules="[rules.required]"
              class="rounded-lg"
            />
          </v-col>
        </v-row>

        <v-divider class="mb-6"></v-divider>

        <!-- TOMBOL AKSI DENGAN LOADING STATE -->
        <div class="d-flex justify-end">
          <v-btn 
            type="submit" 
            color="teal-darken-4" 
            class="text-capitalize px-8 rounded-pill font-weight-bold border-custom-btn" 
            elevation="0"
            height="46" 
            :loading="loading"
          >
            Buat Lowongan
          </v-btn>
        </div>
      </v-form>
    </v-card>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { dosen } from '../../api/axios'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('user') || '{}')
const idDosen = user.idUser

const daftarPenawaran = ref([])

const form = ref({
  idPenawaran: null,
  kuota: null,
  syaratNilaiMinimum: null,
  tanggalMulai: '',
  tanggalSelesai: '',
})

const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const rules = {
  required: (v) => !!v || 'Wajib diisi',
  positive: (v) => v > 0 || 'Harus lebih dari 0',
}

onMounted(async () => {
  try {
    const penRes = await dosen.getPenawaran(idDosen)
    daftarPenawaran.value = penRes.data.map(p => ({
      id: p.idPenawaran,
      nama: `${p.mataKuliah?.namaMatkul || '-'} (${p.hari || '-'})`,
      idMatkul: p.mataKuliah?.idMatkul,
    }))
  } catch (err) {
    errorMessage.value = 'Gagal memuat data mata kuliah.'
  }
})

async function handleSubmit() {
  errorMessage.value = ''
  successMessage.value = ''

  if (!form.value.idPenawaran || !form.value.kuota || !form.value.syaratNilaiMinimum || !form.value.tanggalMulai || !form.value.tanggalSelesai) {
    errorMessage.value = 'Lengkapi semua data terlebih dahulu.'
    return
  }

  if (new Date(form.value.tanggalSelesai) <= new Date(form.value.tanggalMulai)) {
    errorMessage.value = 'Tanggal selesai harus setelah tanggal mulai.'
    return
  }

  loading.value = true
  try {
    await dosen.createLowongan({
      penawaran: { idPenawaran: form.value.idPenawaran },
      kuota: form.value.kuota,
      syaratNilaiMinimum: form.value.syaratNilaiMinimum,
      tanggalBuka: form.value.tanggalMulai,
      tanggalTutup: form.value.tanggalSelesai,
      status: 'dibuka',
    })
    successMessage.value = 'Lowongan berhasil dibuat dengan status "Dibuka".'
    setTimeout(() => router.push('/dosen/lowongan'), 1200)
  } catch (err) {
    errorMessage.value = err.response?.data?.message || 'Terjadi kesalahan, coba lagi.'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap');

.bg-page-custom {
  font-family: 'Plus Jakarta Sans', sans-serif !important;
}
.min-height-page { min-height: calc(100vh - 64px); }
.max-width-form { max-width: 650px; }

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