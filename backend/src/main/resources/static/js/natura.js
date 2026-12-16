/* ==========================================================================
   ESPACIO NATURA — CATÁLOGO EDITORIAL E IDENTIDAD BOTÁNICA (SPEC 012 & 013)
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
        actualizarPillsYUniversosNatura();
    }

    cargarCatalogoNatura();
});

// Luz ambiental cálida reactiva al cursor en el Hero Botánico de Espacio Natura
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
        actualizarContadoresUniversosNatura();
        actualizarPillsYUniversosNatura();
        renderizarCatalogoNatura();
    } catch (err) {
        console.error('[NATURA] Error al cargar catálogo:', err);
        if (countLabel) countLabel.textContent = 'No pudimos cargar el catálogo';
        grid.innerHTML = `
            <div class="col-12">
                <div class="ba-natura-empty-editorial">
                    <span class="ba-natura-empty-icon" aria-hidden="true"><i class="fas fa-leaf"></i></span>
                    <h3 class="ba-natura-empty-title">No pudimos conectar con Espacio Natura</h3>
                    <p class="ba-natura-empty-desc">Intentá recargar la página o escribinos por WhatsApp para conocer el stock disponible del día.</p>
                    <div class="ba-natura-empty-actions">
                        <button type="button" class="ba-btn-natura" onclick="cargarCatalogoNatura()">Reintentar</button>
                        <a href="https://wa.me/5492646121771?text=Hola%20Mi%20Bella%20Afrodita!%20Quisiera%20consultar%20el%20cat%C3%A1logo%20de%20Espacio%20Natura." target="_blank" rel="noopener noreferrer" class="ba-natura-empty-link">
                            <i class="fab fa-whatsapp me-1" aria-hidden="true"></i>Consultar por WhatsApp
                        </a>
                    </div>
                </div>
            </div>`;
    }
}

function actualizarContadoresUniversosNatura() {
    const mapa = [
        { id: 'natura-cnt-perfumeria', cat: 'Perfumería' },
        { id: 'natura-cnt-cuerpo', cat: 'Cuerpo e Hidratación' },
        { id: 'natura-cnt-rostro', cat: 'Rostro / Maquillaje' },
        { id: 'natura-cnt-cabello', cat: 'Cabello' }
    ];

    mapa.forEach(({ id, cat }) => {
        const el = document.getElementById(id);
        if (!el) return;
        const catNorm = normalizarTextoNatura(cat);
        const total = PRODUCTOS_NATURA.filter(p => normalizarTextoNatura(p.categoria) === catNorm).length;
        el.textContent = total === 1 ? '1 disponible' : `${total} disponibles`;
    });
}

function actualizarPillsYUniversosNatura() {
    const activeNorm = normalizarTextoNatura(naturaCategoriaActiva);

    document.querySelectorAll('#natura-cat-pills .natura-cat-pill').forEach(btn => {
        const catBtn = btn.getAttribute('data-cat') || 'TODOS';
        const isActive = normalizarTextoNatura(catBtn) === activeNorm;
        btn.classList.toggle('active', isActive);
        btn.setAttribute('aria-selected', isActive ? 'true' : 'false');
    });

    document.querySelectorAll('#natura-universos-grid .ba-natura-universo-card').forEach(card => {
        const univ = card.getAttribute('data-universo') || '';
        const isActive = activeNorm !== 'todos' && normalizarTextoNatura(univ) === activeNorm;
        card.classList.toggle('active', isActive);
        card.setAttribute('aria-pressed', isActive ? 'true' : 'false');
    });

    const resetBtn = document.getElementById('btn-natura-ver-todos');
    if (resetBtn) {
        resetBtn.classList.toggle('d-none', activeNorm === 'todos' || !activeNorm);
    }
}

window.toggleUniversoNatura = function (categoria) {
    const actualNorm = normalizarTextoNatura(naturaCategoriaActiva);
    const nuevaNorm = normalizarTextoNatura(categoria);
    naturaCategoriaActiva = (actualNorm === nuevaNorm) ? 'TODOS' : categoria;
    actualizarPillsYUniversosNatura();
    renderizarCatalogoNatura();

    const catalogEl = document.getElementById('natura-catalogo-section');
    if (catalogEl && window.innerWidth < 768) {
        catalogEl.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
};

window.filtrarCategoriaNatura = function (categoria) {
    naturaCategoriaActiva = categoria || 'TODOS';
    actualizarPillsYUniversosNatura();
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
        const waMsg = encodeURIComponent('Hola Mi Bella Afrodita! Quisiera consultar el catálogo y encargos disponibles de Espacio Natura.');

        if (hayProductosEnCatalogo && hayFiltros) {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="ba-natura-empty-editorial">
                        <span class="ba-natura-empty-icon" aria-hidden="true"><i class="fas fa-magnifying-glass"></i></span>
                        <h3 class="ba-natura-empty-title">Sin coincidencias en este filtro</h3>
                        <p class="ba-natura-empty-desc">No encontramos productos de Espacio Natura con esa combinación. Probá ver todas las líneas o consultanos por encargos de ciclo.</p>
                        <div class="ba-natura-empty-actions">
                            <button type="button" class="ba-btn-natura" onclick="filtrarCategoriaNatura('TODOS'); limpiarBusquedaNatura();">
                                Ver todo Espacio Natura
                            </button>
                            <a href="https://wa.me/5492646121771?text=${waMsg}" target="_blank" rel="noopener noreferrer" class="ba-natura-empty-link">
                                <i class="fab fa-whatsapp me-1" aria-hidden="true"></i>Consultar encargos por WhatsApp
                            </a>
                        </div>
                    </div>
                </div>`;
        } else {
            grid.innerHTML = `
                <div class="col-12">
                    <div class="ba-natura-empty-editorial">
                        <span class="ba-natura-empty-icon" aria-hidden="true"><i class="fas fa-leaf"></i></span>
                        <span class="ba-eyebrow ba-eyebrow-natura mb-1">ESPACIO NATURA &bull; CICLO ACTIVO</span>
                        <h3 class="ba-natura-empty-title">Estamos renovando el stock de Espacio Natura</h3>
                        <p class="ba-natura-empty-desc">
                            Muy pronto vas a ver aquí nuestras fragancias, hidratantes, cuidado facial y cabello con entrega inmediata en San Juan. Mientras tanto, consultanos por stock del día o encargos del ciclo vigente.
                        </p>
                        <div class="ba-natura-empty-actions">
                            <a href="https://wa.me/5492646121771?text=${waMsg}" target="_blank" rel="noopener noreferrer" class="ba-btn-natura">
                                <i class="fab fa-whatsapp me-2" aria-hidden="true"></i>Consultar catálogo y encargos Natura por WhatsApp
                            </a>
                            <a href="./productos.html" class="ba-natura-empty-link">
                                Explorar colección de Lencería <i class="fas fa-arrow-right ms-1" aria-hidden="true"></i>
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

    const badgePromo = desc > 0
        ? `<span class="badge-natura-off">${desc}% OFF</span>`
        : (prod.destacadoInicio ? '<span class="badge-natura-dest">Destacado</span>' : '');

    const badgeAgotado = agotado ? '<span class="badge-natura-agotado">Sin stock</span>' : '';

    const bloquePrecio = desc > 0
        ? `<div class="natura-price-wrap">
               <span class="price-original-strike">$${base.toLocaleString('es-AR')}</span>
               <span class="natura-price-final">$${finalPrice.toLocaleString('es-AR')}</span>
           </div>`
        : `<div class="natura-price-wrap">
               <span class="natura-price-final">$${base.toLocaleString('es-AR')}</span>
           </div>`;

    return `
        <div class="col-6 col-md-4 col-lg-3 d-flex">
            <article class="ba-natura-card w-100 d-flex flex-column">
                <div class="ba-natura-card-media" onclick="abrirDetalleNatura(${prod.id})" role="button" tabindex="0" aria-label="Ver detalles de ${nombreEsc}">
                    <img src="${foto}" alt="${nombreEsc}" loading="lazy" decoding="async" onerror="imgError(this)">
                    <div class="ba-natura-badges">
                        ${badgePromo}
                        ${badgeAgotado}
                    </div>
                </div>
                <div class="ba-natura-card-body d-flex flex-column flex-grow-1">
                    <span class="ba-natura-card-cat"><i class="fas fa-leaf me-1" aria-hidden="true"></i>${catEsc}</span>
                    <h3 class="ba-natura-card-title" onclick="abrirDetalleNatura(${prod.id})">${nombreEsc}</h3>
                    ${bloquePrecio}
                    <div class="mt-auto pt-2">
                        <button type="button"
                                class="ba-btn-natura-card w-100"
                                ${agotado ? 'disabled' : ''}
                                onclick="sumarNaturaDesdeCatalogo(event, ${prod.id})">
                            ${agotado ? 'Agotado' : '<i class="fas fa-shopping-bag me-1" aria-hidden="true"></i>Agregar a mi bolsa'}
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
            badgeOffEl.textContent = `${desc}% OFF`;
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
                   <span class="badge-natura-off-inline">Ahorrás $${(base - finalPrice).toLocaleString('es-AR')}</span>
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
