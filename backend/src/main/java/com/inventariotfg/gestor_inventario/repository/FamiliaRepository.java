package com.inventariotfg.gestor_inventario.repository;

import com.inventariotfg.gestor_inventario.model.Familia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FamiliaRepository extends JpaRepository<Familia, Integer> {

    /** Todas las familias ordenadas por nombre (para listados y desplegables). */
    List<Familia> findAllByOrderByNombreAsc();

    /** Busca por nombre sin distinguir mayúsculas. Servirá para impedir nombres repetidos. */
    Optional<Familia> findByNombreIgnoreCase(String nombre);
}
