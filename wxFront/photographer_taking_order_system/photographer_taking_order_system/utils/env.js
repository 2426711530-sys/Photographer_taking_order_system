// 环境配置文件
export const ENV_CONFIG = {
  // 本地开发环境
  development: {
    baseUrl: 'http://192.168.1.102:8080',
    skipBrowserWarning: true
  },
  
  // 生产环境 - ngrok 公网地址
  production: {
    baseUrl: 'https://378fe6df14d8.ngrok-free.app',
    skipBrowserWarning: true
  }
};

// 获取当前环境配置
export function getCurrentEnvConfig() {
  // 可以根据实际需要切换环境
  // 比如通过环境变量或者手动切换
  const isProd = false; // 切换到 ngrok 环境
  return isProd ? ENV_CONFIG.production : ENV_CONFIG.development;
}

export default {
  ENV_CONFIG,
  getCurrentEnvConfig
}