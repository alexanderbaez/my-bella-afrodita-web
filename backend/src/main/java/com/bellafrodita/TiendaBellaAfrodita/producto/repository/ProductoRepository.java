package com.bellafrodita.TiendaBellaAfrodita.producto.repository;

import com.bellafrodita.TiendaBellaAfrodita.producto.model.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByCategoriaIgnoreCase(String categoria);

    List<Producto> findBySeccionIgnoreCase(String seccion);

    List<Producto> findBySeccionIgnoreCaseAndCategoriaIgnoreCase(String seccion, String categoria);

    List<Producto> findByDestacadoInicioTrue();

    List<Producto> findBySeccionIgnoreCaseAndDestacadoInicioTrue(String seccion);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :id")
    Optional<Producto> findByIdForUpdate(@Param("id") Long id);
}
