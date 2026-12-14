import gsap from 'gsap';

const THEMES = {
  day:   { '--bg': '#EEF2E8', '--fg': '#253322', '--fg2': '#5D6952', '--line': '#CDE0C3', '--pool': 'rgba(255,255,255,0.75)' },
  night: { '--bg': '#314B28', '--fg': '#E3EEDB', '--fg2': '#CDE0C3', '--line': '#75816A', '--pool': 'rgba(150,190,125,0.22)' },
  ink:   { '--bg': '#253322', '--fg': '#E3EEDB', '--fg2': '#CDE0C3', '--line': '#5D6952', '--pool': 'rgba(120,160,100,0.14)' },
};
let current = 'day';
export const currentTheme = () => current;

/** Tween the stage colour variables on :root (letterbox + canvas + text follow). */
export function setTheme(name, { duration = 0.9, immediate = false } = {}) {
  current = name;
  const vars = THEMES[name] || THEMES.day;
  if (immediate) { gsap.killTweensOf(document.documentElement); gsap.set(document.documentElement, vars); return null; }
  return gsap.to(document.documentElement, { ...vars, duration, ease: 'power2.inOut', overwrite: true });
}
