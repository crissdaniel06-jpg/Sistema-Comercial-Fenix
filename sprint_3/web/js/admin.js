import { supabase, STORAGE_BUCKET, formatoMoneda, mostrarToast, imagenFallbackProducto } from './supabase-config.js';
import { imprimirFacturaComprobante } from './pdf-factura.js';

let perfilAdmin = null;
let cacheCategorias = [];
let cacheProductos = [];
let cacheProveedores = [];
let cacheFacturas = [];

// ======================== MODAL ========================
const modalBackdrop = document.getElementById('modalBackdrop');
const modalTitle = document.getElementById('modalTitle');
const modalBody = document.getElementById('modalBody');

function abrirModal(titulo, html) {
  modalTitle.textContent = titulo;
  modalBody.innerHTML = html;
  modalBackdrop.classList.add('open');
}
function cerrarModal() {
  modalBackdrop.classList.remove('open');
  modalBody.innerHTML = '';
}
document.getElementById('btnCloseModal').addEventListener('click', cerrarModal);
modalBackdrop.addEventListener('click', (e) => { if (e.target === modalBackdrop) cerrarModal(); });

// ======================== NAVEGACIÓN ========================
document.querySelectorAll('.nav-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    const secId = btn.dataset.section;
    document.querySelectorAll('.admin-sec').forEach(s => s.classList.toggle('hidden', s.id !== secId));
    cargarSeccion(secId);
  });
});

document.getElementById('btnLogout').addEventListener('click', async () => {
  await supabase.auth.signOut();
  window.location.href = 'index.html';
});

document.getElementById('btnRefreshAll').addEventListener('click', () => cargarTodo());

// ======================== INICIALIZACIÓN ========================
async function iniciar() {
  const { data: { session } } = await supabase.auth.getSession();
  if (!session) { window.location.href = 'index.html'; return; }

  const { data: perfil, error } = await supabase.rpc('mi_perfil');
  if (error || !perfil?.autenticado || perfil.tipo !== 'ADMIN') {
    mostrarToast('Acceso restringido: solo para Administrador (admin@fenix.com).', 'err');
    setTimeout(() => { window.location.href = perfil?.tipo === 'CLIENTE' ? 'cliente.html' : 'index.html'; }, 1000);
    return;
  }
  perfilAdmin = perfil;
  document.getElementById('lblAdminNombre').textContent = perfil.nombre;
  document.getElementById('lblAdminCorreo').textContent = perfil.correo;
  await cargarTodo();
}

async function cargarTodo() {
  await Promise.all([
    cargarCategorias(),
    cargarProductos(),
    cargarDashboard(),
    cargarParametros()
  ]);
}

async function cargarSeccion(secId) {
  if (secId === 'sec-dashboard') await cargarDashboard();
  else if (secId === 'sec-productos') await cargarProductos();
  else if (secId === 'sec-categorias') await cargarCategorias();
  else if (secId === 'sec-kardex') await cargarKardex();
  else if (secId === 'sec-compras') { await cargarProveedores(); await cargarCompras(); }
  else if (secId === 'sec-ventas') { await cargarVentas(); await cargarClientes(); }
  else if (secId === 'sec-facturacion') await cargarFacturas();
  else if (secId === 'sec-config') await cargarParametros();
}

// ======================== 1. DASHBOARD ========================
async function cargarDashboard() {
  const [prodsRes, alertasRes, ventasRes, facRes, compRes] = await Promise.all([
    supabase.from('productos').select('id', { count: 'exact', head: true }).eq('activo', true),
    supabase.from('v_alertas_stock_minimo').select('*'),
    supabase.from('ventas').select('total').eq('estado', 'CONFIRMADA'),
    supabase.from('facturas').select('id', { count: 'exact', head: true }).eq('estado', 'EMITIDA'),
    supabase.from('compras').select('id', { count: 'exact', head: true }).eq('estado', 'EMITIDA')
  ]);

  document.getElementById('kpiProds').textContent = prodsRes.count ?? 0;
  document.getElementById('kpiBajos').textContent = alertasRes.data?.length ?? 0;
  const totalV = (ventasRes.data || []).reduce((s, v) => s + Number(v.total || 0), 0);
  document.getElementById('kpiVentas').textContent = formatoMoneda(totalV);
  document.getElementById('kpiFacPend').textContent = facRes.count ?? 0;
  document.getElementById('kpiComprasPend').textContent = compRes.count ?? 0;

  const tbody = document.getElementById('tblAlertasBody');
  const alertas = alertasRes.data || [];
  tbody.innerHTML = alertas.length === 0
    ? '<tr><td colspan="6" style="text-align:center;color:var(--muted)">Sin alertas de stock mínimo 🎉</td></tr>'
    : alertas.map(a => `
      <tr>
        <td><code>${a.codigo_sku}</code></td>
        <td><strong>${a.nombre}</strong></td>
        <td>${a.marca} ${a.modelo}</td>
        <td><span class="badge badge-indigo">${a.categoria}</span></td>
        <td><span class="badge badge-red">${a.stock_actual}</span></td>
        <td>${a.stock_minimo}</td>
      </tr>`).join('');
}

