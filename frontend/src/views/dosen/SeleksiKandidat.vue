<template>
  <v-container class="pa-8 bg-page-custom min-height-page" fluid>
    
    <!-- 📄 HEADER HALAMAN -->
    <div class="mb-6 max-width-content mx-auto">
      <v-btn variant="text" prepend-icon="mdi-arrow-left" to="/dosen/lowongan" class="mb-2 text-capitalize font-weight-bold text-teal-darken-4 pa-0">
        Kembali ke Kelola Lowongan
      </v-btn>
      <h1 class="text-h4 font-weight-bold text-teal-darken-4 mb-1">
        Seleksi Kandidat Asdos
      </h1>
      <p class="text-body-2 text-grey-darken-1">
        Mata Kuliah: <span class="font-weight-bold text-teal-darken-3">{{ lowongan.matkul }}</span> 
        <v-chip size="x-small" class="ml-2 font-weight-bold bg-grey-lighten-4 text-grey-darken-4">Kuota: {{ lowongan.kuota }} Orang</v-chip>
      </p>
    </div>

    <div class="max-width-content mx-auto">
      <!-- ⚠️ NOTIFIKASI ERROR / SUKSES (Lebih Aesthetic) -->
      <v-alert v-if="errorMessage" type="error" variant="flat" class="mb-4 rounded-lg">
        {{ errorMessage }}
      </v-alert>

      <v-alert v-if="submitted" type="success" variant="flat" class="mb-4 rounded-lg bg-green-lighten-5 text-green-darken-4">
        <span class="font-weight-bold">Seleksi Selesai!</span> Status kelulusan final berdasarkan peringkat kuota sudah ditetapkan secara otomatis.
      </v-alert>

      <!-- 📋 TABEL PREMIUM SELEKSI -->
      <v-card class="rounded-xl border-custom elevation-0 overflow-hidden bg-white mb-4">
        <v-table class="custom-table">
          <thead>
            <tr class="bg-table-header">
              <th class="text-left font-weight-bold text-teal-darken-4 py-4 pl-6">Mahasiswa</th>
              <th class="text-center font-weight-bold text-teal-darken-4 py-4">NIM</th>
              <th class="text-center font-weight-bold text-teal-darken-4 py-4">Nilai Matkul (40%)</th>
              <th class="text-center font-weight-bold text-teal-darken-4 py-4" style="width: 150px">Nilai Seleksi (60%)</th>
              <th class="text-center font-weight-bold text-teal-darken-4 py-4">Nilai Akhir</th>
              <th class="text-center font-weight-bold text-teal-darken-4 py-4 pr-6">Status Kelulusan</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="kandidat in kandidatList" :key="kandidat.id" class="table-row">
              
              <!-- Nama & Info -->
              <td class="font-weight-bold text-grey-darken-4 py-4 pl-6">
                <div class="d-flex align-center">
                  <v-avatar size="36" color="teal-lighten-5" class="mr-3 font-weight-bold text-teal-darken-4">
                    {{ kandidat.nama.charAt(0) }}
                  </v-avatar>
                  <div>
                    <span class="text-body-2 d-block">{{ kandidat.nama }}</span>
                  </div>
                </div>
              </td>

              <!-- NIM -->
              <td class="text-center text-body-2 text-grey-darken-3 py-4 font-weight-medium">
                {{ kandidat.nim }}
              </td>

              <!-- Nilai Matkul -->
              <td class="text-center font-weight-bold text-grey-darken-3 py-4">
                {{ kandidat.nilaiMatkul }}
              </td>

              <!-- Input Nilai Seleksi (Gaya Desain Premium) -->
              <td class="text-center py-4">
                <v-text-field
                  v-model="kandidat.nilaiSeleksi"
                  type="number"
                  density="compact"
                  variant="outlined"
                  hide-details
                  :disabled="submitted"
                  placeholder="0-100"
                  color="teal-darken-4"
                  class="centered-input"
                />
              </td>

              <!-- Nilai Akhir Hasil Hitung Rumus -->
              <td class="text-center font-weight-black text-teal-darken-4 py-4">
                {{ nilaiAkhir(kandidat) !== null ? nilaiAkhir(kandidat).toFixed(1) : '-' }}
              </td>

              <!-- Status Final Badge -->
              <td class="text-center py-4 pr-6">
                <v-chip
                  v-if="kandidat.statusFinal"
                  :color="kandidat.statusFinal === 'Diterima' ? 'green-darken-4' : 'red-darken-4'"
                  :class="kandidat.statusFinal === 'Diterima' ? 'bg-green-lighten-5' : 'bg-red-lighten-5'"
                  size="small"
                  class="font-weight-bold px-4 rounded-pill"
                  variant="flat"
                >
                  {{ kandidat.statusFinal }}
                </v-chip>
                <span v-else class="text-grey-darken-1 text-caption font-weight-medium">Belum diproses</span>
              </td>

            </tr>
          </tbody>
        </v-table>
      </v-card>

      <!-- KETERANGAN ATURAN BOBOT -->
      <div class="d-flex flex-column flex-sm-row justify-space-between align-start align-sm-center mt-4">
        <p class="text-caption text-grey-darken-1 max-width-info mb-4 mb-sm-0">
          <v-icon size="14" class="mr-1 color-teal-darken-4">mdi-information-outline</v-icon>
          <span class="font-weight-bold">Rumus Kelulusan:</span> Nilai Akhir = 40% Nilai Mata Kuliah + 60% Nilai Ujian Seleksi. Kandidat peringkat 1 s.d {{ lowongan.kuota }} otomatis berstatus <span class="text-green-darken-3 font-weight-bold">"Diterima"</span> sesuai batas kuota dosen.
        </p>

        <!-- TOMBOL PROSES (Tema Hijau Botol + Lime) -->
        <v-btn
          color="teal-darken-4"
          size="large"
          prepend-icon="mdi-order-numeric-ascending"
          class="text-capitalize px-6 rounded-pill font-weight-bold border-custom-btn"
          elevation="0"
          :disabled="submitted"
          @click="prosesSeleksi"
        >
          Proses Seleksi & Kelulusan
        </v-btn>
      </div>
    </div>

  </v-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { lowongan as lowonganApi, dosen } from '../../api/axios'

