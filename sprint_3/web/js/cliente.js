import { supabase, formatoMoneda, mostrarToast, imagenFallbackProducto } from './supabase-config.js';
import { imprimirFacturaComprobante } from './pdf-factura.js';

let perfil = null;
let ivaPct = 15.0;
let categorias = [];
let productos = [];
let categoriaActiva = 0;
let carrito = [];
let misFacturas = [];

// ======================== NAVEGACIÓN ========================
document.querySelectorAll('[data-ctab]').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('[data-ctab]').forEach(b => b.style.background = 'rgba(255,255,255,0.14)');
    btn.style.background = 'rgba(255,255,255,0.28)';
    const id = btn.dataset.ctab;
    document.querySelectorAll('.client-sec').forEach(s => s.classList.toggle('hidden', s.id !== id));
    if (id === 'ctab-facturas') cargarMisFacturas();
  });
});

document.getElementById('btnLogoutCliente').addEventListener('click', async () => {
  await supabase.auth.signOut();
  window.location.href = 'index.html';
});

// ======================== INICIO ========================
async function iniciar() {
  const { data: { session } } = await supabase.auth.getSession();
  if (!session) { window.location.href = 'index.html'; return; }

  const { data: p, error } = await supabase.rpc('mi_perfil');
  if (error || !p?.autenticado) { window.location.href = 'index.html'; return; }
  perfil = p;

  document.getElementById('lblClienteInfo').textContent = `${p.nombre} (${p.correo})`;
  if (p.tipo === 'ADMIN') {
    document.getElementById('btnVolverAdmin').classList.remove('hidden');
  } else {
    document.getElementById('pfTipo').value = p.tipo_identificacion || 'CEDULA';
    document.getElementById('pfIdent').value = p.identificacion || '';
    document.getElementById('pfNombre').value = p.nombre || '';
    document.getElementById('pfCorreo').value = p.correo || '';
    document.getElementById('pfDir').value = p.direccion || '';
    document.getElementById('pfTel').value = p.telefono || '';
  }

  await cargarIva();
  await cargarCategorias();
  await cargarProductos();
  await cargarMisFacturas();
}

async function cargarIva() {
  const { data } = await supabase.from('parametros').select('valor').eq('clave', 'IVA_PORCENTAJE').single();
  ivaPct = Number(data?.valor || 15.0);
  document.getElementById('cIvaLbl').textContent = `IVA (${ivaPct}%):`;
}

async function cargarCategorias() {
  const { data } = await supabase.from('categorias').select('*').eq('activo', true).order('nombre');
  categorias = data || [];
  const box = document.getElementById('chipsCategorias');
  box.innerHTML = `<button class="chip active" data-cat="0">Todas</button>` +
    categorias.map(c => `<button class="chip" data-cat="${c.id}">${c.nombre}</button>`).join('');
  box.querySelectorAll('.chip').forEach(ch => {
    ch.addEventListener('click', () => {
      box.querySelectorAll('.chip').forEach(x => x.classList.remove('active'));
      ch.classList.add('active');
      categoriaActiva = Number(ch.dataset.cat);
      renderTienda();
    });
  });
}

async function cargarProductos() {
  const { data, error } = await supabase
    .from('productos')
    .select('*, categorias(nombre)')
    .eq('activo', true)
    .order('nombre');
  if (error) { mostrarToast(error.message, 'err'); return; }
  productos = data || [];
  renderTienda();
}

function renderTienda() {
  const q = (document.getElementById('txtBuscarTienda').value || '').trim().toLowerCase();
  const filtrados = productos.filter(p => {
    if (categoriaActiva > 0 && p.categoria_id !== categoriaActiva) return false;
    if (!q) return true;
    return [p.codigo_sku, p.nombre, p.marca, p.modelo, p.descripcion].some(v => (v || '').toLowerCase().includes(q));
  });

  const grid = document.getElementById('gridTienda');
  if (filtrados.length === 0) {
    grid.innerHTML = '<div class="card"><p style="color:var(--muted)">No se encontraron equipos electrónicos con ese criterio.</p></div>';
    return;
  }

  grid.innerHTML = filtrados.map(p => {
    const imgSrc = p.imagen_url || imagenFallbackProducto(p);
    const agotado = p.stock_actual <= 0;
    const stockBadge = agotado
      ? '<span class="badge badge-red">Agotado</span>'
      : (p.stock_actual <= p.stock_minimo
        ? `<span class="badge badge-amber">Quedan ${p.stock_actual}</span>`
        : `<span class="badge badge-green">Stock: ${p.stock_actual}</span>`);
    return `
      <article class="product-card">
        <div class="product-img-box">
          <img src="${imgSrc}" alt="${p.nombre}" />
        </div>
        <div class="product-body">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
            <span class="badge badge-indigo">${p.categorias?.nombre || ''}</span>
            ${stockBadge}
          </div>
          <h3 style="font-size:1rem;font-weight:800">${p.nombre}</h3>
          <div style="font-size:0.82rem;color:var(--muted)">${p.marca} • ${p.modelo} • <strong>${p.meses_garantia} meses garantía</strong></div>
          <p style="font-size:0.8rem;color:var(--muted)">${p.descripcion || ''}</p>
          <div style="margin-top:auto;padding-top:10px;display:flex;justify-content:space-between;align-items:center;gap:8px">
            <span class="product-price">${formatoMoneda(p.precio_venta)}</span>
            <button class="btn btn-sm btn-client" data-add-prod="${p.id}" ${agotado ? 'disabled' : ''}>
              ${agotado ? 'Sin stock' : '+ Agregar'}
            </button>
          </div>
        </div>
      </article>`;
  }).join('');

  grid.querySelectorAll('[data-add-prod]').forEach(btn => {
    btn.addEventListener('click', () => agregarAlCarrito(Number(btn.dataset.addProd)));
  });
}

