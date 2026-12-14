import { defaultBridgeBase } from './bridgeUrl.js';
// Framework-free live Android stream client (WebCodecs H.264 over WebSocket).
// Events: 'status' {state}, 'bridge-status' {state,serial,model,error}, 'resize' {width,height}, 'fps' {fps,decoded}, 'frame' {t}, 'error' {error}
export class LiveDevice extends EventTarget {
  constructor(canvas, { base, bridge, serial = null, autoReconnect = true } = {}) {
    super();
    this.canvas = canvas; this.ctx = canvas.getContext('2d', { alpha: false, desynchronized: true });
    this.bridge = (base || bridge || defaultBridgeBase()).replace(/\/$/, ''); this.autoReconnect = autoReconnect; this.serial = serial;
    this.ws = null; this.decoder = null; this.meta = null; this.pending = null;
    this.decoded = 0; this._last = 0; this._lastCount = 0; this.fps = 0; this.state = 'idle'; this.closed = true;
  }
  _emit(type, detail) { this.dispatchEvent(new CustomEvent(type, { detail })); }
  _status(state) { this.state = state; this._emit('status', { state }); }
  connect() {
    this.closed = false; this._status('connecting');
    const ws = this.ws = new WebSocket(this.bridge + '/video' + (this.serial ? '?serial=' + encodeURIComponent(this.serial) : ''));
    ws.binaryType = 'arraybuffer';
    ws.onopen = () => { this._retry = 0; this._status('connected'); };
    ws.onmessage = (e) => (typeof e.data === 'string' ? this._onText(JSON.parse(e.data)) : this._onPacket(e.data));
    ws.onclose = () => {
      this._status('disconnected');
      if (!this.closed && this.autoReconnect) { this._retry = Math.min((this._retry || 0) + 1, 5); setTimeout(() => !this.closed && this.connect(), 600 * this._retry); }
    };
    ws.onerror = () => {};
    clearInterval(this._fpsTimer);
    this._fpsTimer = setInterval(() => {
      const now = performance.now(), dt = (now - this._last) / 1000;
      this.fps = (this.decoded - this._lastCount) / dt; this._last = now; this._lastCount = this.decoded;
      this._emit('fps', { fps: this.fps, decoded: this.decoded });
    }, 1000);
  }
  // Ask the bridge for a fresh keyframe (e.g. after the canvas was hidden/shown or the decoder reset).
  keyframe() { this.needKey = true; if (this.ws?.readyState === 1) this.ws.send(JSON.stringify({ t: 'keyframe' })); }
  disconnect() { this.closed = true; clearInterval(this._fpsTimer); this.ws?.close(); this._closeDecoder(); }
  _closeDecoder() { try { if (this.decoder && this.decoder.state !== 'closed') this.decoder.close(); } catch {} this.decoder = null; }
  _onText(m) {
    if (m.type === 'meta') {
      const changed = !this.meta || this.meta.codecString !== m.codecString || this.meta.width !== m.width || this.meta.height !== m.height;
      this.meta = m;
      if (changed) { this._setupDecoder(); this._emit('resize', { width: m.width, height: m.height }); }
    } else if (m.type === 'status') { this.bridgeStatus = m; this._emit('bridge-status', m); }
  }
  _setupDecoder() {
    this._closeDecoder();
    this.needKey = true;
    this.decoder = new VideoDecoder({
      output: (frame) => {
        const c = this.canvas;
        if (c.width !== frame.displayWidth || c.height !== frame.displayHeight) { c.width = frame.displayWidth; c.height = frame.displayHeight; }
        this.ctx.drawImage(frame, 0, 0); frame.close(); this.decoded++;
        this._emit('frame', { t: performance.now() });
      },
      error: (e) => { this._emit('error', { error: String(e) }); this.needKey = true; this.decoder = null; this.keyframe(); },
    });
    this.decoder.configure({ codec: this.meta.codecString, optimizeForLatency: true, hardwareAcceleration: 'no-preference' });
  }
  _requestKey() { this.onNeedKeyframe?.(); }
  _onPacket(buf) {
    const dv = new DataView(buf); const kind = dv.getUint8(0);
    if (!this.decoder) { if (this.meta) { this._setupDecoder(); } else return; }
    if (this.needKey && kind !== 2) return;
    if (kind === 2) this.needKey = false;
    if (this.decoder.decodeQueueSize > 8 && kind !== 2) { this.needKey = true; this.keyframe(); return; } // overloaded: resync on next key
    try {
      this.decoder.decode(new EncodedVideoChunk({ type: kind === 2 ? 'key' : 'delta', timestamp: dv.getFloat64(1), data: new Uint8Array(buf, 9) }));
    } catch (e) { this.needKey = true; this._emit('error', { error: String(e) }); }
  }
}
