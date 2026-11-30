/* ==========================================================================
   UX HELPERS - MI BELLA AFRODITA
   Se carga ANTES de script.js / producto.js en las vistas públicas.
   Sin dependencias; no toca lógica de negocio ni endpoints.
   ========================================================================== */

// --- Placeholder local (reemplaza a via.placeholder.com; un data-URI no puede fallar) ---
const IMG_FALLBACK = 'data:image/svg+xml;utf8,' + encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 400">' +
    '<rect width="300" height="400" fill="#FAF6F3"/>' +
    '<text x="150" y="205" text-anchor="middle" font-family="Georgia,serif" ' +
    'font-size="16" fill="#C5A059" letter-spacing="2">MI BELLA AFRODITA</text>' +
    '</svg>');
window.IMG_FALLBACK = IMG_FALLBACK;

window.imgError = function (img) {
    img.onerror = null; // evita bucles si el fallback fallara
    img.src = IMG_FALLBACK;
    img.classList.add('is-loaded');
    img.parentElement && img.parentElement.classList.remove('is-loading');
};

window.imgLoaded = function (img) {
    img.classList.add('is-loaded');
    img.parentElement && img.parentElement.classList.remove('is-loading');
};

// --- Skeleton shimmer para grillas (se reemplaza solo al renderizar el contenido real) ---
window.renderSkeletonGrid = function (container, n, colClass) {
    if (!container) return;
    const cols = colClass || 'col-6 col-md-4 col-lg-3';
    container.innerHTML = Array.from({ length: n || 8 }, function () {
        return '<div class="' + cols + ' skeleton-col" aria-hidden="true">' +
            '<div class="skeleton skeleton-card"></div>' +
            '<div class="skeleton skeleton-line short"></div>' +
            '<div class="skeleton skeleton-line"></div>' +
            '</div>';
    }).join('') + '<span class="visually-hidden" role="status">Cargando colección…</span>';
};

// --- Teléfono argentino flexible: acepta 264 555-1234, 0264 15 555 1234, +54 9 264 5551234, etc. ---
window.esTelefonoArgentinoValido = function (valor) {
    const d = String(valor || '').replace(/\D/g, '');
    return d.length >= 8 && d.length <= 13;
};

// --- Validación inline: marca campo, mensaje accesible ---
window.marcarCampoInvalido = function (el, mensaje) {
    if (!el) return;
    el.classList.add('is-invalid');
    el.setAttribute('aria-invalid', 'true');
    const parent = el.closest('.swal-field') || el.parentElement;
    let fb = parent.querySelector('.field-error[data-for="' + el.id + '"]');
    if (!fb) {
        fb = document.createElement('div');
        fb.className = 'field-error';
        fb.id = el.id + '-error';
        fb.dataset.for = el.id;
        fb.setAttribute('role', 'alert');
        el.insertAdjacentElement('afterend', fb);
    }
    fb.textContent = mensaje;
    el.setAttribute('aria-describedby', fb.id);
};

window.limpiarCampoInvalido = function (el) {
    if (!el) return;
    el.classList.remove('is-invalid');
    el.removeAttribute('aria-invalid');
    el.removeAttribute('aria-describedby');
    const parent = el.closest('.swal-field') || el.parentElement;
    const fb = parent && parent.querySelector('.field-error[data-for="' + el.id + '"]');
    if (fb) fb.remove();
};

// --- Blindaje Dinámico del Botón Flotante de WhatsApp ---
const WA_OFICIAL_URL = "https://wa.me/5492646121771?text=Hola!%20Quisiera%20hacer%20una%20consulta%20sobre%20lencer%C3%ADa%20en%20Mi%20Bella%20Afrodita%20%E2%9C%A8";
window.WA_OFICIAL_URL = WA_OFICIAL_URL;

function forzarEnlaceWhatsAppOficial() {
    const botones = document.querySelectorAll('.whatsapp-flotante, a[href*="5492646121771"]');
    botones.forEach(btn => {
        if (btn.classList.contains('whatsapp-flotante') || (btn.href && btn.href.toLowerCase().includes('boutique'))) {
            btn.href = WA_OFICIAL_URL;
            btn.setAttribute('href', WA_OFICIAL_URL);
        }
    });
}

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', forzarEnlaceWhatsAppOficial);
} else {
    forzarEnlaceWhatsAppOficial();
}