document.getElementById('txtBuscarTienda').addEventListener('input', renderTienda);

// ======================== CARRITO ========================
function agregarAlCarrito(prodId) {
  const prod = productos.find(p => p.id === prodId);
  if (!prod) return;
  const existente = carrito.find(i => i.producto.id === prodId);
  const nuevaCant = (existente ? existente.cantidad : 0) + 1;
  if (nuevaCant > prod.stock_actual) {
    mostrarToast(`Stock máximo alcanzado para ${prod.nombre} (${prod.stock_actual} disponibles).`, 'err');
    return;
  }
  if (existente) existente.cantidad = nuevaCant;
  else carrito.push({ producto: prod, cantidad: 1 });
  renderCarrito();
}

function renderCarrito() {
  const cont = document.getElementById('listaCarrito');
  const totalItems = carrito.reduce((s, i) => s + i.cantidad, 0);
  document.getElementById('badgeCartCount').textContent = `${totalItems} ítems`;

  if (carrito.length === 0) {
    cont.innerHTML = '<p style="color:var(--muted);font-size:0.88rem">Tu carrito está vacío. Selecciona productos del catálogo.</p>';
  } else {
    cont.innerHTML = carrito.map((item, idx) => `
      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;padding:10px;border-radius:10px;background:#f8faff;border:1px solid var(--border)">
        <div style="flex:1">
          <div style="font-weight:700;font-size:0.86rem">${item.producto.nombre}</div>
          <div style="font-size:0.78rem;color:var(--muted)">${formatoMoneda(item.producto.precio_venta)} c/u</div>
        </div>
        <div style="display:flex;align-items:center;gap:5px">
          <button class="btn btn-sm btn-outline" data-dec="${idx}">-</button>
          <strong>${item.cantidad}</strong>
          <button class="btn btn-sm btn-outline" data-inc="${idx}">+</button>
          <button class="btn btn-sm btn-danger" data-del="${idx}">✕</button>
        </div>
      </div>`).join('');

    cont.querySelectorAll('[data-dec]').forEach(b => b.addEventListener('click', () => {
      const i = Number(b.dataset.dec);
      if (carrito[i].cantidad > 1) carrito[i].cantidad--;
      else carrito.splice(i, 1);
      renderCarrito();
    }));
    cont.querySelectorAll('[data-inc]').forEach(b => b.addEventListener('click', () => {
      const i = Number(b.dataset.inc);
      if (carrito[i].cantidad + 1 > carrito[i].producto.stock_actual) {
        mostrarToast('No hay más stock disponible de este equipo.', 'err');
        return;
      }
      carrito[i].cantidad++;
      renderCarrito();
    }));
    cont.querySelectorAll('[data-del]').forEach(b => b.addEventListener('click', () => {
      carrito.splice(Number(b.dataset.del), 1);
      renderCarrito();
    }));
  }

  let subIva = 0, subCero = 0;
  carrito.forEach(i => {
    const sub = i.cantidad * Number(i.producto.precio_venta);
    if (i.producto.grava_iva) subIva += sub;
    else subCero += sub;
  });
  const iva = subIva * (ivaPct / 100);
  const total = subIva + subCero + iva;

  document.getElementById('cSubIva').textContent = formatoMoneda(subIva);
  document.getElementById('cSubCero').textContent = formatoMoneda(subCero);
  document.getElementById('cIvaVal').textContent = formatoMoneda(iva);
  document.getElementById('cTotal').textContent = formatoMoneda(total);
}

