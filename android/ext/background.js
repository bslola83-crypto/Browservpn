// Скелет: fail-closed прокси + native messaging с ядром VPN.
// Пока ядро не подтвердило запуск, весь трафик уходит в «чёрную дыру».
const BLACKHOLE = { type: "socks", host: "127.0.0.1", port: 1, proxyDNS: true, failoverTimeout: 1 };

let proxyInfo = null; // {host, port} от ядра, либо {direct: true} (DEV, без прокси)

const nativeReady = browser.runtime.getPlatformInfo().then(({ os }) =>
  os === "android" ? "browser" : "com.yourbrand.vpncore"
);

async function send(msg) {
  const app = await nativeReady;
  return browser.runtime.sendNativeMessage(app, msg);
}

browser.proxy.onRequest.addListener(
  () => !proxyInfo ? BLACKHOLE
    : proxyInfo.direct ? { type: "direct" }
    : { type: "socks", host: proxyInfo.host, port: proxyInfo.port, proxyDNS: true },
  { urls: ["<all_urls>"] }
);

browser.proxy.onError.addListener(() => { /* ошибка прокси = запрос не пройдёт, это fail-closed */ });

async function startVpn() {
  try {
    const r = await send({ cmd: "start" });
    proxyInfo = r && r.ok ? (r.direct ? { direct: true } : { host: r.host, port: r.port }) : null;
  } catch (e) {
    proxyInfo = null;
  }
  return !!proxyInfo;
}

async function stopVpn() {
  proxyInfo = null;            // сначала закрываем трафик, потом гасим ядро
  try { await send({ cmd: "stop" }); } catch (e) {}
}

// Handshake: делегат на стороне приложения может появиться позже background.
// Повторяем, пока не получим ответ.
(async function boot() {
  for (let i = 0; i < 20; i++) {
    if (await startVpn()) return;
    await new Promise(r => setTimeout(r, 500));
  }
})();

browser.runtime.onMessage.addListener(async (m) => {
  if (m === "stop") return stopVpn();
  if (m === "start") return startVpn();
  if (m === "status") return { up: !!proxyInfo };
});
