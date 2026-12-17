/* ==========================================================================
   ESPACIO NATURA — CATÁLOGO EDITORIAL DE PERFUMERÍA Y COSMÉTICA (SPEC 015)
   Lencería Mi Bella Afrodita · San Juan
   ========================================================================== */

let PRODUCTOS_NATURA = [];
let naturaCategoriaActiva = 'TODOS';
let naturaBusquedaActiva = '';
let naturaOrdenActivo = 'destacados';
let naturaModalInstancia = null;

function calcularPrecioFinalNatura(prod) {
    const base = Number(prod.precioMinorista || prod.precio || 0);
    const desc = Math.max(0, Math.min(90, parseInt(prod.descuentoPorcentaje || 0, 10) || 0));
    if (desc <= 0) return base;
    return Math.round(base * (100 - desc) / 100);
}

function escaparHtmlNatura(texto) {
    if (texto == null) return '';
    return String(texto)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function normalizarTextoNatura(str) {
    return (str || '').toLowerCase().trim().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
}

function obtenerFotoNatura(prod, idx = 0) {
    const raw = (Array.isArray(prod.imagenes) && prod.imagenes[idx]) ? prod.imagenes[idx] : '';
    if (typeof normalizarUrlImagen === 'function') {
        return normalizarUrlImagen(raw);
    }
    return raw || '/images/LOGO.png';
}

document.addEventListener('DOMContentLoaded', () => {
    inicializarAmbienteNatura();

    const grid = document.getElementById('natura-productos-grid');
    if (!grid) return;

    const searchInput = document.getElementById('natura-search-input');
    const searchClear = document.getElementById('natura-search-clear');
    const sortSelect = document.getElementById('natura-sort-select');

    if (searchInput) {
        searchInput.addEventListener('input', (e) => {
            naturaBusquedaActiva = e.target.value || '';
            if (searchClear) {
                searchClear.classList.toggle('d-none', naturaBusquedaActiva.trim().length === 0);
            }
            renderizarCatalogoNatura();
        });
    }

    if (sortSelect) {
        sortSelect.addEventListener('change', (e) => {
            naturaOrdenActivo = e.target.value || 'destacados';
            renderizarCatalogoNatura();
        });
    }

    const params = new URLSearchParams(window.location.search);
    const catParam = params.get('categoria');
    if (catParam) {
        naturaCategoriaActiva = catParam;
        actualizarPillsNatura();
    }

    cargarCatalogoNatura();
});

// Luz ambiental cálida reactiva al cursor en el Hero de Espacio Natura
function inicializarAmbienteNatura() {
    const stage = document.getElementById('ba-natura-hero-stage');
    const ambient = document.getElementById('ba-natura-ambient');
    if (!stage || !ambient) return;

    const finePointer = window.matchMedia && window.matchMedia('(hover: hover) and (pointer: fine)').matches;
    const reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (!finePointer || reduceMotion) return;

    stage.addEventListener('mousemove', (e) => {
        const rect = stage.getBoundingClientRect();
        const x = (e.clientX - rect.left).toFixed(1);
        const y = (e.clientY - rect.top).toFixed(1);
        ambient.style.setProperty('--nx', `${x}px`);
        ambient.style.setProperty('--ny', `${y}px`);
        ambient.style.setProperty('--nopacity', '1');
    });

    stage.addEventListener('mouseleave', () => {
        ambient.style.setProperty('--nopacity', '0');
    });
}

async function cargarCatalogoNatura() {
    const grid = document.getElementById('natura-productos-grid');
    const countLabel = document.getElementById('natura-count-label');
    if (!grid) return;

    try {
        const res = await fetch('/api/productos?seccion=NATURA');
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        PRODUCTOS_NATURA = await res.json();
        window.PRODUCTOS_NATURA = PRODUCTOS_NATURA;
        actualizarContadoresPillsNatura();
        actualizarSpotlightHeroNatura();
        actualizarPillsNatura();
        renderizarCatalogoNatura();
    } catch (err) {
        console.error('[NATURA] Error al cargar catálogo:', err);
        if (countLabel) countLabel.textContent = 'No pudimos cargar el catálogo';
        const waMsg = encodeURIComponent('Hola Mi Bella Afrodita! Quisiera consultar el stock disponible de Espacio Natura.');
        grid.innerHTML = `
            <div class="col-12">
                <div class="ba-natura-empty-lite">
                    <p class="ba-natura-empty-lite-title">No pudimos conectar con Espacio Natura</p>
                    <p class="ba-natura-empty-lite-desc">Intentá nuevamente o escribinos por WhatsApp para conocer el stock del día.</p>
                    <div class="ba-natura-empty-lite-actions">
                        <button type="button" class="ba-btn-natura-outline" onclick="cargarCatalogoNatura()">Reintentar</button>
                        <a href="https://wa.me/5492646121771?text=${waMsg}" target="_blank" rel="noopener noreferrer" class="ba-btn-natura">
                            <i class="fab fa-whatsapp me-2" aria-hidden="true"></i>Consultar por WhatsApp
                        </a>
                    </div>
                </div>
            </div>`;
    }
}

function actualizarContadoresPillsNatura() {
    const totalEl = document.getElementById('natura-pill-cnt-todos');
    if (totalEl) {
        totalEl.textContent = PRODUCTOS_NATURA.length > 0 ? `(${PRODUCTOS_NATURA.length})` : '';
    }

    const mapa = [
        { id: 'natura-pill-cnt-perfumeria', cat: 'Perfumería' },
        { id: 'natura-pill-cnt-cuerpo', cat: 'Cuerpo e Hidratación' },
        { id: 'natura-pill-cnt-rostro', cat: 'Rostro / Maquillaje' },
        { id: 'natura-pill-cnt-cabello', cat: 'Cabello' }
    ];

    mapa.forEach(({ id, cat }) => {
        const el = document.getElementById(id);
        if (!el) return;
        const catNorm = normalizarTextoNatura(cat);
        const total = PRODUCTOS_NATURA.filter(p => normalizarTextoNatura(p.categoria) === catNorm).length;
        el.textContent = total > 0 ? `(${total})` : '';
    });
}

// Si hay productos cargados, enriquece la columna derecha del Hero con una preview destacada
function actualizarSpotlightHeroNatura() {
    const mount = document.getElementById('natura-hero-spotlight');
    if (!mount || PRODUCTOS_NATURA.length === 0) return;

    const disponibles = PRODUCTOS_NATURA.filter(p => p.stock !== false);
    const pool = disponibles.length > 0 ? disponibles : PRODUCTOS_NATURA;
    const destacado = [...pool].sort((a, b) => {
        const dA = (a.destacadoInicio ? 2 : 0) + ((a.descuentoPorcentaje || 0) > 0 ? 1 : 0);
        const dB = (b.destacadoInicio ? 2 : 0) + ((b.descuentoPorcentaje || 0) > 0 ? 1 : 0);
        if (dB !== dA) return dB - dA;
        return (b.descuentoPorcentaje || 0) - (a.descuentoPorcentaje || 0);
    })[0];

    if (!destacado) return;

    const foto = obtenerFotoNatura(destacado, 0);
    const nombreEsc = escaparHtmlNatura(destacado.nombre);
    const catEsc = escaparHtmlNatura(destacado.categoria || 'Espacio Natura');
    const base = Number(destacado.precioMinorista || destacado.precio || 0);
    const desc = Math.max(0, Math.min(90, parseInt(destacado.descuentoPorcentaje || 0, 10) || 0));
    const finalPrice = calcularPrecioFinalNatura(destacado);

    mount.innerHTML = `
        <button type="button" class="ba-natura-spotlight-prod" onclick="abrirDetalleNatura(${destacado.id})" aria-label="Ver destacado: ${nombreEsc}">
            <div class="ba-spotlight-thumb">
                <img src="${foto}" alt="${nombreEsc}" loading="eager" decoding="async" onerror="imgError(this)">
            </div>
            <div class="ba-spotlight-info">
                <span class="ba-spotlight-eyebrow">DESTACADO &bull; ${catEsc}</span>
                <span class="ba-spotlight-prod-name">${nombreEsc}</span>
                <div class="ba-spotlight-price-row">
                    ${desc > 0 ? `<span class="ba-spotlight-strike">$${base.toLocaleString('es-AR')}</span>` : ''}
                    <span class="ba-spotlight-price">$${finalPrice.toLocaleString('es-AR')}</span>
                    ${desc > 0 ? `<span class="ba-natura-off-pill">-${desc}% OFF</span>` : ''}
                </div>
            </div>
        </button>`;
}

function actualizarPillsNatura() {
    const activeNorm = normalizarTextoNatura(naturaCategoriaActiva);

    document.querySelectorAll('#natura-cat-pills .natura-cat-pill').forEach(btn => {
        const catBtn = btn.getAttribute('data-cat') || 'TODOS';
        const isActive = normalizarTextoNatura(catBtn) === activeNorm;
        btn.classList.toggle('active', isActive);
        btn.setAttribute('aria-selected', isActive ? 'true' : 'false');
    });
}

window.filtrarCategoriaNatura = function (categoria) {
    naturaCategoriaActiva = categoria || 'TODOS';
    actualizarPillsNatura();
    renderizarCatalogoNatura();
};

window.limpiarBusquedaNatura = function () {
    const input = document.getElementById('natura-search-input');
    const clearBtn = document.getElementById('natura-search-clear');
    naturaBusquedaActiva = '';
    if (input) input.value = '';
    if (clearBtn) clearBtn.classList.add('d-none');
    renderizarCatalogoNatura();
};

function renderizarCatalogoNatura() {
    const grid = document.getElementById('natura-productos-grid');
    const countLabel = document.getElementById('natura-count-label');
    if (!grid) return;

    const catNorm = normalizarTextoNatura(naturaCategoriaActiva);
    const busqNorm = normalizarTextoNatura(naturaBusquedaActiva);

    let filtrados = PRODUCTOS_NATURA.filter(p => {
        const catOk = catNorm === 'todos' || !catNorm || normalizarTextoNatura(p.categoria) === catNorm;
        const busqOk = !busqNorm ||
            normalizarTextoNatura(p.nombre).includes(busqNorm) ||
            normalizarTextoNatura(p.descripcion).includes(busqNorm) ||
            normalizarTextoNatura(p.categoria).includes(busqNorm);
        return catOk && busqOk;
    });

    filtrados.sort((a, b) => {
        if (naturaOrdenActivo === 'promo') {
            return (b.descuentoPorcentaje || 0) - (a.descuentoPorcentaje || 0);
        }
        if (naturaOrdenActivo === 'precio-asc') {
            return calcularPrecioFinalNatura(a) - calcularPrecioFinalNatura(b);
        }
        if (naturaOrdenActivo === 'precio-desc') {
            return calcularPrecioFinalNatura(b) - calcularPrecioFinalNatura(a);
        }
        const destDiff = (b.destacadoInicio ? 1 : 0) - (a.destacadoInicio ? 1 : 0);
        if (destDiff !== 0) return destDiff;
        return (b.id || 0) - (a.id || 0);
    });

    if (countLabel) {
        const n = filtrados.length;
        countLabel.textContent = n === 1 ? '1 producto disponible' : `${n} productos disponibles`;
    }

    if (filtrados.length === 0) {
        const hayProductosEnCatalogo = PRODUCTOS_NATURA.length > 0;
        const hayFiltros = catNorm !== 'todos' || busqNorm.length > 0;
        const waMsg = encodeURIComponent('Hola Mi Bella Afrodita! Quisiera consultar por stock y encargos del ciclo vigente de Espacio Natura.');

        if (hayProductosEnCatalogo && hayFiltros) {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="ba-natura-empty-lite">
                        <p class="ba-natura-empty-lite-title">No hay productos en esta selección</p>
                        <p class="ba-natura-empty-lite-desc">Probá ver todas las líneas o consultanos por encargos del ciclo vigente.</p>
                        <div class="ba-natura-empty-lite-actions">
                            <button type="button" class="ba-btn-natura-outline" onclick="filtrarCategoriaNatura('TODOS'); limpiarBusquedaNatura();">
                                Ver todo Espacio Natura
                            </button>
                            <a href="https://wa.me/5492646121771?text=${waMsg}" target="_blank" rel="noopener noreferrer" class="ba-btn-natura">
                                <i class="fab fa-whatsapp me-2" aria-hidden="true"></i>Consultar por WhatsApp
                            </a>
                        </div>
                    </div>
                </div>`;
        } else {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="ba-natura-empty-lite">
                        <p class="ba-natura-empty-lite-title">Consultá el stock y encargos del ciclo vigente</p>
                        <p class="ba-natura-empty-lite-desc">Estamos actualizando los ingresos de Espacio Natura en San Juan. Escribinos directo para conocer disponibilidad inmediata o encargar tu línea favorita.</p>
                        <div class="ba-natura-empty-lite-actions">
                            <a href="https://wa.me/5492646121771?text=${waMsg}" target="_blank" rel="noopener noreferrer" class="ba-btn-natura">
                                <i class="fab fa-whatsapp me-2" aria-hidden="true"></i>Consultar stock y encargos por WhatsApp
                            </a>
                        </div>
                    </div>
                </div>`;
        }
        return;
    }

    grid.innerHTML = filtrados.map(prod => construirTarjetaNaturaHtml(prod)).join('');
}

function construirTarjetaNaturaHtml(prod) {
    const foto = obtenerFotoNatura(prod, 0);
    const nombreEsc = escaparHtmlNatura(prod.nombre);
    const catEsc = escaparHtmlNatura(prod.categoria || 'Espacio Natura');
    const base = Number(prod.precioMinorista || prod.precio || 0);
    const desc = Math.max(0, Math.min(90, parseInt(prod.descuentoPorcentaje || 0, 10) || 0));
    const finalPrice = calcularPrecioFinalNatura(prod);
    const agotado = prod.stock === false;

    const badgeAgotado = agotado ? '<span class="badge-natura-agotado">Sin stock</span>' : '';

    const bloquePrecio = desc > 0
        ? `<div class="ba-cosmetic-price-block">
               <span class="price-original-strike">$${base.toLocaleString('es-AR')}</span>
               <div class="ba-cosmetic-price-row">
                   <span class="natura-price-final">$${finalPrice.toLocaleString('es-AR')}</span>
                   <span class="ba-natura-off-pill">-${desc}% OFF</span>
               </div>
           </div>`
        : `<div class="ba-cosmetic-price-block">
               <div class="ba-cosmetic-price-row">
                   <span class="natura-price-final">$${base.toLocaleString('es-AR')}</span>
               </div>
           </div>`;

    return `
        <div class="col-6 col-md-4 col-lg-3 d-flex">
            <article class="ba-natura-card ba-cosmetic-card w-100 d-flex flex-column">
                <div class="ba-cosmetic-media" onclick="abrirDetalleNatura(${prod.id})" role="button" tabindex="0" aria-label="Ver detalles de ${nombreEsc}">
                    <img src="${foto}" alt="${nombreEsc}" loading="lazy" decoding="async" onerror="imgError(this)">
                    ${badgeAgotado ? `<div class="ba-natura-badges">${badgeAgotado}</div>` : ''}
                </div>
                <div class="ba-cosmetic-body d-flex flex-column flex-grow-1">
                    <span class="ba-cosmetic-cat">${catEsc}</span>
                    <h3 class="ba-cosmetic-title" onclick="abrirDetalleNatura(${prod.id})">${nombreEsc}</h3>
                    ${bloquePrecio}
                    <div class="mt-auto pt-2">
                        <button type="button"
                                class="ba-btn-cosmetic-outline w-100"
                                ${agotado ? 'disabled' : ''}
                                onclick="sumarNaturaDesdeCatalogo(event, ${prod.id})">
                            ${agotado ? 'Sin stock' : 'Agregar a mi bolsa'}
                        </button>
                    </div>
                </div>
            </article>
        </div>`;
}

window.sumarNaturaDesdeCatalogo = function (event, id) {
    if (event && typeof event.stopPropagation === 'function') event.stopPropagation();
    const prod = PRODUCTOS_NATURA.find(p => String(p.id) === String(id));
    if (!prod) return;
    if (typeof window.agregarProductoNaturaAlCarrito === 'function') {
        window.agregarProductoNaturaAlCarrito(prod, event);
    }
};

window.abrirDetalleNatura = function (id) {
    const prod = PRODUCTOS_NATURA.find(p => String(p.id) === String(id));
    if (!prod) return;

    const modalEl = document.getElementById('modalDetalleNatura');
    if (!modalEl) return;

    const fotoPrincipal = obtenerFotoNatura(prod, 0);
    const base = Number(prod.precioMinorista || prod.precio || 0);
    const desc = Math.max(0, Math.min(90, parseInt(prod.descuentoPorcentaje || 0, 10) || 0));
    const finalPrice = calcularPrecioFinalNatura(prod);
    const agotado = prod.stock === false;

    const catEl = document.getElementById('natura-modal-cat');
    const titleEl = document.getElementById('natura-modal-titulo');
    const imgEl = document.getElementById('natura-modal-img');
    const badgeOffEl = document.getElementById('natura-modal-badge-off');
    const thumbsEl = document.getElementById('natura-modal-thumbs');
    const preciosEl = document.getElementById('natura-modal-precios');
    const descEl = document.getElementById('natura-modal-desc');
    const btnAdd = document.getElementById('natura-modal-btn-add');
    const waLink = document.getElementById('natura-modal-wa-link');

    if (catEl) catEl.textContent = prod.categoria || 'Espacio Natura';
    if (titleEl) titleEl.textContent = prod.nombre || 'Producto Natura';
    if (imgEl) {
        imgEl.src = fotoPrincipal;
        imgEl.alt = prod.nombre || 'Producto Natura';
    }

    if (badgeOffEl) {
        if (desc > 0) {
            badgeOffEl.textContent = `-${desc}% OFF`;
            badgeOffEl.classList.remove('d-none');
        } else {
            badgeOffEl.classList.add('d-none');
        }
    }

    if (thumbsEl) {
        const imgs = Array.isArray(prod.imagenes) && prod.imagenes.length > 1 ? prod.imagenes : [];
        thumbsEl.innerHTML = imgs.map((url, idx) => {
            const norm = typeof normalizarUrlImagen === 'function' ? normalizarUrlImagen(url) : url;
            return `<button type="button" class="ba-natura-thumb ${idx === 0 ? 'active' : ''}" onclick="cambiarFotoModalNatura('${norm.replace(/'/g, "\\'")}', this)" aria-label="Ver foto ${idx + 1}">
                        <img src="${norm}" alt="Miniatura ${idx + 1}" onerror="imgError(this)">
                    </button>`;
        }).join('');
    }

    if (preciosEl) {
        preciosEl.innerHTML = desc > 0
            ? `<div class="d-flex align-items-baseline gap-2 flex-wrap">
                   <span class="natura-price-final fs-3">$${finalPrice.toLocaleString('es-AR')}</span>
                   <span class="price-original-strike fs-6">$${base.toLocaleString('es-AR')}</span>
                   <span class="ba-natura-off-pill">-${desc}% OFF</span>
               </div>`
            : `<div class="natura-price-final fs-3">$${base.toLocaleString('es-AR')}</div>`;
    }

    if (descEl) {
        descEl.textContent = (prod.descripcion && prod.descripcion.trim())
            ? prod.descripcion
            : 'Producto original de Espacio Natura disponible en Lencería Mi Bella Afrodita (San Juan).';
    }

    if (btnAdd) {
        btnAdd.disabled = agotado;
        btnAdd.innerHTML = agotado
            ? 'Sin stock momentáneamente'
            : '<i class="fas fa-shopping-bag me-2" aria-hidden="true"></i>Agregar a mi bolsa';
        btnAdd.onclick = () => {
            if (typeof window.agregarProductoNaturaAlCarrito === 'function') {
                window.agregarProductoNaturaAlCarrito(prod);
                if (naturaModalInstancia) naturaModalInstancia.hide();
            }
        };
    }

    if (waLink) {
        const msg = `Hola Mi Bella Afrodita! Quiero consultar por el producto de Espacio Natura: ${prod.nombre} ($${finalPrice.toLocaleString('es-AR')}).`;
        waLink.href = `https://wa.me/5492646121771?text=${encodeURIComponent(msg)}`;
    }

    naturaModalInstancia = bootstrap.Modal.getOrCreateInstance(modalEl);
    naturaModalInstancia.show();
};

window.cambiarFotoModalNatura = function (url, btn) {
    const imgEl = document.getElementById('natura-modal-img');
    if (imgEl) imgEl.src = url;
    document.querySelectorAll('#natura-modal-thumbs .ba-natura-thumb').forEach(b => b.classList.remove('active'));
    if (btn) btn.classList.add('active');
};