// Interceptor en captura para asegurar que cualquier click en el botón flotante use la URL canónica
document.addEventListener('click', function(e) {
    const btn = e.target && e.target.closest && e.target.closest('.whatsapp-flotante');
    if (btn) {
        btn.href = WA_OFICIAL_URL;
        btn.setAttribute('href', WA_OFICIAL_URL);
    }
}, true);

// --- Componentes Compartidos (Drawer de Bolsa + Modales de Confianza y Medidas) ---
const TEMPLATE_CART_DRAWER = `
    <!-- Slide-Over Shopping Bag Drawer (Bolsa de Compras Exclusiva) -->
    <div id="cart-drawer-overlay" class="cart-drawer-overlay" onclick="cerrarCarritoDrawer()"></div>
    <aside id="cart-drawer" class="cart-drawer" aria-label="Bolsa de Compras Exclusiva">
        <!-- Drawer Header -->
        <div class="cart-drawer-header">
            <div class="d-flex align-items-center">
                <i class="fas fa-shopping-bag me-2" style="color: var(--color-secondary);"></i>
                <h5 class="mb-0">Bolsa de Compras</h5>
                <span id="drawer-cart-count" class="badge rounded-pill ms-2" style="background: linear-gradient(135deg, var(--color-secondary), var(--color-primary)); color: #FFFFFF; font-size: 0.65rem;">0</span>
            </div>
            <button type="button" class="btn-close-drawer" onclick="cerrarCarritoDrawer()" aria-label="Cerrar">&times;</button>
        </div>

        <!-- Drawer Body -->
        <div class="cart-drawer-body" id="cart-items-container">
            <!-- Barra de Gamificación Mayorista -->
            <div id="ux-wholesale-progress-container" class="cart-wholesale-banner mb-3">
                <div class="d-flex justify-content-between mb-1.5 small">
                    <span id="ux-progress-text" class="fw-semibold" style="font-size: 0.74rem; color: var(--text-charcoal);">Agregando prendas...</span>
                    <span id="ux-progress-percent" class="fw-bold" style="font-size: 0.74rem; color: var(--color-secondary);">0/3</span>
                </div>
                <div class="progress-wholesale-bar">
                    <div id="ux-progress-bar-fill" class="progress-wholesale-fill" style="width: 0%;"></div>
                </div>
            </div>

            <!-- Items List -->
            <div id="cart-items">
                <p class="text-center py-5 text-muted">Tu bolsa de compras está vacía.</p>
            </div>
        </div>

        <!-- Drawer Footer -->
        <div class="cart-drawer-footer">
            <!-- Selector de Método de Entrega en el Carrito (Exclusivo Moto San Juan) -->
            <div class="shipping-selector-group">
                <div class="d-flex justify-content-between align-items-center mb-1">
                    <span class="small text-uppercase fw-bold" style="font-size: 0.68rem; letter-spacing: 1px; color: var(--text-charcoal);">
                        <i class="fas fa-motorcycle me-1" style="color: var(--color-secondary);"></i> Logística Exclusiva San Juan:
                    </span>
                    <span id="drawer-shipping-badge" class="badge-free-shipping" style="background: var(--bg-rose-subtle); color: var(--color-secondary); border: 1px solid rgba(217, 107, 123, 0.25);">A coordinar</span>
                </div>

                <div class="shipping-option-card active" id="card-ship-moto">
                    <div class="d-flex align-items-start gap-2">
                        <i class="fas fa-motorcycle text-dark mt-1" style="font-size: 1.05rem;"></i>
                        <div>
                            <div class="small fw-semibold text-dark">Envío a Domicilio en Moto (San Juan)</div>
                            <small class="text-muted d-block" style="font-size: 0.68rem; line-height: 1.25;">
                                Costo de envío a coordinar según zona exacta (se abona al recibir o junto con el pago).
                            </small>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Resumen de Costos -->
            <div id="ux-savings-container" class="d-flex justify-content-between align-items-center mb-1 d-none">
                <span class="small fw-semibold" style="color: var(--gold-dark); font-size: 0.74rem;">
                    <i class="fas fa-sparkles me-1"></i> Ahorro Mayorista x3:
                </span>
                <span id="ux-savings-amount" class="fw-bold small" style="color: var(--gold-dark);">-$0</span>
            </div>

            <div class="d-flex justify-content-between align-items-center mb-1 text-muted" style="font-size: 0.76rem;">
                <span>Subtotal Prendas:</span>
                <span id="drawer-subtotal" class="fw-semibold text-dark">$0</span>
            </div>

            <div class="d-flex justify-content-between align-items-center mb-2 text-muted" style="font-size: 0.76rem;">
                <span>Envío en Moto:</span>
                <span id="drawer-shipping-cost" class="fw-semibold text-dark" style="font-size: 0.73rem;">A cotizar por zona</span>
            </div>

            <div class="d-flex justify-content-between align-items-baseline mb-3 pt-2 border-top">
                <span class="text-uppercase small fw-semibold" style="letter-spacing: 1.5px; font-size: 0.72rem; color: var(--text-taupe);">Total Prendas:</span>
                <div id="cart-total" class="fw-bold h4 mb-0 font-serif" style="color: var(--text-charcoal);">$0</div>
            </div>

            <button type="button" class="btn btn-whatsapp-checkout w-100 mb-2" onclick="enviarPedidoWhatsApp()">
                <i class="fab fa-whatsapp me-2 fa-lg"></i> FINALIZAR COMPRA VÍA WHATSAPP
            </button>
            <div class="text-center mt-2">
                <button type="button" class="btn btn-link text-muted p-0 text-decoration-none" style="font-size: 0.7rem; text-transform: uppercase; letter-spacing: 1px;" onclick="confirmarVaciarCarrito()">
                    <i class="fas fa-trash-alt me-1"></i> Vaciar Bolsa
                </button>
            </div>
        </div>
    </aside>
`;