// ======================== 2. PRODUCTOS + IMÁGENES ========================
async function cargarProductos() {
  const { data, error } = await supabase
    .from('productos')
    .select('*, categorias(nombre)')
    .order('id', { ascending: true });
  if (error) { mostrarToast(error.message, 'err'); return; }
  cacheProductos = data || [];
  renderProductos();
}

function renderProductos() {
  const q = (document.getElementById('txtBuscarProd').value || '').trim().toLowerCase();
  const incInact = document.getElementById('chkMostrarInactivos').checked;
  const filtrados = cacheProductos.filter(p => {
    if (!incInact && !p.activo) return false;
    if (!q) return true;
    return [p.codigo_sku, p.nombre, p.marca, p.modelo].some(v => (v || '').toLowerCase().includes(q));
  });

  const tbody = document.getElementById('tblProductosBody');
  tbody.innerHTML = filtrados.map(p => {
    const imgSrc = p.imagen_url || imagenFallbackProducto(p);
    const estBadge = !p.activo
      ? '<span class="badge badge-gray">Inactivo</span>'
      : (p.stock_actual <= p.stock_minimo ? '<span class="badge badge-red">Stock Bajo</span>' : '<span class="badge badge-green">Activo</span>');
    return `
      <tr>
        <td><img class="thumb-sm" src="${imgSrc}" alt="${p.nombre}" /></td>
        <td><code>${p.codigo_sku}</code></td>
        <td><strong>${p.nombre}</strong><br><small style="color:var(--muted)">${p.marca} • ${p.modelo}</small></td>
        <td><span class="badge badge-indigo">${p.categorias?.nombre || ''}</span></td>
        <td>${p.meses_garantia}m</td>
        <td>${formatoMoneda(p.precio_costo)}</td>
        <td><strong>${formatoMoneda(p.precio_venta)}</strong></td>
        <td><strong>${p.stock_actual}</strong> / mín.${p.stock_minimo}</td>
        <td>${estBadge}</td>
        <td style="white-space:nowrap">
          <button class="btn btn-sm btn-outline" data-edit-prod="${p.id}">✏️ Editar / Foto</button>
        </td>
      </tr>`;
  }).join('');

  tbody.querySelectorAll('[data-edit-prod]').forEach(btn => {
    btn.addEventListener('click', () => {
      const prod = cacheProductos.find(x => x.id === Number(btn.dataset.editProd));
      abrirModalProducto(prod);
    });
  });
}

document.getElementById('txtBuscarProd').addEventListener('input', renderProductos);
document.getElementById('chkMostrarInactivos').addEventListener('change', renderProductos);
document.getElementById('btnNuevoProducto').addEventListener('click', () => abrirModalProducto(null));

async function subirImagenProducto(file, sku) {
  const ext = (file.name.split('.').pop() || 'png').toLowerCase().replace(/[^a-z0-9]/g, '');
  const cleanSku = (sku || 'prod').toLowerCase().replace(/[^a-z0-9_-]/g, '');
  const path = `${cleanSku}_${Date.now()}.${ext}`;
  const { error } = await supabase.storage.from(STORAGE_BUCKET).upload(path, file, {
    cacheControl: '3600',
    upsert: true
  });
  if (error) throw error;
  const { data } = supabase.storage.from(STORAGE_BUCKET).getPublicUrl(path);
  return data.publicUrl;
}

