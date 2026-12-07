package com.inventariotfg.gestor_inventario.repository;

import com.inventariotfg.gestor_inventario.model.Item;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Integer> {

    /**
     * Lista los ítems filtrando por nombre y por familia. Los dos filtros son opcionales:
     * si se pasa null, ese filtro no se aplica.
     * <ul>
     *   <li>nombre: "contiene", sin distinguir mayúsculas ("torn" encuentra "Tornillos M6").</li>
     *   <li>familiaId: solo los ítems de esa familia.</li>
     * </ul>
     * Carga la familia y la ubicación en la misma consulta para el listado.
     */
    @EntityGraph(attributePaths = {"familia", "ubicacion"})
    @Query("""
            select i from Item i
            where (:nombre is null or lower(i.nombre) like lower(concat('%', :nombre, '%')))
              and (:familiaId is null or i.familia.id = :familiaId)
            order by i.nombre
            """)
    List<Item> buscar(@Param("nombre") String nombre, @Param("familiaId") Integer familiaId);

    /** Indica si una familia tiene ítems. Se usará para impedir borrarla (error 409). */
    boolean existsByFamiliaId(Integer familiaId);
}
