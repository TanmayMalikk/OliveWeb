import { defineConfig } from 'vite';
import { existsSync } from 'node:fs';
import { resolve } from 'node:path';

const input = { index: resolve(import.meta.dirname, 'index.html'), presenter: resolve(import.meta.dirname, 'presenter.html'), tour: resolve(import.meta.dirname, 'tour/index.html') };
if (existsSync(resolve(import.meta.dirname, 'poc.html'))) input.poc = resolve(import.meta.dirname, 'poc.html');

const tourTrailingSlashPlugin = () => {
  const redirectTour = (req, res, next) => {
    if (req.url === '/tour' || req.url?.startsWith('/tour?')) {
      res.writeHead(302, { Location: req.url.replace(/^\/tour/, '/tour/') });
      res.end();
      return;
    }
    next();
  };
  return {
    name: 'tour-trailing-slash-redirect',
    configureServer(server) {
      server.middlewares.use(redirectTour);
    },
    configurePreviewServer(server) {
      server.middlewares.use(redirectTour);
    },
  };
};

export default defineConfig({
  plugins: [tourTrailingSlashPlugin()],
  server: {
    host: '127.0.0.1',
    port: 5180,
    strictPort: true,
    allowedHosts: ['.trycloudflare.com'],
    proxy: { '/bridge': { target: 'http://127.0.0.1:8787', ws: true, changeOrigin: true, rewrite: (p) => p.replace(/^\/bridge/, '') } },
  },
  build: { rollupOptions: { input } },
});