function abrirModalProducto(p) {
  const catsOpts = cacheCategorias.filter(c => c.activo || (p && c.id === p.categoria_id))
    .map(c => `<option value="${c.id}" ${p && p.categoria_id === c.id ? 'selected' : ''}>${c.nombre}</option>`).join('');

  abrirModal(p ? `Editar Producto: ${p.codigo_sku}` : 'Nuevo Producto Electrónico', `
    <form id="formProdModal">
      <div class="upload-box" id="dropzoneFoto">
        <div style="font-weight:700;color:#312e81">📸 Imagen del Producto (Solo Administrador → Supabase Storage)</div>
        <div style="font-size:0.8rem;color:var(--muted);margin-top:4px">Selecciona una imagen JPG, PNG o WebP (máx. 5 MB)</div>
        <input id="inpFotoProd" type="file" accept="image/*" style="margin-top:10px" />
        <div>
          <img id="previewFotoProd" class="upload-preview ${p?.imagen_url ? '' : 'hidden'}" src="${p?.imagen_url || ''}" alt="Vista previa" />
        </div>
      </div>

      <div class="form-grid" style="margin-top:14px">
        <div class="field"><label>Código SKU *</label><input id="mpSku" value="${p?.codigo_sku || ''}" required /></div>
        <div class="field"><label>Nombre *</label><input id="mpNombre" value="${p?.nombre || ''}" required /></div>
        <div class="field"><label>Marca *</label><input id="mpMarca" value="${p?.marca || ''}" required /></div>
        <div class="field"><label>Modelo *</label><input id="mpModelo" value="${p?.modelo || ''}" required /></div>
        <div class="field"><label>Categoría *</label><select id="mpCat">${catsOpts}</select></div>
        <div class="field"><label>Meses Garantía</label><input id="mpGar" type="number" min="0" value="${p?.meses_garantia ?? 12}" required /></div>
        <div class="field"><label>Precio Costo ($)</label><input id="mpCosto" type="number" step="0.01" min="0" value="${p?.precio_costo ?? 0}" required /></div>
        <div class="field"><label>Precio Venta ($) *</label><input id="mpVenta" type="number" step="0.01" min="0.01" value="${p?.precio_venta ?? ''}" required /></div>
        <div class="field"><label>Stock ${p ? '(ajustar en Kárdex)' : 'Inicial'}</label><input id="mpStock" type="number" min="0" value="${p?.stock_actual ?? 0}" ${p ? 'disabled' : ''} required /></div>
        <div class="field"><label>Stock Mínimo</label><input id="mpMin" type="number" min="0" value="${p?.stock_minimo ?? 3}" required /></div>
      </div>
      <div class="field"><label>Descripción</label><textarea id="mpDesc" rows="2">${p?.descripcion || ''}</textarea></div>
      <div class="field"><label>URL Imagen (opcional si no subes archivo)</label><input id="mpImgUrl" type="url" value="${p?.imagen_url || ''}" placeholder="https://..." /></div>
      <div style="display:flex;gap:18px;margin-bottom:16px">
        <label style="font-weight:600"><input id="mpIva" type="checkbox" ${!p || p.grava_iva ? 'checked' : ''} /> Grava IVA</label>
        <label style="font-weight:600"><input id="mpAct" type="checkbox" ${!p || p.activo ? 'checked' : ''} /> Activo</label>
      </div>
      <div style="display:flex;justify-content:flex-end;gap:10px">
        <button type="button" class="btn btn-outline" id="btnCancelProd">Cancelar</button>
        <button type="submit" class="btn btn-primary" id="btnSaveProd">💾 Guardar Producto</button>
      </div>
    </form>
  `);

  document.getElementById('btnCancelProd').addEventListener('click', cerrarModal);
  const inpFile = document.getElementById('inpFotoProd');
  const prev = document.getElementById('previewFotoProd');
  inpFile.addEventListener('change', () => {
    if (inpFile.files?.[0]) {
      prev.src = URL.createObjectURL(inpFile.files[0]);
      prev.classList.remove('hidden');
    }
  });

  document.getElementById('formProdModal').addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = document.getElementById('btnSaveProd');
    btn.disabled = true;
    btn.textContent = 'Guardando...';
    try {
      let imagenUrl = document.getElementById('mpImgUrl').value.trim() || null;
      if (inpFile.files?.[0]) {
        imagenUrl = await subirImagenProducto(inpFile.files[0], document.getElementById('mpSku').value.trim());
      }
      const payload = {
        codigo_sku: document.getElementById('mpSku').value.trim().toUpperCase(),
        nombre: document.getElementById('mpNombre').value.trim(),
        marca: document.getElementById('mpMarca').value.trim(),
        modelo: document.getElementById('mpModelo').value.trim(),
        descripcion: document.getElementById('mpDesc').value.trim(),
        categoria_id: Number(document.getElementById('mpCat').value),
        meses_garantia: Number(document.getElementById('mpGar').value),
        precio_costo: Number(document.getElementById('mpCosto').value),
        precio_venta: Number(document.getElementById('mpVenta').value),
        stock_minimo: Number(document.getElementById('mpMin').value),
        grava_iva: document.getElementById('mpIva').checked,
        activo: document.getElementById('mpAct').checked,
        imagen_url: imagenUrl
      };
      if (!p) {
        payload.stock_actual = Number(document.getElementById('mpStock').value);
        const { error } = await supabase.from('productos').insert(payload);
        if (error) throw error;
      } else {
        const { error } = await supabase.from('productos').update(payload).eq('id', p.id);
        if (error) throw error;
      }
      mostrarToast('Producto guardado correctamente en Supabase.', 'ok');
      cerrarModal();
      await cargarProductos();
      await cargarDashboard();
    } catch (err) {
      mostrarToast(err.message || 'Error guardando producto.', 'err');
    } finally {
      btn.disabled = false;
      btn.textContent = '💾 Guardar Producto';
    }
  });
}

