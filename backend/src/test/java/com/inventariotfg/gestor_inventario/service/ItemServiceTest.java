package com.inventariotfg.gestor_inventario.service;


import com.inventariotfg.gestor_inventario.dto.request.ItemRequestDTO;
import com.inventariotfg.gestor_inventario.dto.response.ItemResponseDTO;
import com.inventariotfg.gestor_inventario.exception.BadRequestException;
import com.inventariotfg.gestor_inventario.exception.NotFoundException;
import com.inventariotfg.gestor_inventario.model.Familia;
import com.inventariotfg.gestor_inventario.model.Item;
import com.inventariotfg.gestor_inventario.model.TipoItem;
import com.inventariotfg.gestor_inventario.model.Ubicacion;
import com.inventariotfg.gestor_inventario.repository.FamiliaRepository;
import com.inventariotfg.gestor_inventario.repository.ItemRepository;
import com.inventariotfg.gestor_inventario.repository.UbicacionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private FamiliaRepository familiaRepository;
    @Mock
    private UbicacionRepository ubicacionRepository;
    @InjectMocks
    private ItemService itemService;

    private Familia familiaFijaciones;
    private Familia familiaHerramientas;
    private Ubicacion ubicacionAlmacenA;
    private Item consumibleTornillos;
    private Item herramientaTaladro;

    @BeforeEach
    void setUp() {
        familiaFijaciones = new Familia(1, "Fijaciones", "Tornillos y tacos");
        familiaHerramientas = new Familia(4, "Herramientas eléctricas", "Taladros y sierras");
        ubicacionAlmacenA = new Ubicacion(1, "Almacén A - Estante 1", "Material pequeño");

        consumibleTornillos = Item.builder()
            .id(1)
            .nombre("Tornillos M6")
            .descripcion("Caja de 100 unidades")
            .tipo(TipoItem.CONSUMIBLE)
            .familia(familiaFijaciones)
            .ubicacion(ubicacionAlmacenA)
            .stock(50)
            .stockMinimo(20)
            .build();

        herramientaTaladro = Item.builder()
            .id(9)
            .nombre("Taladro percutor")
            .descripcion("Taladro 18V")
            .tipo(TipoItem.HERRAMIENTA)
            .familia(familiaHerramientas)
            .ubicacion(null)
            .stock(null)
            .stockMinimo(0)
            .build();
    }

    // ==================== listarItems() ====================

    @Test
    void whenListarItems_shouldDevuelveLista() {
        when(itemRepository.findByFilter(null, null))
            .thenReturn(List.of(consumibleTornillos, herramientaTaladro));

        List<ItemResponseDTO> resultado = itemService.listarItems(null, null);

        assertThat(resultado).hasSize(2);

        ItemResponseDTO dtoConsumible = resultado.get(0);
        assertThat(dtoConsumible.nombre()).isEqualTo("Tornillos M6");
        assertThat(dtoConsumible.stock()).isEqualTo(50);
        assertThat(dtoConsumible.unidadesTotales()).isNull();
        assertThat(dtoConsumible.unidadesDisponibles()).isNull();
        assertThat(dtoConsumible.familia().nombre()).isEqualTo("Fijaciones");
        assertThat(dtoConsumible.ubicacion().nombre()).isEqualTo("Almacén A - Estante 1");

        ItemResponseDTO dtoHerramienta = resultado.get(1);
        assertThat(dtoHerramienta.nombre()).isEqualTo("Taladro percutor");
        assertThat(dtoHerramienta.stock()).isNull();
        assertThat(dtoHerramienta.unidadesTotales()).isZero();
        assertThat(dtoHerramienta.unidadesDisponibles()).isZero();
        assertThat(dtoHerramienta.ubicacion()).isNull();
    }

    // ==================== getItemById ====================

    @Test
    void whenGetItemById_shouldDevuelveDTO() {
        when(itemRepository.findById(1)).thenReturn(Optional.of(consumibleTornillos));

        ItemResponseDTO resultado = itemService.getItemById(1);

        assertThat(resultado.id()).isEqualTo(1);
        assertThat(resultado.nombre()).isEqualTo("Tornillos M6");
    }

    @Test
    void whenGetItemById_shouldThrowNotFoundException() {
        when(itemRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.getItemById(999))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("999");
    }

    // ==================== createItem ====================

    @Test
    void whenCreateItem_shouldDevuelveDTO() {
        ItemRequestDTO request = new ItemRequestDTO(
            "Tornillos M6",
            "Caja de 100 unidades",
            TipoItem.CONSUMIBLE,
            1,
            1,
            50,
            20
        );

        when(familiaRepository.findById(1)).thenReturn(Optional.of(familiaFijaciones));
        when(ubicacionRepository.findById(1)).thenReturn(Optional.of(ubicacionAlmacenA));
        when(itemRepository.save(any(Item.class))).thenReturn(consumibleTornillos);

        ItemResponseDTO resultado = itemService.createItem(request);

        assertThat(resultado.id()).isEqualTo(1);
        assertThat(resultado.nombre()).isEqualTo("Tornillos M6");
        assertThat(resultado.stock()).isEqualTo(50);
        verify(itemRepository).save(any(Item.class));
    }

    @Test
    void whenCreateItem_familiaNoExiste_shouldThrowBadRequestException() {
        ItemRequestDTO request = new ItemRequestDTO(
            "Tornillos M6",
            null,
            TipoItem.CONSUMIBLE,
            99,
            null,
            10,
            0
        );

        when(familiaRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.createItem(request))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("familia");

        verify(itemRepository, never()).save(any());
    }

    // ==================== updateItem ====================

    @Test
    void whenUdateItem_shouldActualizaYDevuelveDTO() {
        ItemRequestDTO request = new ItemRequestDTO(
            "Tornillos M6 reforzados",
            "Nueva descripción",
            TipoItem.CONSUMIBLE,
            1,
            null,
            75,
            15
        );

        when(itemRepository.findById(1)).thenReturn(Optional.of(consumibleTornillos));
        when(familiaRepository.findById(1)).thenReturn(Optional.of(familiaFijaciones));

        ItemResponseDTO resultado = itemService.updateItem(1, request);

        assertThat(resultado.nombre()).isEqualTo("Tornillos M6 reforzados");
        assertThat(resultado.stock()).isEqualTo(75);
        assertThat(resultado.stockMinimo()).isEqualTo(15);
        assertThat(resultado.ubicacion()).isNull();
    }

    @Test
    void whenUpdateItem_noExistente_shouldThrowNotFoundException() {
        ItemRequestDTO request = new ItemRequestDTO(
            "Tornillos",
            null,
            TipoItem.CONSUMIBLE,
            1,
            null,
            10,
            0
        );

        when(itemRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.updateItem(999, request))
            .isInstanceOf(NotFoundException.class);
    }

    // ==================== deleteItem ====================

    @Test
    void whenDeleteItem_shouldEliminaElItem() {
        when(itemRepository.findById(1)).thenReturn(Optional.of(consumibleTornillos));

        itemService.deleteItem(1);

        verify(itemRepository).delete(consumibleTornillos);
    }

    @Test
    void whenDeleteItem_noExistente_shouldThrowNotFoundException() {
        when(itemRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.deleteItem(999))
            .isInstanceOf(NotFoundException.class);

        verify(itemRepository, never()).delete(any());
    }
}
