const $ = s => document.querySelector(s);
const S = { usuario:null, canchas:[], deporte:'Todos', cancha:null, fecha:null, sel:new Map(), reserva:null };
const soles = n => 'S/ ' + Number(n||0).toFixed(2);

function aviso(msg, error){
  const t = $('#toast'); t.textContent = msg; t.className = 'on' + (error ? ' err' : '');
  clearTimeout(aviso.t); aviso.t = setTimeout(()=>t.className='', 3500);
}
async function api(url, metodo='GET', cuerpo){
  const r = await fetch(url, { method:metodo, headers:{'Content-Type':'application/json'}, body: cuerpo ? JSON.stringify(cuerpo) : undefined });
  const d = await r.json().catch(()=>({}));
  if(!r.ok) throw new Error(d.mensaje || d.message || d.error || ('Error ' + r.status));
  return d;
}
const falla = e => aviso(e.message || 'No se pudo completar la acción', true);
const hora = h => String(h).slice(0,5);
const horasDe = d => { const [a,b]=d.horaInicio.split(':'),[c,e]=d.horaFin.split(':'); return ((+c*60+ +e)-(+a*60+ +b))/60; };
const esPunta = d => { const h = hora(d.horaInicio); return h >= '18:00' && h < '22:00'; };
const fechaISO = f => { const z=new Date(f.getTime()-f.getTimezoneOffset()*60000); return z.toISOString().slice(0,10); };

/* ---------- Navegación ---------- */
document.querySelectorAll('nav button').forEach(b => b.onclick = () => {
  document.querySelectorAll('nav button').forEach(x => x.setAttribute('aria-selected', x===b));
  document.querySelectorAll('.vista').forEach(v => v.classList.toggle('activa', v.id === 'v-' + b.dataset.vista));
  if(b.dataset.vista === 'mis') cargarReservas();
  if(b.dataset.vista === 'noti') cargarNoti();
});

/* ---------- Sesión ---------- */
async function entrar(e){
  e && e.preventDefault();
  try{
    S.usuario = await api('/api/usuarios/login','POST',{ correo:$('#correo').value, contrasena:$('#clave').value });
    $('#hola').hidden = false; $('#hola').textContent = 'Hola, ' + S.usuario.nombres;
    $('#correo').hidden = $('#clave').hidden = true; $('#formLogin button').hidden = true;
    actualizarBoleta(); aviso('Sesión iniciada');
  }catch(err){ falla(err); }
}
$('#formLogin').onsubmit = entrar;

/* ---------- Canchas ---------- */
async function cargarCanchas(){
  try{
    S.canchas = await api('/api/canchas');
    const deportes = ['Todos', ...new Set(S.canchas.map(c => c.deporte?.nombre).filter(Boolean))];
    $('#filtros').innerHTML = deportes.map(d => `<button class="chip" aria-pressed="${d===S.deporte}" data-d="${d}">${d}</button>`).join('');
    document.querySelectorAll('#filtros .chip').forEach(b => b.onclick = () => { S.deporte = b.dataset.d; cargarCanchasVista(); });
    cargarCanchasVista();
  }catch(e){ $('#canchas').innerHTML = '<div class="vacio">No se pudo cargar. ¿Está corriendo el servidor?</div>'; falla(e); }
}
function cargarCanchasVista(){
  document.querySelectorAll('#filtros .chip').forEach(b => b.setAttribute('aria-pressed', b.dataset.d===S.deporte));
  const lista = S.canchas.filter(c => S.deporte==='Todos' || c.deporte?.nombre===S.deporte);
  $('#canchas').innerHTML = lista.map(c => `
    <button class="cancha" data-id="${c.id}" aria-pressed="${S.cancha?.id===c.id}">
      <div class="campo"></div>
      <div class="cuerpo"><b>${c.nombre}</b>
        <div class="meta">${c.complejo?.nombre ?? ''}</div>
        <div class="meta">${c.deporte?.nombre ?? ''} · ${c.capacidad ?? '?'} jugadores</div>
        <div class="precio">${soles(c.precioPorHora)} <span class="meta">por hora</span></div>
        ${c.estado && c.estado!=='ACTIVA' ? `<div class="estado-mant">${c.estado.toLowerCase()}</div>` : ''}
      </div></button>`).join('') || '<div class="vacio">No hay canchas para este deporte.</div>';
  document.querySelectorAll('.cancha').forEach(b => b.onclick = () => elegirCancha(+b.dataset.id));
}
async function elegirCancha(id){
  S.cancha = S.canchas.find(c => c.id===id); S.sel.clear(); cargarCanchasVista();
  $('#tituloHoras').textContent = 'Horarios de ' + S.cancha.nombre;
  $('#resCancha').textContent = S.cancha.nombre + ' · ' + (S.cancha.complejo?.nombre ?? '');
  cargarHoras(); actualizarBoleta();
  try{
    const p = await api('/api/valoraciones/cancha/' + id + '/promedio');
    const n = typeof p === 'number' ? p : (p.promedio ?? null);
    if(n) $('#resCancha').textContent += ' · ' + Number(n).toFixed(1) + ' de 5';
  }catch(_){}
}

