export const ENV_CONFIG = {
  development: {
    baseUrl: 'http://192.168.1.102:8080',
    skipBrowserWarning: true
  },
  production: {
    baseUrl: 'https://378fe6df14d8.ngrok-free.app',
    skipBrowserWarning: true
  }
}

export function getCurrentEnvConfig() {
  const isProd = false
  return isProd ? ENV_CONFIG.production : ENV_CONFIG.development
}
