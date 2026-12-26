type AnalyticsEvent =
  | 'fee-simulated'
  | 'confirmation-opened'
  | 'transfer-scheduled'
  | 'request-rejected'
  | 'filter-used'

interface Umami {
  track(event: string, data?: Record<string, string>): unknown
}

// Só existe na versão hospedada, então quem roda o projeto na própria máquina não é medido
const websiteId = import.meta.env.VITE_UMAMI_WEBSITE_ID

export const analyticsEnabled = !!websiteId

export function startAnalytics() {
  if (!websiteId) return
  const script = document.createElement('script')
  script.src = 'https://cloud.umami.is/script.js'
  script.defer = true
  script.dataset.websiteId = websiteId
  document.head.append(script)
}

// Nunca enviar contas, valores ou textos digitados aqui pois os dados vão para um serviço externo. Se o script não
// carregar, por exemplo com um bloqueador de anúncios, o evento é ignorado e a tela continua funcionando
export function track(event: AnalyticsEvent, data?: Record<string, string>) {
  ;(window as { umami?: Umami }).umami?.track(event, data)
}
