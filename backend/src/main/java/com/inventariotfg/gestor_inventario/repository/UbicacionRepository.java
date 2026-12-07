package com.inventariotfg.gestor_inventario.repository;

import com.inventariotfg.gestor_inventario.model.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Integer> {

    /** Todas las ubicaciones ordenadas por nombre (para el desplegable del formulario). */
    List<Ubicacion> findAllByOrderByNombreAsc();
}
