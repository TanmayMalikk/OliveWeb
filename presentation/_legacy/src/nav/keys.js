import { focusState } from './focus.js';

export function initKeys({ manager, demo, autoplay, controls }) {
  const fs = () => { if (document.fullscreenElement) document.exitFullscreen(); else document.documentElement.requestFullscreen?.(); };
  window.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      if (controls.overviewOpen) controls.closeOverview();
      else if (demo.active) demo.exit();
      else if (focusState.deviceFocused) { focusState.deviceFocused = false; manager.stage.setFocused(false); manager.stage.canvas.blur(); demo.live.setInputEnabled(false); }
      return;
    }
    if (focusState.deviceFocused) return; // every other key belongs to the device
    if (e.ctrlKey || e.metaKey || e.altKey) return;
    if (autoplay.on && e.key.toLowerCase() !== 'p') autoplay.stop();
    const k = e.key; let used = true;
    if (k === 'ArrowRight' || k === ' ' || k === 'PageDown') manager.next();
    else if (k === 'ArrowLeft' || k === 'PageUp') manager.prev();
    else if (k === 'Home') manager.go(0);
    else if (k === 'End') manager.go(manager.data.length - 1);
    else if (k === 'f' || k === 'F') fs();
    else if (k === 'd' || k === 'D') demo.toggle();
    else if (k === 'o' || k === 'O') controls.toggleOverview();
    else if (k === 'p' || k === 'P') autoplay.toggle();
    else if (k === 'h' || k === 'H') document.body.classList.toggle('hide-controls');
    else used = false;
    if (used) e.preventDefault();
  });
  // Pointer: clicking the interactive phone focuses the device; clicking anywhere else returns focus to the deck.
  window.addEventListener('pointerdown', (e) => {
    const onPhone = e.target.id === 'live-screen' && manager.stage.interactive;
    if (onPhone) { focusState.deviceFocused = true; manager.stage.setFocused(true); }
    else if (focusState.deviceFocused && !demo.active) { focusState.deviceFocused = false; manager.stage.setFocused(false); manager.stage.canvas.blur(); }
  }, true);
}