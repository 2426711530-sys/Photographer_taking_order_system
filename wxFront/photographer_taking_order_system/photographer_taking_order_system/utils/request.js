// 封装带token的请求
import { getCurrentEnvConfig } from './env.js';
import wsManager from './ws.js';

// ✅ 使用 npm  包方式引入 JSEncrypt
// 现在 miniprogram_npm 目录已经存在，可以直接引入
let JSEncrypt;
try {
  // 尝试从本地工具目录引入
  JSEncrypt = require('./jsencrypt/bin/jsencrypt.min.js');
  if (JSEncrypt.JSEncrypt) JSEncrypt = JSEncrypt.JSEncrypt;
  else if (JSEncrypt.default) JSEncrypt = JSEncrypt.default;
} catch (e) {
  console.error('JSEncrypt导入失败:', e);
  // 备用方案
  JSEncrypt = typeof window !== 'undefined' && window.JSEncrypt ? window.JSEncrypt : null;
}

// 获取当前环境配置
const config = getCurrentEnvConfig();
const baseUrl = config.baseUrl;

// 存储公钥
let publicKey = null;

// 获取公钥
export async function getPublicKey() {
  if (publicKey) return publicKey;
  
  try {
    const res = await uni.request({
      url: baseUrl + '/api/public/getPublicKey',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        ...(baseUrl.includes('ngrok') && { 'ngrok-skip-browser-warning': 'true' })
      }
    });
    
    console.log('获取公钥接口响应:', res);
    
    // 更宽松的解析逻辑
    if (res.statusCode === 200 && res.data) {
      // 直接检查res.data是否有publicKey字段
      if (res.data.publicKey) {
        publicKey = res.data.publicKey;
        console.log('成功获取公钥(路径1):', publicKey);
        return publicKey;
      }
      
      // 检查res.data.data是否有publicKey字段
      if (res.data.data && res.data.data.publicKey) {
        publicKey = res.data.data.publicKey;
        console.log('成功获取公钥(路径2):', publicKey);
        return publicKey;
      }
      
      // 检查是否有其他可能的嵌套结构
      console.log('响应数据结构:', JSON.stringify(res.data, null, 2));
    }
    
    throw new Error('获取公钥失败: 无法从响应中提取公钥数据');
  } catch (error) {
    console.error('获取公钥失败:', error);
    throw new Error('获取公钥失败: ' + (error.message || '未知错误'));
  }
}

// 加密设备信息
export async function encryptDeviceInfo() {
  
  const systemInfo = wx.getSystemInfoSync();
  const deviceInfo = `${systemInfo.brand}|${systemInfo.model}`;
  
  // 使用公钥加密设备信息（暂时不加密）

  return deviceInfo;
}

// RSA加密函数 - 修改后的版本
export async function encryptWithPublicKey(data, publicKey) {
  try {
    console.log('JSEncrypt 对象:', JSEncrypt);
    console.log('原始公钥:', publicKey);
    console.log('待加密数据:', data);
    
    // 格式化公钥，确保正确的PEM格式
    let formattedPublicKey = publicKey;
    if (publicKey) {
      // 清理公钥中的多余空格和换行
      let cleanKey = publicKey.replace(/\s+/g, ' ')
                             .replace(/\\n/g, '\n')
                             .trim();
      
      // 检查是否已经有PEM格式
      if (!cleanKey.startsWith('-----BEGIN PUBLIC KEY-----')) {
        // 添加PEM头
        cleanKey = '-----BEGIN PUBLIC KEY-----\n' + cleanKey;
      }
      
      if (!cleanKey.endsWith('-----END PUBLIC KEY-----')) {
        // 添加PEM尾
        cleanKey = cleanKey + '\n-----END PUBLIC KEY-----';
      }
      
      // 确保中间部分正确换行（每64个字符一行）
      const parts = cleanKey.split('\n');
      let finalKey = parts[0] + '\n'; // PEM头
      
      for (let i = 1; i < parts.length - 1; i++) {
        // 处理中间的密钥内容
        let content = parts[i].replace(/\s/g, ''); // 移除所有空格
        // 每64个字符添加一个换行
        for (let j = 0; j < content.length; j += 64) {
          finalKey += content.substring(j, j + 64) + '\n';
        }
      }
      
      finalKey += parts[parts.length - 1]; // PEM尾
      formattedPublicKey = finalKey;
    }
    
    console.log('格式化后公钥:', formattedPublicKey);
    
    // 兼容不同的 JSEncrypt 导出格式
    let EncryptClass;
    if (typeof JSEncrypt === 'function') {
      EncryptClass = JSEncrypt;
    } else if (JSEncrypt.JSEncrypt) {
      EncryptClass = JSEncrypt.JSEncrypt;
    } else if (JSEncrypt.default) {
      EncryptClass = JSEncrypt.default;
    } else {
      throw new Error('无法找到 JSEncrypt 构造函数');
    }
    
    const encrypt = new EncryptClass();
    encrypt.setPublicKey(formattedPublicKey);
    
    // 如果数据太长，先进行处理
    let processedData = data;
    if (data && data.length > 50) {
      // 对于长数据，我们使用一种简化的处理方式：截取前50个字符并添加长度信息
      processedData = `len:${data.length}|data:${data.substring(0, 40)}`;
      console.log('数据过长，使用处理后的数据进行加密:', processedData);
    }
    
    // 加密数据
    const encrypted = encrypt.encrypt(processedData);
    
    console.log('加密结果:', encrypted);
    
    if (encrypted === false || encrypted === null || encrypted === undefined) {
      throw new Error('加密失败，可能是数据过长或公钥格式不正确');
    }
    
    return encrypted;
  } catch (error) {
    console.error('RSA加密失败:', error);
    throw new Error('RSA加密失败: ' + error.message);
  }
}


