package com.bellafrodita.TiendaBellaAfrodita.producto.model;

import com.bellafrodita.TiendaBellaAfrodita.producto.dto.ProductoVarianteDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    public static final String SECCION_LENCERIA = "LENCERIA";
    public static final String SECCION_NATURA = "NATURA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @NotBlank(message = "La categoría es obligatoria")
    @Column(nullable = false)
    private String categoria;

    @NotNull(message = "El precio minorista es obligatorio")
    @Positive(message = "El precio minorista debe ser mayor a cero")
    @Column(name = "precio_minorista", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioMinorista;

    @Positive(message = "El precio mayorista debe ser mayor a cero")
    @Column(name = "precio_mayorista", precision = 12, scale = 2)
    private BigDecimal precioMayorista;

    @Column(nullable = false)
    @Builder.Default
    private Boolean stock = true;

    @Column(name = "destacado_inicio", nullable = false)
    @Builder.Default
    private boolean destacadoInicio = false;

    private String etiqueta;

    @Column(name = "seccion", nullable = false, length = 20)
    @Builder.Default
    private String seccion = SECCION_LENCERIA;

    @Min(value = 0, message = "El descuento no puede ser menor a 0%")
    @Max(value = 90, message = "El descuento no puede superar el 90%")
    @Column(name = "descuento_porcentaje", nullable = false)
    @Builder.Default
    private Integer descuentoPorcentaje = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "imagenes", columnDefinition = "json")
    @Builder.Default
    private List<String> imagenes = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "variantes", columnDefinition = "json")
    @Builder.Default
    private List<ProductoVarianteDto> variantes = new ArrayList<>();

    @PrePersist
    @PreUpdate
    public void normalizarCamposSeccion() {
        if (this.seccion == null || !SECCION_NATURA.equalsIgnoreCase(this.seccion.trim())) {
            this.seccion = SECCION_LENCERIA;
        } else {
            this.seccion = SECCION_NATURA;
        }
        if (this.descuentoPorcentaje == null || this.descuentoPorcentaje < 0) {
            this.descuentoPorcentaje = 0;
        } else if (this.descuentoPorcentaje > 90) {
            this.descuentoPorcentaje = 90;
        }
        if (SECCION_NATURA.equals(this.seccion)) {
            this.precioMayorista = null;
        }
    }

    public boolean esNatura() {
        return SECCION_NATURA.equalsIgnoreCase(this.seccion);
    }

    @JsonProperty(value = "precioFinal", access = JsonProperty.Access.READ_ONLY)
    public BigDecimal calcularPrecioFinal() {
        BigDecimal base = this.precioMinorista != null ? this.precioMinorista : BigDecimal.ZERO;
        int desc = (esNatura() && this.descuentoPorcentaje != null && this.descuentoPorcentaje > 0)
                ? Math.min(90, this.descuentoPorcentaje)
                : 0;
        if (desc <= 0) {
            return base.setScale(2, RoundingMode.HALF_UP);
        }
        return base.multiply(BigDecimal.valueOf(100 - desc))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public boolean tieneStockGeneral() {
        if (variantes == null || variantes.isEmpty()) {
            return Boolean.TRUE.equals(this.stock);
        }
        return variantes.stream().mapToInt(v -> v.getStock() != null ? v.getStock() : 0).sum() > 0;
    }

    @JsonProperty(value = "stockTotal", access = JsonProperty.Access.READ_ONLY)
    public Integer getStockTotal() {
        if (variantes == null || variantes.isEmpty()) {
            return Boolean.TRUE.equals(this.stock) ? 1 : 0;
        }
        return variantes.stream().mapToInt(v -> v.getStock() != null ? v.getStock() : 0).sum();
    }

    @JsonProperty(value = "talles", access = JsonProperty.Access.READ_ONLY)
    public List<String> getTalles() {
        if (variantes == null || variantes.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(variantes.stream()
                .map(ProductoVarianteDto::getTalle)
                .filter(t -> t != null && !t.isBlank())
                .distinct()
                .toList());
    }

    public void addVariante(ProductoVarianteDto variante) {
        if (this.variantes == null) {
            this.variantes = new ArrayList<>();
        }
        if (variante != null) {
            if (variante.getSku() == null || variante.getSku().isBlank()) {
                String idStr = this.id != null ? String.valueOf(this.id) : "PRD";
                String talleNorm = variante.getTalle() != null ? variante.getTalle().trim().toUpperCase().replaceAll("\\s+", "") : "U";
                variante.setSku(idStr + "-" + talleNorm);
            }
            this.variantes.add(variante);
        }
    }
}