const route = useRoute()
const idLowongan = route.params.idLowongan

const lowongan = ref({
  id: idLowongan,
  matkul: '-',
  kuota: 0,
  statusLowongan: 'Ditutup',
})

const kandidatList = ref([])
const submitted = ref(false)
const errorMessage = ref('')

onMounted(async () => {
  try {
    const [lowRes, lamRes] = await Promise.all([
      lowonganApi.getById(idLowongan),
      dosen.getLamaranByLowongan(idLowongan),
    ])
    const l = lowRes.data
    lowongan.value = {
      id: l.idLowongan,
      matkul: l.penawaran?.mataKuliah?.namaMatkul || '-',
      kuota: l.kuota || 0,
      statusLowongan: l.status === 'ditutup' ? 'Ditutup' : 'Dibuka',
    }
    kandidatList.value = lamRes.data.map(k => ({
      id: k.idLamaran,
      nama: k.mahasiswa?.user?.nama || '-',
      nim: 'MHS-' + String(k.mahasiswa?.idUser || '').padStart(3, '0'),
      nilaiMatkul: k.nilaiMatkul || 0,
      nilaiSeleksi: k.nilaiSeleksi || null,
      statusFinal: null,
      _raw: k,
    }))
  } catch (err) {
    errorMessage.value = 'Gagal memuat data seleksi.'
  }
})

function nilaiAkhir(kandidat) {
  if (kandidat.nilaiSeleksi === null || kandidat.nilaiSeleksi === '') return null
  return 0.4 * kandidat.nilaiMatkul + 0.6 * Number(kandidat.nilaiSeleksi)
}

const rankedList = computed(() => {
  const withNilai = kandidatList.value
    .map((k) => ({ ...k, nilaiAkhirHitung: nilaiAkhir(k) }))
    .filter((k) => k.nilaiAkhirHitung !== null)
  return withNilai.sort((a, b) => b.nilaiAkhirHitung - a.nilaiAkhirHitung)
})

async function prosesSeleksi() {
  errorMessage.value = ''

  if (lowongan.value.statusLowongan !== 'Ditutup') {
    errorMessage.value = 'Pendaftaran masih dibuka, seleksi belum dapat dilakukan.'
    return
  }

  const semuaTerisi = kandidatList.value.every(
    (k) => k.nilaiSeleksi !== null && k.nilaiSeleksi !== ''
  )
  if (!semuaTerisi) {
    errorMessage.value = 'Isi seluruh kolom Nilai Seleksi mahasiswa terlebih dahulu.'
    return
  }

  try {
    const ranked = rankedList.value
    for (let i = 0; i < ranked.length; i++) {
      const k = ranked[i]
      const status = i < lowongan.value.kuota ? 'diterima' : 'tidak_lolos'
      const target = kandidatList.value.find((item) => item.id === k.id)
      if (target) {
        await dosen.seleksiKandidat(k.id, {
          nilaiSeleksi: Number(k.nilaiSeleksi),
          status: status,
          alasan: null,
        })
        target.statusFinal = i < lowongan.value.kuota ? 'Diterima' : 'Tidak Lolos'
      }
    }
    submitted.value = true
  } catch (err) {
    errorMessage.value = 'Gagal menyimpan hasil seleksi.'
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap');

.bg-page-custom {
  font-family: 'Plus Jakarta Sans', sans-serif !important;
}
.min-height-page { min-height: calc(100vh - 64px); }
.max-width-content { max-width: 1000px; }
.max-width-info { max-width: 550px; }

.border-custom {
  border: 1px solid #E0F2F1 !important;
}

.border-custom-btn {
  background-color: #004D40 !important;
  color: #CCFF90 !important;
}

.bg-table-header {
  background-color: #F4FBF7 !important;
}

.custom-table th {
  font-size: 0.85rem !important;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.table-row {
  transition: background-color 0.2s ease;
}
.table-row:hover {
  background-color: #F9FBF9;
}

/* Merapikan kolom input teks angka biar di tengah */
.centered-input :deep(input) {
  text-align: center !important;
}
:deep(.v-field) {
  border-radius: 10px !important;
}
</style>