document.getElementById('btnConfirmarCompra').addEventListener('click', async () => {
  if (carrito.length === 0) { mostrarToast('Agrega al menos un producto al carrito.', 'err'); return; }
  if (perfil.tipo !== 'CLIENTE') {
    mostrarToast('Estás en vista previa como Admin. Inicia sesión como cliente (diego@gmail.com) para comprar.', 'err');
    return;
  }
  const btn = document.getElementById('btnConfirmarCompra');
  btn.disabled = true;
  btn.textContent = 'Procesando en Supabase...';
  try {
    const items = carrito.map(i => ({ producto_id: i.producto.id, cantidad: i.cantidad }));
    const { data, error } = await supabase.rpc('confirmar_venta_y_facturar', {
      p_cliente_id: perfil.cliente_id,
      p_items: items
    });
    if (error) throw error;
    carrito = [];
    renderCarrito();
    await cargarProductos();
    await cargarMisFacturas();
    mostrarToast(`¡Compra confirmada! Factura ${data.numero_secuencial} emitida por ${formatoMoneda(data.total)}.`, 'ok');
    document.querySelector('[data-ctab="ctab-facturas"]').click();
  } catch (err) {
    mostrarToast(err.message || 'No se pudo confirmar la compra.', 'err');
  } finally {
    btn.disabled = false;
    btn.textContent = '✅ Confirmar Compra y Emitir Factura';
  }
});

// ======================== MIS FACTURAS & PAGOS ========================
async function cargarMisFacturas() {
  const { data } = await supabase
    .from('facturas')
    .select('*, clientes(*), pagos(*), ventas(numero_venta, detalle_venta(*, productos(codigo_sku, nombre, marca, modelo, meses_garantia)))')
    .order('id', { ascending: false });
  misFacturas = data || [];
  const tbody = document.getElementById('tblMisFacturas');
  tbody.innerHTML = misFacturas.length === 0
    ? '<tr><td colspan="8" style="text-align:center;color:var(--muted)">Aún no tienes facturas. ¡Realiza tu primera compra en la tienda!</td></tr>'
    : misFacturas.map(f => {
      const pagado = (f.pagos || []).reduce((s, p) => s + Number(p.monto || 0), 0);
      const saldo = Math.max(0, Number(f.total) - pagado);
      const bCls = f.estado === 'PAGADA' ? 'badge-green' : (f.estado === 'ANULADA' ? 'badge-red' : 'badge-amber');
      return `
        <tr>
          <td><strong>${f.numero_secuencial}</strong></td>
          <td>${new Date(f.fecha_emision).toLocaleString('es-EC')}</td>
          <td>${f.ventas?.numero_venta || ''}</td>
          <td><strong>${formatoMoneda(f.total)}</strong></td>
          <td>${formatoMoneda(pagado)}</td>
          <td>${formatoMoneda(saldo)}</td>
          <td><span class="badge ${bCls}">${f.estado}</span></td>
          <td style="white-space:nowrap;display:flex;gap:6px">
            <button class="btn btn-sm btn-outline" data-pdf="${f.id}">🖨️ PDF</button>
            ${f.estado === 'EMITIDA' ? `<button class="btn btn-sm btn-success" data-pay="${f.id}" data-saldo="${saldo.toFixed(2)}" data-num="${f.numero_secuencial}">💳 Pagar</button>` : ''}
          </td>
        </tr>`;
    }).join('');

  tbody.querySelectorAll('[data-pdf]').forEach(b => b.addEventListener('click', () => {
    const f = misFacturas.find(x => x.id === Number(b.dataset.pdf));
    if (f) imprimirFacturaComprobante(f);
  }));
  tbody.querySelectorAll('[data-pay]').forEach(b => b.addEventListener('click', () => {
    document.getElementById('pagoFacId').value = b.dataset.pay;
    document.getElementById('pagoResumen').textContent = `Factura ${b.dataset.num} — Saldo pendiente: $${b.dataset.saldo}`;
    document.getElementById('pagoMonto').value = b.dataset.saldo;
    document.getElementById('pagoRef').value = '';
    document.getElementById('modalPago').classList.add('open');
  }));
}

document.getElementById('btnRefrescarFacturas').addEventListener('click', cargarMisFacturas);
document.getElementById('btnCerrarPago').addEventListener('click', () => document.getElementById('modalPago').classList.remove('open'));

document.getElementById('formPagoCliente').addEventListener('submit', async (e) => {
  e.preventDefault();
  const { data, error } = await supabase.rpc('registrar_pago_factura', {
    p_factura_id: Number(document.getElementById('pagoFacId').value),
    p_forma_pago: document.getElementById('pagoForma').value,
    p_monto: Number(document.getElementById('pagoMonto').value),
    p_referencia: document.getElementById('pagoRef').value.trim()
  });
  if (error) { mostrarToast(error.message, 'err'); return; }
  document.getElementById('modalPago').classList.remove('open');
  mostrarToast(`Pago registrado. Estado de la factura: ${data.estado}.`, 'ok');
  await cargarMisFacturas();
});

// ======================== MI PERFIL ========================
document.getElementById('formPerfilCliente').addEventListener('submit', async (e) => {
  e.preventDefault();
  if (!perfil?.cliente_id) return;
  const { error } = await supabase.from('clientes').update({
    nombre_razon_social: document.getElementById('pfNombre').value.trim(),
    direccion: document.getElementById('pfDir').value.trim(),
    telefono: document.getElementById('pfTel').value.trim()
  }).eq('id', perfil.cliente_id);
  if (error) { mostrarToast(error.message, 'err'); return; }
  mostrarToast('Perfil actualizado en Supabase.', 'ok');
});

iniciar();