// ======================== 3. CATEGORÍAS ========================
async function cargarCategorias() {
  const { data } = await supabase.from('categorias').select('*').order('id');
  cacheCategorias = data || [];
  const tbody = document.getElementById('tblCategoriasBody');
  tbody.innerHTML = cacheCategorias.map(c => `
    <tr>
      <td>${c.id}</td>
      <td><strong>${c.nombre}</strong></td>
      <td>${c.descripcion || ''}</td>
      <td>${c.activo ? '<span class="badge badge-green">Activa</span>' : '<span class="badge badge-gray">Inactiva</span>'}</td>
      <td><button class="btn btn-sm btn-outline" data-edit-cat="${c.id}">Editar</button></td>
    </tr>`).join('');
  tbody.querySelectorAll('[data-edit-cat]').forEach(b => {
    b.addEventListener('click', () => abrirModalCategoria(cacheCategorias.find(x => x.id === Number(b.dataset.editCat))));
  });
}
document.getElementById('btnNuevaCategoria').addEventListener('click', () => abrirModalCategoria(null));

function abrirModalCategoria(c) {
  abrirModal(c ? 'Editar Categoría' : 'Nueva Categoría', `
    <form id="formCat">
      <div class="field"><label>Nombre *</label><input id="mcNom" value="${c?.nombre || ''}" required /></div>
      <div class="field"><label>Descripción</label><input id="mcDesc" value="${c?.descripcion || ''}" /></div>
      <label style="display:block;margin-bottom:14px;font-weight:600"><input id="mcAct" type="checkbox" ${!c || c.activo ? 'checked' : ''} /> Activa</label>
      <button class="btn btn-primary" type="submit">Guardar</button>
    </form>
  `);
  document.getElementById('formCat').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = { nombre: document.getElementById('mcNom').value.trim(), descripcion: document.getElementById('mcDesc').value.trim(), activo: document.getElementById('mcAct').checked };
    const res = c ? await supabase.from('categorias').update(payload).eq('id', c.id) : await supabase.from('categorias').insert(payload);
    if (res.error) { mostrarToast(res.error.message, 'err'); return; }
    mostrarToast('Categoría guardada.', 'ok');
    cerrarModal();
    await cargarCategorias();
  });
}

// ======================== 4. KÁRDEX Y AJUSTES ========================
async function cargarKardex() {
  const { data } = await supabase
    .from('movimientos_inventario')
    .select('*, productos(codigo_sku, nombre)')
    .order('id', { ascending: false })
    .limit(120);
  const tbody = document.getElementById('tblKardexBody');
  tbody.innerHTML = (data || []).map(m => `
    <tr>
      <td>${new Date(m.fecha).toLocaleString('es-EC')}</td>
      <td><code>${m.productos?.codigo_sku || ''}</code></td>
      <td>${m.productos?.nombre || ''}</td>
      <td><span class="badge ${m.tipo_movimiento.includes('SALIDA') || m.tipo_movimiento.includes('NEGATIVO') ? 'badge-red' : 'badge-green'}">${m.tipo_movimiento}</span></td>
      <td><strong>${m.cantidad}</strong></td>
      <td>${m.stock_anterior}</td>
      <td><strong>${m.stock_posterior}</strong></td>
      <td>${m.documento_origen || '-'}</td>
      <td>${m.motivo}</td>
    </tr>`).join('');
}

