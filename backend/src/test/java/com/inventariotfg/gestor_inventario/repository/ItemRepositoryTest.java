package com.inventariotfg.gestor_inventario.repository;

import com.inventariotfg.gestor_inventario.model.Familia;
import com.inventariotfg.gestor_inventario.model.Item;
import com.inventariotfg.gestor_inventario.model.TipoItem;
import com.inventariotfg.gestor_inventario.model.Ubicacion;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas de las entidades y los repositorios contra el MySQL de Docker.
 * Requiere la base de datos levantada (docker compose up -d). Con el perfil dev,
 * Flyway carga los datos de prueba al arrancar.
 * Cada prueba se deshace al terminar (@Transactional).
 */
@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class ItemRepositoryTest {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private FamiliaRepository familiaRepository;

    @Autowired
    private UbicacionRepository ubicacionRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void guardaYRecuperaUnItemConSuFamiliaYUbicacion() {
        Familia familia = familiaRepository.save(new Familia("Familia de prueba", null));
        Ubicacion ubicacion = ubicacionRepository.save(new Ubicacion("Ubicación de prueba", null));

        Item item = new Item();
        item.setNombre("Bridas de nailon");
        item.setTipo(TipoItem.CONSUMIBLE);
        item.setFamilia(familia);
        item.setUbicacion(ubicacion);
        item.setStock(100);
        item.setStockMinimo(20);
        Integer id = itemRepository.save(item).getId();

        // Forzar que se escriba en MySQL y vaciar la caché, para leer de verdad de la base de datos
        entityManager.flush();
        entityManager.clear();

        Item leido = itemRepository.findById(id).orElseThrow();
        assertThat(leido.getNombre()).isEqualTo("Bridas de nailon");
        assertThat(leido.getTipo()).isEqualTo(TipoItem.CONSUMIBLE);
        assertThat(leido.getStock()).isEqualTo(100);
        assertThat(leido.getFamilia().getNombre()).isEqualTo("Familia de prueba");
        assertThat(leido.getUbicacion().getNombre()).isEqualTo("Ubicación de prueba");
    }

    @Test
    void guardaUnaHerramientaSinStockNiUbicacion() {
        Familia familia = familiaRepository.findByNombreIgnoreCase("Herramientas manuales").orElseThrow();

        Item herramienta = new Item();
        herramienta.setNombre("Martillo de carpintero");
        herramienta.setTipo(TipoItem.HERRAMIENTA);
        herramienta.setFamilia(familia);
        Integer id = itemRepository.saveAndFlush(herramienta).getId();
        entityManager.clear();

        Item leido = itemRepository.findById(id).orElseThrow();
        assertThat(leido.getStock()).isNull();
        assertThat(leido.getUbicacion()).isNull();
        assertThat(leido.getStockMinimo()).isZero();
    }

    @Test
    void buscaPorNombreSinDistinguirMayusculas() {
        List<Item> resultado = itemRepository.buscar("TORNILLOS", null);

        assertThat(resultado).extracting(Item::getNombre).contains("Tornillos M6");
    }

    @Test
    void buscaPorFamilia() {
        Familia fijaciones = familiaRepository.findByNombreIgnoreCase("Fijaciones").orElseThrow();

        List<Item> resultado = itemRepository.buscar(null, fijaciones.getId());

        assertThat(resultado).isNotEmpty();
        assertThat(resultado).allSatisfy(i ->
                assertThat(i.getFamilia().getNombre()).isEqualTo("Fijaciones"));
    }

    @Test
    void sinFiltrosDevuelveTodosLosItems() {
        assertThat(itemRepository.buscar(null, null)).hasSize((int) itemRepository.count());
    }

    @Test
    void sabeSiUnaFamiliaTieneItems() {
        Familia fijaciones = familiaRepository.findByNombreIgnoreCase("Fijaciones").orElseThrow();
        Familia vacia = familiaRepository.save(new Familia("Familia vacía", null));

        assertThat(itemRepository.existsByFamiliaId(fijaciones.getId())).isTrue();
        assertThat(itemRepository.existsByFamiliaId(vacia.getId())).isFalse();
    }

    @Test
    void laBaseDeDatosRechazaUnConsumibleSinStock() {
        Familia familia = familiaRepository.findByNombreIgnoreCase("Fijaciones").orElseThrow();

        Item item = new Item();
        item.setNombre("Consumible sin stock");
        item.setTipo(TipoItem.CONSUMIBLE);
        item.setFamilia(familia);
        // stock sin asignar (null): viola la restricción chk_stock_tipo

        assertThatThrownBy(() -> itemRepository.saveAndFlush(item))
                .isInstanceOf(DataAccessException.class);
    }
}
