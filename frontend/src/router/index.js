import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/auth/LoginView.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/auth/RegisterView.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/mahasiswa',
    component: () => import('../layouts/DashboardLayout.vue'),
    meta: { requiresAuth: true, role: 'mahasiswa' },
    children: [
      {
        path: 'lowongan',
        name: 'mhs-lowongan',
        component: () => import('../views/mahasiswa/DaftarLowongan.vue'),
      },
      {
        path: 'lowongan/:id',
        name: 'mhs-detail-lowongan',
        component: () => import('../views/mahasiswa/DaftarLowonganForm.vue'),
      },
      {
        path: 'status',
        name: 'mhs-status',
        component: () => import('../views/mahasiswa/StatusLamaran.vue'),
      },
    ],
  },
  {
    path: '/dosen',
    component: () => import('../layouts/DosenLayout.vue'),
    meta: { requiresAuth: true, role: 'dosen' },
    children: [
      {
        path: 'lowongan',
        name: 'dosen-lowongan',
        component: () => import('../views/dosen/KelolaLowongan.vue'),
      },
      {
        path: 'lowongan/baru',
        name: 'dosen-buat-lowongan',
        component: () => import('../views/dosen/BuatLowongan.vue'),
      },
      {
        path: 'seleksi/:idLowongan',
        name: 'dosen-seleksi',
        component: () => import('../views/dosen/SeleksiKandidat.vue'),
      },
    ],
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      {
        path: 'dosen',
        name: 'admin-dosen',
        component: () => import('../views/admin/KelolaDosen.vue'),
      },
      {
        path: 'matkul',
        name: 'admin-matkul',
        component: () => import('../views/admin/KelolaMatkul.vue'),
      },
      {
        path: 'mahasiswa',
        name: 'admin-mahasiswa',
        component: () => import('../views/admin/KelolaMahasiswa.vue'),
      },
      {
        path: 'verifikasi',
        name: 'admin-verifikasi',
        component: () => import('../views/admin/VerifikasiDokumen.vue'),
      },
      {
        path: 'laporan',
        name: 'admin-laporan',
        component: () => import('../views/admin/ExportLaporan.vue'),
      },
    ],
  },
  {
    path: '/',
    redirect: '/login',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

function getUser() {
  try {
    return JSON.parse(localStorage.getItem('user'))
  } catch {
    return null
  }
}

function getDashboardPath(role) {
  const map = {
    admin: '/admin/dosen',
    dosen: '/dosen/lowongan',
    mahasiswa: '/mahasiswa/lowongan',
  }
  return map[role] || '/login'
}

router.beforeEach((to, from, next) => {
  const user = getUser()

  if (to.meta.requiresAuth === false) {
    if (user) {
      return next(getDashboardPath(user.role))
    }
    return next()
  }

  if (!user) {
    return next('/login')
  }

  if (to.meta.role && to.meta.role !== user.role) {
    return next(getDashboardPath(user.role))
  }

  next()
})

export default router