document.getElementById('btnNuevoAjuste').addEventListener('click', () => {
  const opts = cacheProductos.map(p => `<option value="${p.id}">${p.codigo_sku} - ${p.nombre} (Stock: ${p.stock_actual})</option>`).join('');
  abrirModal('Ajuste Manual de Inventario (RF-INV-06)', `
    <form id="formAjuste">
      <div class="field"><label>Producto</label><select id="ajProd">${opts}</select></div>
      <div class="form-grid">
        <div class="field"><label>Tipo</label><select id="ajTipo"><option value="true">Ajuste Positivo (+)</option><option value="false">Ajuste Negativo (-)</option></select></div>
        <div class="field"><label>Cantidad</label><input id="ajCant" type="number" min="1" value="1" required /></div>
      </div>
      <div class="field"><label>Motivo obligatorio *</label><input id="ajMotivo" placeholder="Ej. Conteo físico bodega" required /></div>
      <button class="btn btn-warm" type="submit">Aplicar Ajuste Atómico</button>
    </form>
  `);
  document.getElementById('formAjuste').addEventListener('submit', async (e) => {
    e.preventDefault();
    const { error } = await supabase.rpc('registrar_ajuste_inventario', {
      p_producto_id: Number(document.getElementById('ajProd').value),
      p_es_positivo: document.getElementById('ajTipo').value === 'true',
      p_cantidad: Number(document.getElementById('ajCant').value),
      p_motivo: document.getElementById('ajMotivo').value.trim()
    });
    if (error) { mostrarToast(error.message, 'err'); return; }
    mostrarToast('Ajuste aplicado y registrado en Kárdex.', 'ok');
    cerrarModal();
    await cargarProductos();
    await cargarKardex();
    await cargarDashboard();
  });
});

// ======================== 5. COMPRAS Y PROVEEDORES ========================
async function cargarProveedores() {
  const { data } = await supabase.from('proveedores').select('*').order('razon_social');
  cacheProveedores = data || [];
  document.getElementById('tblProveedoresBody').innerHTML = cacheProveedores.map(p => `
    <tr>
      <td><code>${p.ruc}</code></td>
      <td><strong>${p.razon_social}</strong></td>
      <td>${p.telefono || ''}</td>
      <td>${p.correo || ''}</td>
      <td>${p.activo ? '<span class="badge badge-green">Activo</span>' : '<span class="badge badge-gray">Inactivo</span>'}</td>
      <td><button class="btn btn-sm btn-outline" data-edit-prov="${p.id}">Editar</button></td>
    </tr>`).join('');
  document.querySelectorAll('[data-edit-prov]').forEach(b => {
    b.addEventListener('click', () => abrirModalProveedor(cacheProveedores.find(x => x.id === Number(b.dataset.editProv))));
  });
}
document.getElementById('btnNuevoProveedor').addEventListener('click', () => abrirModalProveedor(null));

function abrirModalProveedor(p) {
  abrirModal(p ? 'Editar Proveedor' : 'Nuevo Proveedor', `
    <form id="formProv">
      <div class="form-grid">
        <div class="field"><label>RUC (13 díg.) *</label><input id="prRuc" maxlength="13" pattern="\\d{13}" value="${p?.ruc || ''}" required /></div>
        <div class="field"><label>Razón Social *</label><input id="prNom" value="${p?.razon_social || ''}" required /></div>
        <div class="field"><label>Teléfono</label><input id="prTel" value="${p?.telefono || ''}" /></div>
        <div class="field"><label>Correo</label><input id="prCor" type="email" value="${p?.correo || ''}" /></div>
      </div>
      <div class="field"><label>Dirección</label><input id="prDir" value="${p?.direccion || ''}" /></div>
      <label style="display:block;margin-bottom:14px;font-weight:600"><input id="prAct" type="checkbox" ${!p || p.activo ? 'checked' : ''} /> Activo</label>
      <button class="btn btn-primary" type="submit">Guardar Proveedor</button>
    </form>
  `);
  document.getElementById('formProv').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
      ruc: document.getElementById('prRuc').value.trim(),
      razon_social: document.getElementById('prNom').value.trim(),
      telefono: document.getElementById('prTel').value.trim(),
      correo: document.getElementById('prCor').value.trim(),
      direccion: document.getElementById('prDir').value.trim(),
      activo: document.getElementById('prAct').checked
    };
    const res = p ? await supabase.from('proveedores').update(payload).eq('id', p.id) : await supabase.from('proveedores').insert(payload);
    if (res.error) { mostrarToast(res.error.message, 'err'); return; }
    mostrarToast('Proveedor guardado.', 'ok');
    cerrarModal();
    await cargarProveedores();
  });
}

