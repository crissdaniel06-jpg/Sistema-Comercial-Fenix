import { supabase, formatoMoneda, mostrarToast, imagenFallbackProducto } from './supabase-config.js';

const formLogin = document.getElementById('formLogin');
const formRegistro = document.getElementById('formRegistro');
const tabLogin = document.getElementById('tabLogin');
const tabRegistro = document.getElementById('tabRegistro');
const loginEmail = document.getElementById('loginEmail');
const loginPass = document.getElementById('loginPass');

tabLogin.addEventListener('click', () => {
  tabLogin.classList.add('active');
  tabRegistro.classList.remove('active');
  formLogin.classList.remove('hidden');
  formRegistro.classList.add('hidden');
});

tabRegistro.addEventListener('click', () => {
  tabRegistro.classList.add('active');
  tabLogin.classList.remove('active');
  formRegistro.classList.remove('hidden');
  formLogin.classList.add('hidden');
});

document.getElementById('btnDemoAdmin').addEventListener('click', () => {
  tabLogin.click();
  loginEmail.value = 'admin@fenix.com';
  loginPass.value = 'admin123';
  mostrarToast('Credenciales de Administrador cargadas. Iniciando sesión...', 'ok');
  formLogin.requestSubmit();
});

document.getElementById('btnDemoCliente').addEventListener('click', () => {
  tabLogin.click();
  loginEmail.value = 'diego@gmail.com';
  loginPass.value = 'cliente123';
  mostrarToast('Credenciales de Cliente (diego@gmail.com) cargadas. Iniciando sesión...', 'ok');
  formLogin.requestSubmit();
});

async function redirigirSegunPerfil() {
  const { data: perfil, error } = await supabase.rpc('mi_perfil');
  if (error) {
    mostrarToast('Error verificando perfil: ' + error.message, 'err');
    return;
  }
  if (!perfil?.autenticado) return;
  if (perfil.tipo === 'ADMIN') {
    window.location.href = 'admin.html';
  } else if (perfil.tipo === 'CLIENTE') {
    window.location.href = 'cliente.html';
  } else {
    mostrarToast('Tu cuenta no tiene un perfil activo asignado.', 'err');
  }
}

// Si ya tiene sesión activa, redirigir automáticamente
(async () => {
  const { data: { session } } = await supabase.auth.getSession();
  if (session) {
    await redirigirSegunPerfil();
  }
})();

formLogin.addEventListener('submit', async (e) => {
  e.preventDefault();
  const btn = document.getElementById('btnSubmitLogin');
  btn.disabled = true;
  btn.textContent = 'Verificando...';
  try {
    const { error } = await supabase.auth.signInWithPassword({
      email: loginEmail.value.trim(),
      password: loginPass.value
    });
    if (error) throw error;
    await redirigirSegunPerfil();
  } catch (err) {
    mostrarToast(err.message || 'Credenciales incorrectas.', 'err');
  } finally {
    btn.disabled = false;
    btn.textContent = 'Entrar al Sistema';
  }
});

formRegistro.addEventListener('submit', async (e) => {
  e.preventDefault();
  const btn = document.getElementById('btnSubmitReg');
  const email = document.getElementById('regEmail').value.trim();
  const password = document.getElementById('regPass').value;
  const nombre = document.getElementById('regNombre').value.trim();
  const tipoId = document.getElementById('regTipoId').value;
  const ident = document.getElementById('regIdent').value.trim();

  if (email.toLowerCase().endsWith('@fenix.com')) {
    mostrarToast('Los correos @fenix.com están reservados para administradores. Usa tu @gmail.com.', 'err');
    return;
  }

  btn.disabled = true;
  btn.textContent = 'Creando cuenta...';
  try {
    const { data, error } = await supabase.auth.signUp({
      email,
      password,
      options: {
        data: {
          nombre_completo: nombre,
          tipo_identificacion: tipoId,
          identificacion: ident,
          direccion: 'Quito, Ecuador'
        }
      }
    });
    if (error) throw error;
    if (data.session) {
      mostrarToast('¡Cuenta de cliente creada! Ingresando a la tienda...', 'ok');
      await redirigirSegunPerfil();
    } else {
      mostrarToast('Cuenta creada. Revisa tu correo para confirmar o usa diego@gmail.com para pruebas inmediatas.', 'ok');
      tabLogin.click();
    }
  } catch (err) {
    mostrarToast(err.message || 'No se pudo registrar el cliente.', 'err');
  } finally {
    btn.disabled = false;
    btn.textContent = 'Registrarse como Cliente';
  }
});

// Cargar vista previa pública del catálogo desde Supabase
async function cargarCatalogoPublico() {
  const grid = document.getElementById('publicCatalog');
  const lbl = document.getElementById('lblCountPublic');
  const { data, error } = await supabase
    .from('productos')
    .select('*, categorias(nombre)')
    .eq('activo', true)
    .order('nombre');

  if (error) {
    lbl.textContent = 'Error cargando catálogo';
    return;
  }
  lbl.textContent = `${data.length} equipos electrónicos disponibles`;
  grid.innerHTML = data.map(p => {
    const imgSrc = p.imagen_url || imagenFallbackProducto(p);
    const stockBadge = p.stock_actual <= p.stock_minimo
      ? `<span class="badge badge-amber">Últimas ${p.stock_actual} u.</span>`
      : `<span class="badge badge-green">Stock: ${p.stock_actual} u.</span>`;
    return `
      <article class="product-card">
        <div class="product-img-box">
          <img src="${imgSrc}" alt="${p.nombre}" />
        </div>
        <div class="product-body">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
            <span class="badge badge-indigo">${p.categorias?.nombre || 'Electrónica'}</span>
            ${stockBadge}
          </div>
          <h3 style="font-size:1rem;font-weight:700">${p.nombre}</h3>
          <p style="font-size:0.82rem;color:var(--muted)">${p.marca} • ${p.modelo} • ${p.meses_garantia} meses garantía</p>
          <div style="margin-top:auto;display:flex;justify-content:space-between;align-items:center;padding-top:8px">
            <span class="product-price">${formatoMoneda(p.precio_venta)}</span>
            <span class="badge badge-cyan">${p.grava_iva ? '+ IVA' : '0% IVA'}</span>
          </div>
        </div>
      </article>`;
  }).join('');
}

cargarCatalogoPublico();