const TEMPLATE_MODAL_GUIA_MEDIDAS = `
    <!-- Modal Guía de Medidas (cm) -->
    <div class="modal fade" id="modalGuiaMedidas" tabindex="-1" aria-labelledby="modalGuiaMedidasLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered modal-lg">
            <div class="modal-content modal-luxury-content">
                <div class="modal-header modal-luxury-header">
                    <div>
                        <span class="section-eyebrow mb-1">Anatomía & Calce Perfecto</span>
                        <h4 class="modal-luxury-title" id="modalGuiaMedidasLabel">Guía de Medidas (cm)</h4>
                    </div>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
                </div>
                <div class="modal-body p-4">
                    <ul class="nav nav-tabs nav-tabs-luxury mb-4" id="medidasTabs" role="tablist">
                        <li class="nav-item" role="presentation">
                            <button class="nav-link active" id="tab-conjuntos-btn" data-bs-toggle="tab" data-bs-target="#tab-conjuntos" type="button" role="tab">Conjuntos & Corpiños</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="tab-bombachas-btn" data-bs-toggle="tab" data-bs-target="#tab-bombachas" type="button" role="tab">Bombachas & Colaless</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="tab-hombres-btn" data-bs-toggle="tab" data-bs-target="#tab-hombres" type="button" role="tab">Boxers Masculinos</button>
                        </li>
                    </ul>

                    <div class="tab-content" id="medidasTabsContent">
                        <!-- Conjuntos -->
                        <div class="tab-pane fade show active" id="tab-conjuntos" role="tabpanel">
                            <div class="table-responsive">
                                <table class="table table-bordered table-measure-guide text-center">
                                    <thead>
                                        <tr>
                                            <th>Talle</th>
                                            <th>Contorno de Busto</th>
                                            <th>Bajo Busto (Tórax)</th>
                                            <th>Equivalencia Arg</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td><strong>85</strong></td>
                                            <td>83 - 87 cm</td>
                                            <td>68 - 72 cm</td>
                                            <td>Small (S)</td>
                                        </tr>
                                        <tr>
                                            <td><strong>90</strong></td>
                                            <td>88 - 92 cm</td>
                                            <td>73 - 77 cm</td>
                                            <td>Medium (M)</td>
                                        </tr>
                                        <tr>
                                            <td><strong>95</strong></td>
                                            <td>93 - 97 cm</td>
                                            <td>78 - 82 cm</td>
                                            <td>Large (L)</td>
                                        </tr>
                                        <tr>
                                            <td><strong>100</strong></td>
                                            <td>98 - 102 cm</td>
                                            <td>83 - 87 cm</td>
                                            <td>Extra Large (XL)</td>
                                        </tr>
                                        <tr>
                                            <td><strong>105</strong></td>
                                            <td>103 - 108 cm</td>
                                            <td>88 - 92 cm</td>
                                            <td>XXL</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                            <div class="measure-tip-box">
                                <i class="fas fa-info-circle me-1" style="color: var(--gold-dark);"></i>
                                <strong>Tip de Asesoramiento:</strong> Mide el contorno de busto pasando la cinta métrica por la parte más prominente del pecho, sin apretar.
                            </div>
                        </div>

                        <!-- Bombachas -->
                        <div class="tab-pane fade" id="tab-bombachas" role="tabpanel">
                            <div class="table-responsive">
                                <table class="table table-bordered table-measure-guide text-center">
                                    <thead>
                                        <tr>
                                            <th>Talle</th>
                                            <th>Contorno de Cintura</th>
                                            <th>Contorno de Cadera</th>
                                            <th>Talle de Jean</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td><strong>1 / S</strong></td>
                                            <td>62 - 68 cm</td>
                                            <td>88 - 94 cm</td>
                                            <td>34 - 36</td>
                                        </tr>
                                        <tr>
                                            <td><strong>2 / M</strong></td>
                                            <td>69 - 75 cm</td>
                                            <td>95 - 101 cm</td>
                                            <td>38 - 40</td>
                                        </tr>
                                        <tr>
                                            <td><strong>3 / L</strong></td>
                                            <td>76 - 83 cm</td>
                                            <td>102 - 108 cm</td>
                                            <td>42 - 44</td>
                                        </tr>
                                        <tr>
                                            <td><strong>4 / XL</strong></td>
                                            <td>84 - 92 cm</td>
                                            <td>109 - 116 cm</td>
                                            <td>46 - 48</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>

                        <!-- Hombres -->
                        <div class="tab-pane fade" id="tab-hombres" role="tabpanel">
                            <div class="table-responsive">
                                <table class="table table-bordered table-measure-guide text-center">
                                    <thead>
                                        <tr>
                                            <th>Talle</th>
                                            <th>Cintura</th>
                                            <th>Equivalencia Jean</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td><strong>S</strong></td>
                                            <td>74 - 80 cm</td>
                                            <td>38 - 40</td>
                                        </tr>
                                        <tr>
                                            <td><strong>M</strong></td>
                                            <td>81 - 88 cm</td>
                                            <td>42 - 44</td>
                                        </tr>
                                        <tr>
                                            <td><strong>L</strong></td>
                                            <td>89 - 96 cm</td>
                                            <td>46 - 48</td>
                                        </tr>
                                        <tr>
                                            <td><strong>XL</strong></td>
                                            <td>97 - 105 cm</td>
                                            <td>50 - 52</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
`;