async function cargarCompras() {
  const { data } = await supabase.from('compras').select('*, proveedores(razon_social)').order('id', { ascending: false });
  const tbody = document.getElementById('tblComprasBody');
  tbody.innerHTML = (data || []).map(c => {
    const bCls = c.estado === 'RECIBIDA' ? 'badge-green' : (c.estado === 'ANULADA' ? 'badge-red' : 'badge-amber');
    return `
      <tr>
        <td><strong>${c.numero_orden}</strong></td>
        <td>${new Date(c.fecha_emision).toLocaleDateString('es-EC')}</td>
        <td>${c.fecha_recepcion ? new Date(c.fecha_recepcion).toLocaleDateString('es-EC') : '-'}</td>
        <td>${c.proveedores?.razon_social || ''}</td>
        <td><strong>${formatoMoneda(c.total)}</strong></td>
        <td><span class="badge ${bCls}">${c.estado}</span></td>
        <td style="white-space:nowrap">
          ${c.estado === 'EMITIDA' ? `<button class="btn btn-sm btn-success" data-rec-comp="${c.id}">📥 Recibir (+Stock)</button>` : ''}
        </td>
      </tr>`;
  }).join('');

  tbody.querySelectorAll('[data-rec-comp]').forEach(btn => {
    btn.addEventListener('click', async () => {
      if (!confirm('¿Confirmar recepción de mercadería e incrementar el stock automáticamente?')) return;
      const { error } = await supabase.rpc('recibir_orden_compra', { p_compra_id: Number(btn.dataset.recComp), p_actualizar_costos: true });
      if (error) { mostrarToast(error.message, 'err'); return; }
      mostrarToast('Orden recibida: stock, costos y Kárdex actualizados.', 'ok');
      await cargarCompras();
      await cargarProductos();
      await cargarDashboard();
    });
  });
}

document.getElementById('btnNuevaCompra').addEventListener('click', () => {
  const provOpts = cacheProveedores.filter(p => p.activo).map(p => `<option value="${p.id}">${p.razon_social}</option>`).join('');
  const prodOpts = cacheProductos.filter(p => p.activo).map(p => `<option value="${p.id}" data-costo="${p.precio_costo}">${p.codigo_sku} - ${p.nombre}</option>`).join('');
  abrirModal('Nueva Orden de Compra (RF-COM-02)', `
    <form id="formNuevaOC">
      <div class="field"><label>Proveedor</label><select id="ocProv">${provOpts}</select></div>
      <div class="field"><label>Producto Electrónico</label><select id="ocProd">${prodOpts}</select></div>
      <div class="form-grid">
        <div class="field"><label>Cantidad</label><input id="ocCant" type="number" min="1" value="5" required /></div>
        <div class="field"><label>Costo Unitario ($)</label><input id="ocCosto" type="number" step="0.01" min="0.01" value="${cacheProductos[0]?.precio_costo || 100}" required /></div>
      </div>
      <button class="btn btn-success" type="submit">Emitir Orden de Compra</button>
    </form>
  `);
  const selProd = document.getElementById('ocProd');
  selProd.addEventListener('change', () => {
    const opt = selProd.options[selProd.selectedIndex];
    if (opt?.dataset.costo) document.getElementById('ocCosto').value = opt.dataset.costo;
  });
  document.getElementById('formNuevaOC').addEventListener('submit', async (e) => {
    e.preventDefault();
    const { data, error } = await supabase.rpc('crear_orden_compra', {
      p_proveedor_id: Number(document.getElementById('ocProv').value),
      p_items: [{
        producto_id: Number(selProd.value),
        cantidad: Number(document.getElementById('ocCant').value),
        costo_unitario: Number(document.getElementById('ocCosto').value)
      }]
    });
    if (error) { mostrarToast(error.message, 'err'); return; }
    mostrarToast(`Orden ${data.numero_orden} emitida por ${formatoMoneda(data.total)}.`, 'ok');
    cerrarModal();
    await cargarCompras();
    await cargarDashboard();
  });
});