/* ---------- Horarios ---------- */
async function cargarHoras(){
  if(!S.cancha) return;
  S.fecha = $('#fecha').value;
  try{
    const hs = await api(`/api/canchas/${S.cancha.id}/disponibilidad?fecha=${S.fecha}`);
    S.horarios = hs;
    $('#horas').innerHTML = hs.map(h => `
      <button class="hora ${esPunta(h)?'punta':''}" data-id="${h.id}" aria-pressed="${S.sel.has(h.id)}" ${h.estado!=='DISPONIBLE'?'disabled':''}>
        ${hora(h.horaInicio)} – ${hora(h.horaFin)}<small>${h.estado==='DISPONIBLE'?'libre':'ocupado'}</small></button>`).join('')
      || '<div class="vacio" style="grid-column:1/-1">No hay horarios para esta fecha. Prueba con otro día.</div>';
    document.querySelectorAll('.hora').forEach(b => b.onclick = () => alternar(+b.dataset.id));
  }catch(e){ falla(e); }
}
function alternar(id){
  if(S.sel.has(id)) S.sel.delete(id);
  else{
    if(S.sel.size >= 4) return aviso('Una reserva admite como máximo 4 bloques', true);
    S.sel.set(id, S.horarios.find(h => h.id===id));
  }
  document.querySelector(`.hora[data-id="${id}"]`)?.setAttribute('aria-pressed', S.sel.has(id));
  actualizarBoleta();
}
$('#fecha').onchange = () => { S.sel.clear(); cargarHoras(); actualizarBoleta(); };
$('#hoy').onclick = () => { $('#fecha').value = fechaISO(new Date()); $('#fecha').onchange(); };
$('#manana').onclick = () => { const d=new Date(); d.setDate(d.getDate()+1); $('#fecha').value = fechaISO(d); $('#fecha').onchange(); };

