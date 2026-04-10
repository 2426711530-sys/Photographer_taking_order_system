
/**
 * 轮询检测图片链接是否可用
 * @param {String} url 图片地址
 * @param {Number} maxRetries 最大重试次数，默认 20 次 (20秒)
 * @param {Number} interval 重试间隔，默认 1000 ms
 * @returns {Promise}
 */
export function pollImageAvailability(url, maxRetries = 20, interval = 1000) {
    // 如果是本地路径，直接返回
    if (!url || url.startsWith('wxfile://') || url.startsWith('http://tmp/') || url.startsWith('blob:') || url.startsWith('file://')) {
        return Promise.resolve(url);
    }

    return new Promise((resolve, reject) => {
        let attempts = 0;

        const check = () => {
            attempts++;
            uni.request({
                url: url,
                method: 'HEAD', 
                success: (res) => {
                    // 200-299 成功
                    if (res.statusCode >= 200 && res.statusCode < 300) {
                        resolve(url);
                    } else {
                        // 403/404 等待重试
                        if (attempts < maxRetries) {
                            setTimeout(check, interval);
                        } else {
                            // 超过重试次数，reject
                            reject(new Error(`Image not available after ${maxRetries} attempts`));
                        }
                    }
                },
                fail: (err) => {
                    // 网络错误等待重试
                    if (attempts < maxRetries) {
                        setTimeout(check, interval);
                    } else {
                        reject(new Error('Network error checking image'));
                    }
                }
            });
        };

        check();
    });
}
