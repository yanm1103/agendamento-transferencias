import { createApp } from 'vue'

import App from './App.vue'
import './style.css'
import { startAnalytics } from './utils/analytics'

startAnalytics()
createApp(App).mount('#app')
