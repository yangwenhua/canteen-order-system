const app = getApp();

function getApiOrigin() {
  return app.globalData.apiBase.replace(/\/api\/?$/, "");
}

function toAssetUrl(url) {
  if (!url) return "";
  if (/^https?:\/\//.test(url) || url.startsWith("/assets/")) return url;
  if (url.startsWith("/")) return `${getApiOrigin()}${url}`;
  return url;
}

function request(path, options = {}) {
  const { method = "GET", data = {} } = options;

  return new Promise((resolve, reject) => {
    wx.request({
      url: `${app.globalData.apiBase}${path}`,
      method,
      data,
      header: {
        "content-type": "application/json"
      },
      success(response) {
        const body = response.data || {};
        if (response.statusCode >= 200 && response.statusCode < 300 && body.code === 0) {
          resolve(body.data);
          return;
        }
        reject(new Error(body.message || "请求失败"));
      },
      fail(error) {
        const message = error && error.errMsg && error.errMsg.includes("fail")
          ? "无法连接后端服务，请确认 server 已启动"
          : "网络请求失败";
        reject(new Error(message));
      }
    });
  });
}

module.exports = {
  request,
  toAssetUrl
};
