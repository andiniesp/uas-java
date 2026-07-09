<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

function logout() {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<template>
  <v-app style="background-color: #FDFDFB; font-family: 'Plus Jakarta Sans', sans-serif;">
    
    <!-- NAVBAR ATAS: Sesuai Persis dengan Mahasiswa -->
    <v-app-bar color="teal-darken-4" elevation="0" class="px-4">
      <div class="d-flex align-center text-white me-4">
        <v-icon icon="mdi-book-graduation-variant" color="light-green-accent-2" class="mr-2" size="26"></v-icon>
        <span class="text-h6 font-weight-bold tracking-wide text-white">
          ASDOS<span class="font-weight-light text-light-green-accent-2">HUB</span>
        </span>
        <!-- Penanda Role Dosen -->
        <v-chip size="x-small" color="light-green-accent-2" variant="outlined" class="ml-2 font-weight-bold">DOSEN</v-chip>
      </div>

      <v-spacer></v-spacer>
      
      <v-btn prepend-icon="mdi-logout" variant="text" color="light-green-accent-2" class="text-capitalize rounded-pill" @click="logout">
        Keluar
      </v-btn>
    </v-app-bar>

    <!-- SIDEBAR KIRI: Lebar 290 & Padding pa-4 Sesuai Ekspektasi -->
    <v-navigation-drawer permanent floating class="bg-teal-darken-4 pa-4" width="290">
      <v-list class="pa-0 bg-transparent">
        
        <!-- 1. Menu Kelola Lowongan -->
        <v-list-item
          to="/dosen/lowongan"
          prepend-icon="mdi-file-document-multiple-outline"
          title="Kelola Lowongan"
          class="custom-side-item mb-3"
          active-class="lime-active-state"
        ></v-list-item>

        <!-- 2. Menu Buat Lowongan -->
        <v-list-item
          to="/dosen/lowongan/baru"
          prepend-icon="mdi-plus-circle-outline"
          title="Buat Lowongan"
          class="custom-side-item mb-3"
          active-class="lime-active-state"
        ></v-list-item>

        <!-- 3. Menu Seleksi Kandidat -->
        <v-list-item
          to="/dosen/lowongan"
          prepend-icon="mdi-account-group-outline"
          title="Seleksi Kandidat"
          class="custom-side-item mb-3"
          active-class="lime-active-state"
        ></v-list-item>
        
      </v-list>
    </v-navigation-drawer>

    <!-- AREA KONTEN UTAMA -->
    <v-main>
      <router-view></router-view>
    </v-main>

  </v-app>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap');

/* Struktur Utama Menu Sidebar */
.custom-side-item {
  border-radius: 28px !important;
  color: #E0F2F1 !important; 
  font-weight: 500;
  padding: 12px 24px !important;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

/* HOVER & ACTIVE STATE: Menyala Hijau Lime Sempurna */
.custom-side-item:hover,
.lime-active-state {
  background-color: #CCFF90 !important; 
  color: #004D40 !important; 
  font-weight: 700 !important;
}

.custom-side-item:hover :deep(.v-icon),
.lime-active-state :deep(.v-icon) {
  color: #004D40 !important;
}

.custom-side-item:hover {
  transform: translateX(4px);
}
</style>