// ======================== 6. VENTAS Y CLIENTES ========================
async function cargarVentas() {
  const { data } = await supabase.from('ventas').select('*, clientes(identificacion, nombre_razon_social)').order('id', { ascending: false });
  const tbody = document.getElementById('tblVentasBody');
  tbody.innerHTML = (data || []).map(v => `
    <tr>
      <td><strong>${v.numero_venta}</strong></td>
      <td>${new Date(v.fecha).toLocaleString('es-EC')}</td>
      <td>${v.clientes?.nombre_razon_social || ''} <small>(${v.clientes?.identificacion || ''})</small></td>
      <td>${formatoMoneda(v.subtotal_gravado)}</td>
      <td>${formatoMoneda(v.impuesto)}</td>
      <td><strong>${formatoMoneda(v.total)}</strong></td>
      <td><span class="badge ${v.estado === 'CONFIRMADA' ? 'badge-green' : 'badge-red'}">${v.estado}</span></td>
      <td>
        ${v.estado === 'CONFIRMADA' ? `<button class="btn btn-sm btn-danger" data-anul-v="${v.id}">Anular (+Stock)</button>` : ''}
      </td>
    </tr>`).join('');
  tbody.querySelectorAll('[data-anul-v]').forEach(btn => {
    btn.addEventListener('click', async () => {
      const motivo = prompt('Motivo obligatorio de anulación/devolución:');
      if (!motivo) return;
      const { error } = await supabase.rpc('anular_venta_y_devolver_stock', { p_venta_id: Number(btn.dataset.anulV), p_motivo: motivo });
      if (error) { mostrarToast(error.message, 'err'); return; }
      mostrarToast('Venta anulada y stock restaurado.', 'ok');
      await cargarVentas();
      await cargarProductos();
      await cargarDashboard();
    });
  });
}

async function cargarClientes() {
  const { data } = await supabase.from('clientes').select('*').order('nombre_razon_social');
  document.getElementById('tblClientesBody').innerHTML = (data || []).map(c => `
    <tr>
      <td><span class="badge badge-cyan">${c.tipo_identificacion}</span></td>
      <td><code>${c.identificacion}</code></td>
      <td><strong>${c.nombre_razon_social}</strong></td>
      <td>${c.correo || ''}</td>
      <td>${c.telefono || ''}</td>
      <td>${c.activo ? '<span class="badge badge-green">Activo</span>' : '<span class="badge badge-gray">Inactivo</span>'}</td>
    </tr>`).join('');
}

document.getElementById('btnNuevoCliente').addEventListener('click', () => {
  abrirModal('Nuevo Cliente', `
    <form id="formCli">
      <div class="form-grid">
        <div class="field"><label>Tipo ID</label><select id="clTipo"><option value="CEDULA">CEDULA</option><option value="RUC">RUC</option><option value="PASAPORTE">PASAPORTE</option></select></div>
        <div class="field"><label>Identificación *</label><input id="clIdent" required /></div>
      </div>
      <div class="field"><label>Nombre / Razón Social *</label><input id="clNom" required /></div>
      <div class="form-grid">
        <div class="field"><label>Correo</label><input id="clCor" type="email" /></div>
        <div class="field"><label>Teléfono</label><input id="clTel" /></div>
      </div>
      <div class="field"><label>Dirección</label><input id="clDir" /></div>
      <button class="btn btn-primary" type="submit">Guardar Cliente</button>
    </form>
  `);
  document.getElementById('formCli').addEventListener('submit', async (e) => {
    e.preventDefault();
    const { error } = await supabase.from('clientes').insert({
      tipo_identificacion: document.getElementById('clTipo').value,
      identificacion: document.getElementById('clIdent').value.trim(),
      nombre_razon_social: document.getElementById('clNom').value.trim(),
      correo: document.getElementById('clCor').value.trim(),
      telefono: document.getElementById('clTel').value.trim(),
      direccion: document.getElementById('clDir').value.trim(),
      activo: true
    });
    if (error) { mostrarToast(error.message, 'err'); return; }
    mostrarToast('Cliente registrado.', 'ok');
    cerrarModal();
    await cargarClientes();
  });
});

