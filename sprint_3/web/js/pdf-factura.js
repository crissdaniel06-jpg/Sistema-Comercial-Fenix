import { formatoMoneda } from './supabase-config.js';

/**
 * Abre una vista imprimible / exportable a PDF del comprobante comercial Fénix (RF-FAC-03).
 */
export function imprimirFacturaComprobante(factura) {
  const detalles = factura.ventas?.detalle_venta || [];
  const pagos = factura.pagos || [];
  const totalPagado = pagos.reduce((s, p) => s + Number(p.monto || 0), 0);
  const saldo = Math.max(0, Number(factura.total) - totalPagado);

  const filas = detalles.map(d => {
    const prod = d.productos || {};
    return `
      <tr>
        <td>${prod.codigo_sku || ''}</td>
        <td><strong>${prod.nombre || ''}</strong><br><small>${prod.marca || ''} ${prod.modelo || ''}</small></td>
        <td>${d.numero_serie ? 'S/N: ' + d.numero_serie : 'N/A'}<br><small>Garantía: ${prod.meses_garantia ?? 12} meses</small></td>
        <td style="text-align:center">${d.cantidad}</td>
        <td style="text-align:right">${formatoMoneda(d.precio_unitario)}</td>
        <td style="text-align:right">${formatoMoneda(d.descuento_linea)}</td>
        <td style="text-align:right"><strong>${formatoMoneda(d.subtotal)}</strong></td>
      </tr>`;
  }).join('');

  const filasPagos = pagos.length === 0
    ? '<p style="color:#64748b">Sin pagos registrados (pendiente de pago).</p>'
    : pagos.map(p => `<div>• <strong>${p.forma_pago}</strong>: ${formatoMoneda(p.monto)} ${p.referencia ? '(Ref: ' + p.referencia + ')' : ''}</div>`).join('');

  const bannerAnulada = factura.estado === 'ANULADA'
    ? `<div style="background:#fee2e2;color:#991b1b;padding:10px;border-radius:8px;margin-bottom:14px;font-weight:700;text-align:center">
         *** FACTURA ANULADA *** ${factura.motivo_anulacion ? '— Motivo: ' + factura.motivo_anulacion : ''}
       </div>` : '';

  const html = `<!DOCTYPE html>
  <html lang="es"><head><meta charset="UTF-8"><title>Factura ${factura.numero_secuencial}</title>
  <style>
    body { font-family: 'Segoe UI', Arial, sans-serif; color: #1e293b; padding: 28px; max-width: 820px; margin: auto; }
    .hdr { background: linear-gradient(135deg,#4f46e5,#7c3aed,#ec4899); color:#fff; padding: 20px 24px; border-radius: 14px; display:flex; justify-content:space-between; align-items:center; }
    .box { border:1px solid #cbd5e1; border-radius:10px; padding:14px 16px; margin:16px 0; display:grid; grid-template-columns:1fr 1fr; gap:8px; font-size:13px; }
    table { width:100%; border-collapse:collapse; margin-top:14px; font-size:13px; }
    th { background:#eef2ff; color:#312e81; text-align:left; padding:9px; border-bottom:2px solid #c7d2fe; }
    td { padding:9px; border-bottom:1px solid #e2e8f0; }
    .footer-grid { display:grid; grid-template-columns:1.2fr 1fr; gap:18px; margin-top:18px; }
    .tot-box { background:#f8fafc; border:1px solid #cbd5e1; border-radius:10px; padding:14px; font-size:13px; }
    .tot-row { display:flex; justify-content:space-between; margin-bottom:6px; }
    .tot-final { background:#4f46e5; color:#fff; padding:10px 12px; border-radius:8px; font-weight:800; font-size:16px; margin-top:8px; display:flex; justify-content:space-between; }
    @media print { .no-print { display:none; } }
  </style></head><body>
    <div class="no-print" style="text-align:right;margin-bottom:12px">
      <button onclick="window.print()" style="background:#4f46e5;color:#fff;border:none;padding:9px 16px;border-radius:8px;font-weight:700;cursor:pointer">🖨️ Imprimir / Guardar PDF</button>
    </div>
    <div class="hdr">
      <div>
        <h2 style="margin:0">SISTEMA COMERCIAL FÉNIX</h2>
        <div style="font-size:12px;opacity:.92">Comercializadora de Productos Electrónicos — Quito, Ecuador</div>
        <div style="font-size:12px;opacity:.92">RUC Emisor: 1790012345001 | admin@fenix.com</div>
      </div>
      <div style="text-align:right">
        <div style="font-size:12px;letter-spacing:1px">FACTURA COMERCIAL</div>
        <div style="font-size:18px;font-weight:800">N° ${factura.numero_secuencial}</div>
        <div style="font-size:12px">Estado: <strong>${factura.estado}</strong></div>
      </div>
    </div>
    ${bannerAnulada}
    <div class="box">
      <div><strong>Cliente:</strong> ${factura.clientes?.nombre_razon_social || ''}</div>
      <div><strong>Fecha Emisión:</strong> ${new Date(factura.fecha_emision).toLocaleString('es-EC')}</div>
      <div><strong>Identificación:</strong> ${factura.clientes?.identificacion || ''}</div>
      <div><strong>Ref. Venta:</strong> ${factura.ventas?.numero_venta || ''}</div>
      <div><strong>Dirección:</strong> ${factura.clientes?.direccion || ''}</div>
      <div><strong>Correo:</strong> ${factura.clientes?.correo || ''}</div>
    </div>
    <table>
      <thead><tr><th>SKU</th><th>Producto Electrónico</th><th>Serie / Garantía</th><th style="text-align:center">Cant.</th><th style="text-align:right">P. Unit.</th><th style="text-align:right">Desc.</th><th style="text-align:right">Subtotal</th></tr></thead>
      <tbody>${filas}</tbody>
    </table>
    <div class="footer-grid">
      <div class="tot-box">
        <strong>Formas de Pago Registradas</strong>
        <div style="margin-top:8px">${filasPagos}</div>
        <hr style="margin:10px 0;border:none;border-top:1px solid #e2e8f0">
        <div><strong>Pagado:</strong> ${formatoMoneda(totalPagado)} &nbsp;|&nbsp; <strong>Saldo:</strong> ${formatoMoneda(saldo)}</div>
      </div>
      <div class="tot-box">
        <div class="tot-row"><span>Subtotal Gravado IVA:</span><span>${formatoMoneda(factura.subtotal_gravado)}</span></div>
        <div class="tot-row"><span>Subtotal Tarifa 0%:</span><span>${formatoMoneda(factura.subtotal_cero)}</span></div>
        <div class="tot-row"><span>Descuento Total:</span><span>${formatoMoneda(factura.descuento_total)}</span></div>
        <div class="tot-row"><span>IVA (${factura.iva_porcentaje}%):</span><span>${formatoMoneda(factura.iva)}</span></div>
        <div class="tot-final"><span>TOTAL A PAGAR:</span><span>${formatoMoneda(factura.total)}</span></div>
      </div>
    </div>
    <p style="font-size:11px;color:#64748b;margin-top:20px;text-align:center">
      Conserve este comprobante como respaldo de la garantía comercial de sus productos electrónicos — Sistema Comercial Fénix (PUCE).
    </p>
  </body></html>`;

  const w = window.open('', '_blank', 'width=900,height=780');
  if (w) {
    w.document.open();
    w.document.write(html);
    w.document.close();
  }
}