const TEMPLATE_MODAL_CENTRO_CONFIANZA = `
    <!-- Modal Centro de Confianza, Políticas y FAQ -->
    <div class="modal fade" id="modalCentroConfianza" tabindex="-1" aria-labelledby="modalCentroConfianzaLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered modal-lg">
            <div class="modal-content modal-luxury-content">
                <div class="modal-header modal-luxury-header">
                    <div>
                        <span class="section-eyebrow mb-1">Compromiso & Seguridad</span>
                        <h4 class="modal-luxury-title" id="modalCentroConfianzaLabel">Centro de Confianza & Políticas</h4>
                    </div>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
                </div>
                <div class="modal-body p-4">
                    <ul class="nav nav-tabs nav-tabs-luxury mb-4" id="confianzaTabs" role="tablist">
                        <li class="nav-item" role="presentation">
                            <button class="nav-link active" id="tab-higiene-btn" data-bs-toggle="tab" data-bs-target="#tab-higiene" type="button" role="tab">
                                <i class="fas fa-shield-halved me-1"></i> Política Sanitaria (Sin Cambio)
                            </button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="tab-cuidados-btn" data-bs-toggle="tab" data-bs-target="#tab-cuidados" type="button" role="tab">
                                <i class="fas fa-hand-sparkles me-1"></i> Cuidados del Encaje & Satén
                            </button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="tab-faq-btn" data-bs-toggle="tab" data-bs-target="#tab-faq" type="button" role="tab">
                                <i class="fas fa-question-circle me-1"></i> Preguntas Frecuentes (FAQ)
                            </button>
                        </li>
                    </ul>

                    <div class="tab-content" id="confianzaTabsContent">
                        <!-- Políticas de Higiene -->
                        <div class="tab-pane fade show active" id="tab-higiene" role="tabpanel">
                            <div class="p-2">
                                <h6 class="font-serif fw-bold text-dark fs-5 mb-2"><i class="fas fa-shield-halved text-secondary me-2"></i>Política Sanitaria: Prendas Sin Cambio</h6>
                                <p class="text-muted small mb-3">Por estrictas normas de higiene sanitaria y protección de la salud de nuestras clientas, las prendas de lencería y ropa interior son de uso estrictamente íntimo y personal, por lo que <strong>NO TIENEN CAMBIO NI DEVOLUCIÓN</strong> una vez entregadas.</p>

                                <div class="row g-3 mb-3">
                                    <div class="col-md-6">
                                        <div class="p-3 border rounded-1 bg-light h-100">
                                            <div class="text-danger small fw-bold text-uppercase mb-1"><i class="fas fa-ban me-1"></i> Sin Cambio ni Devolución</div>
                                            <p class="small text-muted mb-0">Conjuntos, bombachas, colaless, vedetinas, culottes, boxers, corpiños y bodies íntimos <strong>no admiten cambios ni devoluciones</strong> una vez entregados o despachados, por estricta bioseguridad e higiene sanitaria.</p>
                                        </div>
                                    </div>
                                    <div class="col-md-6">
                                        <div class="p-3 border rounded-1 bg-light h-100">
                                            <div class="text-primary small fw-bold text-uppercase mb-1"><i class="fas fa-comments me-1"></i> Asesoría Personalizada Previa</div>
                                            <p class="small text-muted mb-0">Para garantizar tu calce ideal y evitar errores, contás con <strong>asesoría personalizada por WhatsApp</strong> antes de realizar tu compra para resolver cualquier duda sobre talles, medidas y modelos.</p>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Cuidados de la Lencería -->
                        <div class="tab-pane fade" id="tab-cuidados" role="tabpanel">
                            <div class="p-2">
                                <h6 class="font-serif fw-bold text-dark fs-5 mb-2">Guía de Cuidado: Cómo Preservar Tus Prendas</h6>
                                <p class="text-muted small mb-3">Los encajes, puntillas y tejidos de satén requieren un trato suave para conservar su elasticidad, color y tersura por años:</p>
                                <ul class="list-unstyled small text-muted d-flex flex-column gap-2 mb-0">
                                    <li class="d-flex align-items-start gap-2">
                                        <i class="fas fa-tint text-primary mt-1"></i>
                                        <span><strong>Lavado a mano en agua fría:</strong> La temperatura ideal es menor a 30°C. El agua caliente debilita las fibras elastizadas y desdibuja el encaje.</span>
                                    </li>
                                    <li class="d-flex align-items-start gap-2">
                                        <i class="fas fa-pump-soap text-warning mt-1"></i>
                                        <span><strong>Jabón neutro o delicado:</strong> Emplea jabón líquido neutro para ropa fina o shampoo suave para cabello. Evita lavandina o blanqueadores corrosivos.</span>
                                    </li>
                                    <li class="d-flex align-items-start gap-2">
                                        <i class="fas fa-wind text-info mt-1"></i>
                                        <span><strong>Sin retorcer ni centrifugar:</strong> Escurre presionando delicadamente entre dos toallas secas. Secar en plano y siempre a la sombra.</span>
                                    </li>
                                    <li class="d-flex align-items-start gap-2">
                                        <i class="fas fa-fire-extinguisher text-danger mt-1"></i>
                                        <span><strong>Cuidado al planchar:</strong> No apliques calor directo sobre puntillas o encaje. Si es necesario en satén, hazlo con paño protector o vaporizador a distancia.</span>
                                    </li>
                                </ul>
                            </div>
                        </div>

                        <!-- Preguntas Frecuentes -->
                        <div class="tab-pane fade" id="tab-faq" role="tabpanel">
                            <div class="accordion accordion-flush" id="faqAccordion">
                                <div class="accordion-item">
                                    <h2 class="accordion-header">
                                        <button class="accordion-button collapsed fw-semibold small" type="button" data-bs-toggle="collapse" data-bs-target="#faq-1">
                                            ¿Cómo funciona la Venta Mayorista a partir de 3 prendas?
                                        </button>
                                    </h2>
                                    <div id="faq-1" class="accordion-collapse collapse" data-bs-parent="#faqAccordion">
                                        <div class="accordion-body small text-muted">
                                            Puedes combinar cualquier modelo, categoría y talle de la tienda. Al sumar 3 prendas o más a tu bolsa de compras, el sistema activa automáticamente la tarifa preferencial mayorista en cada artículo.
                                        </div>
                                    </div>
                                </div>
                                <div class="accordion-item">
                                    <h2 class="accordion-header">
                                        <button class="accordion-button collapsed fw-semibold small" type="button" data-bs-toggle="collapse" data-bs-target="#faq-2">
                                            ¿Cuáles son los medios de pago disponibles?
                                        </button>
                                    </h2>
                                    <div id="faq-2" class="accordion-collapse collapse" data-bs-parent="#faqAccordion">
                                        <div class="accordion-body small text-muted">
                                            Aceptamos transferencia bancaria directa (enviando comprobante), efectivo al recibir la moto cadetería en San Juan, y dinero en cuenta / tarjetas mediante Mercado Pago.
                                        </div>
                                    </div>
                                </div>
                                <div class="accordion-item">
                                    <h2 class="accordion-header">
                                        <button class="accordion-button collapsed fw-semibold small" type="button" data-bs-toggle="collapse" data-bs-target="#faq-3">
                                            ¿Cuáles son las opciones y tiempos de entrega?
                                        </button>
                                    </h2>
                                    <div id="faq-3" class="accordion-collapse collapse" data-bs-parent="#faqAccordion">
                                        <div class="accordion-body small text-muted">
                                            Ofrecemos <strong>Envío en Moto a Domicilio en San Juan</strong> en el día (costo a coordinar según zona exacta) y <strong>Envíos Nacionales</strong> por Correo prioritario a todo el país (demora estimada 2 a 4 días hábiles).
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
`;