// ======================== 7. FACTURACIÓN ========================
async function cargarFacturas() {
  const { data } = await supabase
    .from('facturas')
    .select('*, clientes(*), pagos(*), ventas(numero_venta, detalle_venta(*, productos(codigo_sku, nombre, marca, modelo, meses_garantia)))')
    .order('id', { ascending: false });
  cacheFacturas = data || [];
  const tbody = document.getElementById('tblFacturasBody');
  tbody.innerHTML = cacheFacturas.map(f => {
    const pagado = (f.pagos || []).reduce((s, p) => s + Number(p.monto || 0), 0);
    const saldo = Math.max(0, Number(f.total) - pagado);
    const bCls = f.estado === 'PAGADA' ? 'badge-green' : (f.estado === 'ANULADA' ? 'badge-red' : 'badge-amber');
    return `
      <tr>
        <td><strong>${f.numero_secuencial}</strong></td>
        <td>${new Date(f.fecha_emision).toLocaleDateString('es-EC')}</td>
        <td>${f.ventas?.numero_venta || ''}</td>
        <td>${f.clientes?.nombre_razon_social || ''}</td>
        <td><strong>${formatoMoneda(f.total)}</strong></td>
        <td>${formatoMoneda(pagado)}</td>
        <td>${formatoMoneda(saldo)}</td>
        <td><span class="badge ${bCls}">${f.estado}</span></td>
        <td style="white-space:nowrap;display:flex;gap:5px">
          <button class="btn btn-sm btn-outline" data-pdf-fac="${f.id}">🖨️ PDF</button>
          ${f.estado === 'EMITIDA' ? `<button class="btn btn-sm btn-success" data-pagar-fac="${f.id}" data-saldo="${saldo.toFixed(2)}">💳 Pago</button>` : ''}
          ${f.estado !== 'ANULADA' ? `<button class="btn btn-sm btn-danger" data-anul-fac="${f.id}">Anular</button>` : ''}
        </td>
      </tr>`;
  }).join('');

  tbody.querySelectorAll('[data-pdf-fac]').forEach(b => {
    b.addEventListener('click', () => {
      const f = cacheFacturas.find(x => x.id === Number(b.dataset.pdfFac));
      if (f) imprimirFacturaComprobante(f);
    });
  });
  tbody.querySelectorAll('[data-pagar-fac]').forEach(b => {
    b.addEventListener('click', async () => {
      const monto = prompt(`Monto a pagar (Saldo: $${b.dataset.saldo}):`, b.dataset.saldo);
      if (!monto) return;
      const forma = prompt('Forma de pago (EFECTIVO, TRANSFERENCIA, TARJETA_CREDITO, TARJETA_DEBITO):', 'TRANSFERENCIA');
      if (!forma) return;
      const ref = prompt('Referencia / comprobante (opcional):', '') || '';
      const { error } = await supabase.rpc('registrar_pago_factura', {
        p_factura_id: Number(b.dataset.pagarFac),
        p_forma_pago: forma.trim().toUpperCase(),
        p_monto: Number(monto),
        p_referencia: ref
      });
      if (error) { mostrarToast(error.message, 'err'); return; }
      mostrarToast('Pago registrado correctamente.', 'ok');
      await cargarFacturas();
      await cargarDashboard();
    });
  });
  tbody.querySelectorAll('[data-anul-fac]').forEach(b => {
    b.addEventListener('click', async () => {
      const motivo = prompt('Motivo obligatorio de anulación de factura:');
      if (!motivo) return;
      const { error } = await supabase.rpc('anular_factura', { p_factura_id: Number(b.dataset.anulFac), p_motivo: motivo });
      if (error) { mostrarToast(error.message, 'err'); return; }
      mostrarToast('Factura anulada con trazabilidad.', 'ok');
      await cargarFacturas();
    });
  });
}

// ======================== 8. PARÁMETROS IVA ========================
async function cargarParametros() {
  const { data } = await supabase.from('parametros').select('*');
  const map = Object.fromEntries((data || []).map(r => [r.clave, r.valor]));
  document.getElementById('cfgIva').value = map.IVA_PORCENTAJE || '15.0';
  document.getElementById('cfgEstab').value = map.ESTABLECIMIENTO || '001';
  document.getElementById('cfgPto').value = map.PUNTO_EMISION || '001';
}

document.getElementById('formParametros').addEventListener('submit', async (e) => {
  e.preventDefault();
  const rows = [
    { clave: 'IVA_PORCENTAJE', valor: String(Number(document.getElementById('cfgIva').value)) },
    { clave: 'ESTABLECIMIENTO', valor: document.getElementById('cfgEstab').value.trim() },
    { clave: 'PUNTO_EMISION', valor: document.getElementById('cfgPto').value.trim() }
  ];
  const { error } = await supabase.from('parametros').upsert(rows);
  if (error) { mostrarToast(error.message, 'err'); return; }
  mostrarToast('Parámetros tributarios guardados en Supabase.', 'ok');
});

iniciar();
