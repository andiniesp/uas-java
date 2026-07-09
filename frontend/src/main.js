import { createApp } from 'vue'
import App from './App.vue'
import router from './router'          // ⬅️ TAMBAHIN baris ini

// Vuetify
import 'vuetify/styles'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'

// Icons
import '@mdi/font/css/materialdesignicons.css'

const vuetify = createVuetify({
  components,
  directives,
  theme: {
    defaultTheme: 'light' // Mengatur tema dasar warna terang biar bersih
  }
})

createApp(App)
  .use(vuetify)
  .use(router)                          // ⬅️ TAMBAHIN baris ini
  .mount('#app')