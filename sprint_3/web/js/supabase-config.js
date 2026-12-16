import { createClient } from 'https://esm.sh/@supabase/supabase-js@2.49.1';

export const SUPABASE_URL = 'https://bokjlzkmaoyncflzicsv.supabase.co';
export const SUPABASE_PUBLISHABLE_KEY = 'sb_publishable_eeFKg788Wmhx-k7H5Xwr5A_syMWwc6V';
export const STORAGE_BUCKET = 'productos-imagenes';

export const supabase = createClient(SUPABASE_URL, SUPABASE_PUBLISHABLE_KEY);

export function formatoMoneda(valor) {
  const n = Number(valor || 0);
  return `$ ${n.toFixed(2)}`;
}

export function mostrarToast(mensaje, tipo = 'ok') {
  let el = document.getElementById('fenix-toast');
  if (!el) {
    el = document.createElement('div');
    el.id = 'fenix-toast';
    el.className = 'toast';
    document.body.appendChild(el);
  }
  el.textContent = mensaje;
  el.className = `toast show ${tipo}`;
  clearTimeout(window.__toastTimer);
  window.__toastTimer = setTimeout(() => el.classList.remove('show'), 4200);
}

/**
 * Ilustración SVG vibrante de respaldo cuando un producto aún no tiene foto cargada por el Admin.
 */
export function imagenFallbackProducto(producto) {
  const cat = (producto.categorias?.nombre || producto.categoria_nombre || '').toLowerCase();
  let c1 = '#4f46e5', c2 = '#ec4899', icono = '⚡';
  if (cat.includes('comput')) { c1 = '#4f46e5'; c2 = '#06b6d4'; icono = '💻'; }
  else if (cat.includes('telefon')) { c1 = '#7c3aed'; c2 = '#ec4899'; icono = '📱'; }
  else if (cat.includes('audio') || cat.includes('video')) { c1 = '#f97316'; c2 = '#ec4899'; icono = '🎧'; }
  else if (cat.includes('perif') || cat.includes('monit')) { c1 = '#059669'; c2 = '#06b6d4'; icono = '🖥️'; }
  else if (cat.includes('comp') || cat.includes('acces')) { c1 = '#0284c7'; c2 = '#6366f1'; icono = '🔌'; }

  const marca = (producto.marca || 'FÉNIX').replace(/[<>&"]/g, '');
  const modelo = (producto.modelo || '').replace(/[<>&"]/g, '');
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="480" height="320" viewBox="0 0 480 320">
    <defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="${c1}"/><stop offset="100%" stop-color="${c2}"/>
    </linearGradient></defs>
    <rect width="480" height="320" fill="url(#g)"/>
    <circle cx="410" cy="50" r="95" fill="rgba(255,255,255,0.14)"/>
    <circle cx="60" cy="280" r="80" fill="rgba(255,255,255,0.12)"/>
    <text x="240" y="145" font-size="78" text-anchor="middle">${icono}</text>
    <text x="240" y="218" font-family="Segoe UI, Arial" font-size="24" font-weight="bold" fill="#ffffff" text-anchor="middle">${marca}</text>
    <text x="240" y="248" font-family="Segoe UI, Arial" font-size="16" fill="rgba(255,255,255,0.9)" text-anchor="middle">${modelo}</text>
  </svg>`;
  return 'data:image/svg+xml;charset=UTF-8,' + encodeURIComponent(svg);
}
