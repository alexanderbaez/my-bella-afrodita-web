/* ==========================================================================
   ESPACIO NATURA — CATÁLOGO DEDICADO (SPEC 012)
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
        actualizarPillsCategoriaNatura();
    }

    cargarCatalogoNatura();
});

async function cargarCatalogoNatura() {
    const grid = document.getElementById('natura-productos-grid');
    const countLabel = document.getElementById('natura-count-label');
    if (!grid) return;

    try {
        const res = await fetch('/api/productos?seccion=NATURA');
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        PRODUCTOS_NATURA = await res.json();
        window.PRODUCTOS_NATURA = PRODUCTOS_NATURA;
        renderizarCatalogoNatura();
    } catch (err) {
        console.error('[NATURA] Error al cargar catálogo:', err);
        if (countLabel) countLabel.textContent = 'No pudimos cargar el catálogo';
        grid.innerHTML = `
            <div class="col-12">
                <div class="ba-natura-empty">
                    <i class="fas fa-leaf fa-2x mb-3" aria-hidden="true"></i>
                    <h3 class="font-playfair fw-bold mb-2">No pudimos conectar con Espacio Natura</h3>
                    <p class="text-muted small mb-3">Intentá recargar la página o escribinos por WhatsApp para conocer el stock del día.</p>
                    <button type="button" class="ba-btn-natura" onclick="cargarCatalogoNatura()">Reintentar</button>
                </div>
            </div>`;
    }
}

function actualizarPillsCategoriaNatura() {
    const pills = document.querySelectorAll('#natura-cat-pills .natura-cat-pill');
    const activeNorm = normalizarTextoNatura(naturaCategoriaActiva);
    pills.forEach(btn => {
        const catBtn = btn.getAttribute('data-cat') || 'TODOS';
        const isActive = normalizarTextoNatura(catBtn) === activeNorm;
        btn.classList.toggle('active', isActive);
        btn.setAttribute('aria-selected', isActive ? 'true' : 'false');
    });
}

window.filtrarCategoriaNatura = function (categoria) {
    naturaCategoriaActiva = categoria || 'TODOS';
    actualizarPillsCategoriaNatura();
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
        // destacados por defecto
        const destDiff = (b.destacadoInicio ? 1 : 0) - (a.destacadoInicio ? 1 : 0);
        if (destDiff !== 0) return destDiff;
        return (b.id || 0) - (a.id || 0);
    });

    if (countLabel) {
        const n = filtrados.length;
        countLabel.textContent = n === 1 ? '1 producto disponible' : `${n} productos disponibles`;
    }

    if (filtrados.length === 0) {
        const hayFiltros = catNorm !== 'todos' || busqNorm.length > 0;
        grid.innerHTML = `
            <div class="col-12">
                <div class="ba-natura-empty">
                    <i class="fas fa-leaf fa-2x mb-3" aria-hidden="true"></i>
                    <h3 class="font-playfair fw-bold mb-2">${hayFiltros ? 'Sin coincidencias en esta búsqueda' : 'Próximamente nuevos productos Natura'}</h3>
                    <p class="text-muted small mb-3">${hayFiltros ? 'Probá con otra categoría o limpiá los filtros activos.' : 'Estamos preparando el nuevo ingreso de Espacio Natura. Consultanos por WhatsApp o explorá nuestra colección de lencería.'}</p>
                    ${hayFiltros
                        ? '<button type="button" class="ba-btn-natura" onclick="filtrarCategoriaNatura(\'TODOS\'); limpiarBusquedaNatura();">Ver todo Espacio Natura</button>'
                        : '<a href="./productos.html" class="ba-btn-primary text-decoration-none">Explorar Lencería</a>'}
                </div>
            </div>`;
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
                    <span class="ba-natura-card-cat">${catEsc}</span>
                    <h3 class="ba-natura-card-title" onclick="abrirDetalleNatura(${prod.id})">${nombreEsc}</h3>
                    ${bloquePrecio}
                    <div class="mt-auto pt-2">
                        <button type="button"
                                class="ba-btn-natura-card w-100"
                                ${agotado ? 'disabled' : ''}
                                onclick="sumarNaturaDesdeCatalogo(event, ${prod.id})">
                            ${agotado ? 'Agotado' : '<i class="fas fa-shopping-bag me-1" aria-hidden="true"></i>Sumar a la bolsa'}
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
            : '<i class="fas fa-shopping-bag me-2" aria-hidden="true"></i>Sumar a la bolsa';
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