// 刷新token的函数
let isRefreshing = false;
let failedQueue = [];

const processQueue = (error, token = null) => {
  failedQueue.forEach(prom => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  
  failedQueue = [];
};

const refreshToken = async () => {
  // 获取系统信息
  const systemInfo = wx.getSystemInfoSync();
  // 使用简化的设备信息格式
  const deviceInfo = `${systemInfo.brand}|${systemInfo.model}`;
  
  return new Promise((resolve, reject) => {
    // 发起刷新token的请求，需要携带cookie
    uni.request({
      url: baseUrl + '/wx_login/refresh',
      method: 'POST',
      withCredentials: true,
      header: {
        'Content-Type': 'application/json',
        ...(baseUrl.includes('ngrok') && { 'ngrok-skip-browser-warning': 'true' })
      },
      data: {
        refreshToken: uni.getStorageSync('refreshToken'),
        encryptedDeviceInfo: deviceInfo
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data && res.data.data) {
          const newAccessToken = res.data.data.accessToken;
          // 保存新的accessToken到本地存储
          try {
            uni.setStorageSync('token', newAccessToken);
            resolve(newAccessToken);
          } catch (e) {
            console.error('保存新token失败', e);
            reject(e);
          }
        } else {
          // 刷新失败，需要重新登录
          reject(new Error('Token刷新失败'));
        }
      },
      fail: (err) => {
        console.error('刷新token请求失败', err);
        reject(err);
      }
    });
  });
};