window.inyectarComponentesCompartidos = function () {
    if (!document.body) return;
    if (!document.getElementById('cart-drawer')) {
        document.body.insertAdjacentHTML('beforeend', TEMPLATE_CART_DRAWER);
    }
    if (!document.getElementById('modalGuiaMedidas')) {
        document.body.insertAdjacentHTML('beforeend', TEMPLATE_MODAL_GUIA_MEDIDAS);
    }
    if (!document.getElementById('modalCentroConfianza')) {
        document.body.insertAdjacentHTML('beforeend', TEMPLATE_MODAL_CENTRO_CONFIANZA);
    }
};

if (document.body) {
    window.inyectarComponentesCompartidos();
} else {
    document.addEventListener('DOMContentLoaded', window.inyectarComponentesCompartidos);
}

// --- Control de Tema Hermético (Light / Dark) ---
function sincronizarBotonTemaPublico() {
    const temaActual = document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
    const btn = document.getElementById('btn-theme-toggle');
    if (!btn) return;
    const icono = btn.querySelector('i');
    const esOscuro = temaActual === 'dark';
    btn.setAttribute('aria-pressed', esOscuro ? 'true' : 'false');
    btn.setAttribute('title', esOscuro ? 'Cambiar a tema claro' : 'Cambiar a tema oscuro');
    if (icono) {
        icono.className = esOscuro ? 'fas fa-sun' : 'fas fa-moon';
    }
}

window.alternarTemaBoutique = function () {
    const actual = document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
    const siguiente = actual === 'dark' ? 'light' : 'dark';
    document.documentElement.setAttribute('data-theme', siguiente);
    try {
        localStorage.setItem('ba_theme', siguiente);
    } catch (_) {}
    sincronizarBotonTemaPublico();
};

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', sincronizarBotonTemaPublico);
} else {
    sincronizarBotonTemaPublico();
}


