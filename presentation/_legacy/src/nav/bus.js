export const bus = new EventTarget();
export const emit = (type, detail) => bus.dispatchEvent(new CustomEvent(type, { detail }));
export const on = (type, cb) => { const f = (e) => cb(e.detail); bus.addEventListener(type, f); return () => bus.removeEventListener(type, f); };
export const reducedMotion = () => matchMedia('(prefers-reduced-motion: reduce)').matches;