/* ---------- Boleta ---------- */
function actualizarBoleta(){
  const items = [...S.sel.values()];
  $('#items').innerHTML = items.length
    ? items.map(h => `<li><span>${S.fecha} · ${hora(h.horaInicio)}–${hora(h.horaFin)}</span><span>${soles(S.cancha.precioPorHora*horasDe(h))}</span></li>`).join('')
    : '<li class="meta">Marca uno o más horarios (máx. 4).</li>';
  $('#base').textContent = soles(items.reduce((a,h)=>a+S.cancha.precioPorHora*horasDe(h),0));
  $('#btnReservar').disabled = !items.length || !S.usuario;
  $('#btnReservar').textContent = S.usuario ? 'Reservar' : 'Inicia sesión para reservar';
}
$('#btnReservar').onclick = async () => {
  try{
    const r = await api('/api/reservas','POST',{ usuarioId:S.usuario.id, disponibilidadIds:[...S.sel.keys()], codigoPromocion:$('#promo').value.trim() });
    S.reserva = r; S.sel.clear();
    $('#total').textContent = soles(r.total); $('#pago').hidden = false;
    pintarReserva(); cargarHoras(); actualizarBoleta();
    aviso('Reserva ' + r.codigo + ' creada');
  }catch(e){ falla(e); }
};
function pintarReserva(){
  $('#codigo').textContent = S.reserva.codigo;
  $('#estado').textContent = S.reserva.estado; $('#estado').className = 'pill ' + S.reserva.estado;
  $('#btnPagar').disabled = S.reserva.estado !== 'PENDIENTE';
  $('#btnCancelar').disabled = S.reserva.estado === 'CANCELADA';
}
$('#btnPagar').onclick = async () => {
  try{
    await api('/api/pagos','POST',{ reservaId:S.reserva.id, metodoPagoId:+$('#metodo').value });
    S.reserva = await api('/api/reservas/' + S.reserva.id); pintarReserva(); aviso('Pago registrado, reserva confirmada');
  }catch(e){ falla(e); }
};
$('#btnCancelar').onclick = async () => {
  try{
    S.reserva = await api(`/api/reservas/${S.reserva.id}/cancelar`,'PUT'); pintarReserva(); cargarHoras(); aviso('Reserva cancelada, horario liberado');
  }catch(e){ falla(e); }
};

/* ---------- Mis reservas y notificaciones ---------- */
async function cargarReservas(){
  const c = $('#tablaReservas');
  if(!S.usuario) return c.innerHTML = '<div class="vacio">Inicia sesión para ver tus reservas.</div>';
  try{
    const rs = await api('/api/reservas/usuario/' + S.usuario.id);
    c.innerHTML = rs.length ? `<table><thead><tr><th>Código</th><th>Creada</th><th>Total</th><th>Estado</th><th></th></tr></thead><tbody>${
      rs.map(r => `<tr><td>${r.codigo}</td><td>${String(r.fechaCreacion).replace('T',' ').slice(0,16)}</td><td>${soles(r.total)}</td>
        <td><span class="pill ${r.estado}">${r.estado}</span></td>
        <td>${r.estado!=='CANCELADA' ? `<button class="chip" data-c="${r.id}">Cancelar</button>`:''}</td></tr>`).join('')}</tbody></table>`
      : '<div class="vacio">Todavía no tienes reservas. Elige una cancha en la pestaña Reservar.</div>';
    c.querySelectorAll('[data-c]').forEach(b => b.onclick = async () => {
      try{ await api(`/api/reservas/${b.dataset.c}/cancelar`,'PUT'); aviso('Reserva cancelada'); cargarReservas(); }catch(e){ falla(e); }
    });
  }catch(e){ falla(e); }
}
async function cargarNoti(){
  const c = $('#listaNoti');
  if(!S.usuario) return c.innerHTML = '<div class="vacio">Inicia sesión para ver tus notificaciones.</div>';
  try{
    const ns = await api('/api/notificaciones/usuario/' + S.usuario.id);
    c.innerHTML = ns.length ? ns.slice().reverse().map(n => `<div class="noti"><b>${n.mensaje}</b><div class="meta">${String(n.fecha).replace('T',' ').slice(0,16)}</div></div>`).join('')
      : '<div class="vacio">Sin notificaciones. Aparecerán al crear, pagar o cancelar una reserva.</div>';
  }catch(e){ falla(e); }
}

/* ---------- Inicio ---------- */
(async function(){
  $('#fecha').value = fechaISO(new Date());
  try{
    const ms = await api('/api/metodos-pago');
    $('#metodo').innerHTML = ms.map(m => `<option value="${m.id}">${m.nombre}</option>`).join('');
  }catch(_){}
  await cargarCanchas();
  await entrar();
})();