// 登录函数
export async function login(code, encryptedData, iv, encryptedDeviceInfo) {
  // 确保公钥已获取
  if (!publicKey) {
    await getPublicKey();
  }
  
  try {
    const res = await uni.request({
      url: baseUrl + '/wx_login/login',
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        ...(baseUrl.includes('ngrok') && { 'ngrok-skip-browser-warning': 'true' })
      },
      data: {
        code: code,
        encryptedData: encryptedData,
        iv: iv,
        encryptedDeviceInfo: encryptedDeviceInfo
      }
    });

    if (res.statusCode === 200 && res.data) {
      // 兼容后端返回结构：可能是 { data:{accessToken,refreshToken} } 或直接 { accessToken, refreshToken }
      const dataLayer = res.data.data || res.data;
      const accessToken = dataLayer.accessToken;
      const refreshToken = dataLayer.refreshToken;

      if (!accessToken) {
        console.error('登录响应未包含 accessToken，响应体:', JSON.stringify(res.data));
        throw new Error(res.data?.message || '登录失败：未获取到 accessToken');
      }

      // 保存 refreshToken 到本地存储（存在则保存）
      try {
        if (refreshToken) uni.setStorageSync('refreshToken', refreshToken);
      } catch (e) {
        console.error('保存 refreshToken 失败', e);
      }

      // 登录成功后：建立 WebSocket 长连接（用于全局通知/会话）
      try {
        console.log('登录成功，准备建立 WebSocket 长连接');
        wsManager.connect(accessToken);
      } catch (e) {
        console.warn('WebSocket 连接初始化失败（忽略，不影响登录流程）:', e);
      }

      return { accessToken, refreshToken };
    } else {
      throw new Error(res.data?.message || `登录失败：HTTP ${res.statusCode}`);
    }
  } catch (error) {
    console.error('登录请求失败:', error);
    throw error;
  }
}
export function request(options) {
  // 获取存储的token
  const token = uni.getStorageSync('token');
  
  // 设置默认请求头
  if (!options.header) {
    options.header = {};
  }
  
  // 如果有token，则添加到Authorization头中
  if (token) {
    // 后端需要完整的Bearer token格式
    options.header.Authorization = token.startsWith('Bearer ') ? token : 'Bearer ' + token;
  }
  
  // 设置默认Content-Type
  if (!options.header['Content-Type']) {
    options.header['Content-Type'] = 'application/json';
  }
  
  // 添加ngrok跳过浏览器警告的头信息
  if (baseUrl.includes('ngrok')) {
    options.header['ngrok-skip-browser-warning'] = 'true';
  }
  
  // 完整的URL
  if (options.url && !options.url.startsWith('http')) {
    options.url = baseUrl + options.url;
  }
  
  // 添加超时时间
  options.timeout = options.timeout || 10000;
  
  // 设置携带cookie凭证
  if (options.withCredentials === undefined) {
    options.withCredentials = true;
  }
  
  console.log('发送请求:', {
    url: options.url,
    method: options.method,
    data: options.data,
    header: options.header,
    withCredentials: options.withCredentials
  });
  
  // 返回Promise
  return new Promise((resolve, reject) => {
    const originalRequest = { ...options };
    
    options.success = (res) => {
      console.log('请求成功:', res);
      // 检查响应状态码
      if (res.statusCode >= 200 && res.statusCode < 300) {
        // 正常响应
        // 检查响应头中是否有新的token
        if (res.header && res.header.Authorization) {
          // 更新本地存储的token（可能是刷新后的token）
          try {
            uni.setStorageSync('token', res.header.Authorization);
          } catch (e) {
            console.error('更新token失败', e);
          }
        }
        resolve(res);
      } else if (res.statusCode === 401) {
        // token过期，需要刷新
        console.log('Token过期，尝试刷新');
        
        const retryOriginalRequest = new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        });
        
        if (!isRefreshing) {
          isRefreshing = true;
          
          refreshToken()
            .then(newToken => {
              // 更新原始请求的token
              originalRequest.header = originalRequest.header || {};
              originalRequest.header.Authorization = newToken.startsWith('Bearer ') ? newToken : 'Bearer ' + newToken;
              processQueue(null, newToken);
              
              // 重新发送原始请求
              uni.request(originalRequest);
            })
            .catch(err => {
              processQueue(err, null);
              console.error('Token刷新失败，需要重新登录', err);
              uni.showToast({
                title: '登录已过期，请重新登录',
                icon: 'none',
                duration: 3000
              });
              // 清除本地存储的token
              uni.removeStorageSync('token');
              uni.removeStorageSync('refreshToken');
              // 可以跳转到登录页面
              uni.redirectTo({ url: '/pages/index/index' });
            })
            .finally(() => {
              isRefreshing = false;
            });
        }
        
        return retryOriginalRequest.then((newToken) => {
          // 使用新token重新发送请求
          originalRequest.header = originalRequest.header || {};
          originalRequest.header.Authorization = newToken.startsWith('Bearer ') ? newToken : 'Bearer ' + newToken;
          return new Promise((resolve, reject) => {
            uni.request({
              ...originalRequest,
              success: resolve,
              fail: reject
            });
          });
        }).then(resolve).catch(reject);
      } else {
        // 其他错误响应
        console.error('请求返回错误状态码:', res.statusCode, res);
        uni.showToast({
          title: '服务器错误: ' + res.statusCode,
          icon: 'none',
          duration: 3000
        });
        reject(new Error('服务器错误: ' + res.statusCode));
      }
    };
    
    options.fail = (err) => {
      console.error('请求失败:', err);
      // 提供更详细的错误信息
      let errMsg = '网络请求失败';
      if (err.errMsg) {
        errMsg = err.errMsg;
      }
      
      uni.showModal({
        title: '网络错误',
        content: errMsg + '\n请检查网络连接和服务器状态',
        showCancel: false
      });
      
      reject(err);
    };
    
    // 调用uni.request发送请求
    uni.request(options);
  });
}

export default {
  request,
  getPublicKey,
  encryptDeviceInfo,
  login,
  encryptWithPublicKey
}