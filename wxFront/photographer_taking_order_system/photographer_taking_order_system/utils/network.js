// 网络状态检查工具
import { getCurrentEnvConfig } from './env.js';

export function checkBackendConnectivity() {
  // 获取当前环境配置
  const config = getCurrentEnvConfig();
  const baseUrl = config.baseUrl;
  
  return new Promise((resolve, reject) => {
    // 尝试连接基础URL而不是特定的actuator端点
    uni.request({
      url: baseUrl,
      method: 'GET',
      timeout: 5000,
      success: (res) => {
        // 如果基础URL可以访问，则认为连接正常
        resolve({ connected: true, message: '后端服务连接正常' });
      },
      fail: (err) => {
        // 如果基础URL无法访问，则认为连接异常
        reject({ 
          connected: false, 
          message: '无法连接到后端服务，请检查：\n1. 后端服务是否启动\n2. 网络连接是否正常\n3. 地址和端口是否正确', 
          error: err 
        });
      }
    });
  });
}

export default {
  checkBackendConnectivity
}