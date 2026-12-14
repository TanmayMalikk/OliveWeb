// Default bridge base URL: same origin when served by the bridge (port 8787), else the Vite /bridge proxy.
export function defaultBridgeBase() {
  const wsproto = location.protocol === 'https:' ? 'wss:' : 'ws:';
  const host = location.host || '127.0.0.1:8787';
  return location.port === '8787' || !location.host ? `${wsproto}//${host}` : `${wsproto}//${host}/bridge`;
}
