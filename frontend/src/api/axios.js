import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use((config) => {
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (user) {
    config.headers['X-User-Id'] = user.idUser
    config.headers['X-User-Role'] = user.role
  }
  return config
})

export const auth = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
}

export const admin = {
  getDosen: () => api.get('/admin/dosen'),
  createDosen: (data) => api.post('/admin/dosen', data),
  updateDosen: (id, data) => api.put(`/admin/dosen/${id}`, data),
  deleteDosen: (id) => api.delete(`/admin/dosen/${id}`),
  getMahasiswa: () => api.get('/admin/mahasiswa'),
  createMahasiswa: (data) => api.post('/admin/mahasiswa', data),
  updateMahasiswa: (id, data) => api.put(`/admin/mahasiswa/${id}`, data),
  deleteMahasiswa: (id) => api.delete(`/admin/mahasiswa/${id}`),
  getLamaran: () => api.get('/admin/lamaran'),
  verifikasiLamaran: (id, data) => api.put(`/admin/lamaran/${id}/verifikasi`, data),
}

export const matakuliah = {
  getAll: () => api.get('/matakuliah'),
  getById: (id) => api.get(`/matakuliah/${id}`),
  create: (data) => api.post('/matakuliah', data),
  update: (id, data) => api.put(`/matakuliah/${id}`, data),
  delete: (id) => api.delete(`/matakuliah/${id}`),
}

export const penawaran = {
  getAll: () => api.get('/penawaran'),
  getById: (id) => api.get(`/penawaran/${id}`),
  create: (data) => api.post('/penawaran', data),
  delete: (id) => api.delete(`/penawaran/${id}`),
}

export const lowongan = {
  getAll: () => api.get('/lowongan'),
  getById: (id) => api.get(`/lowongan/${id}`),
  create: (data) => api.post('/lowongan', data),
  update: (id, data) => api.put(`/lowongan/${id}`, data),
  delete: (id) => api.delete(`/lowongan/${id}`),
}

export const dosen = {
  getPenawaran: (id) => api.get(`/dosen/${id}/penawaran`),
  createPenawaran: (data) => api.post('/dosen/penawaran', data),
  getLowongan: (id) => api.get(`/dosen/${id}/lowongan`),
  createLowongan: (data) => api.post('/dosen/lowongan', data),
  getLamaranByLowongan: (idLowongan) => api.get(`/dosen/lowongan/${idLowongan}/lamaran`),
  seleksiKandidat: (idLamaran, data) => api.put(`/dosen/lamaran/${idLamaran}/seleksi`, data),
}

export const mahasiswa = {
  getProfile: (id) => api.get(`/mahasiswa/${id}`),
  getLowonganAktif: () => api.get('/mahasiswa/lowongan'),
  getLamaran: (id) => api.get(`/mahasiswa/${id}/lamaran`),
  daftarLowongan: (idMahasiswa, idLowongan, data) =>
    api.post(`/mahasiswa/${idMahasiswa}/lamaran/${idLowongan}`, data),
  daftarLowonganWithUpload: (idMahasiswa, idLowongan, formData) =>
    api.post(`/mahasiswa/${idMahasiswa}/lamaran/${idLowongan}/upload`, formData),
}

export const lamaran = {
  getAll: () => api.get('/lamaran'),
  getById: (id) => api.get(`/lamaran/${id}`),
  getByLowongan: (idLowongan) => api.get(`/lamaran/lowongan/${idLowongan}`),
  getByMahasiswa: (idMahasiswa) => api.get(`/lamaran/mahasiswa/${idMahasiswa}`),
}

export const notifikasi = {
  getAll: () => api.get('/notifikasi'),
  getById: (id) => api.get(`/notifikasi/${id}`),
  getByLamaran: (idLamaran) => api.get(`/notifikasi/lamaran/${idLamaran}`),
  create: (data) => api.post('/notifikasi', data),
  kirim: (id) => api.put(`/notifikasi/${id}/kirim`),
}

export default api
