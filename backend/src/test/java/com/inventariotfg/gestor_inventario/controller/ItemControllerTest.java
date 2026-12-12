package com.inventariotfg.gestor_inventario.controller;


import com.inventariotfg.gestor_inventario.dto.request.ItemRequestDTO;
import com.inventariotfg.gestor_inventario.dto.response.FamiliaResponseDTO;
import com.inventariotfg.gestor_inventario.dto.response.ItemResponseDTO;
import com.inventariotfg.gestor_inventario.dto.response.UbicacionResponseDTO;
import com.inventariotfg.gestor_inventario.exception.BadRequestException;
import com.inventariotfg.gestor_inventario.exception.ConflictException;
import com.inventariotfg.gestor_inventario.exception.GlobalExceptionHandler;
import com.inventariotfg.gestor_inventario.exception.NotFoundException;
import com.inventariotfg.gestor_inventario.model.TipoItem;
import com.inventariotfg.gestor_inventario.service.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
@Import(GlobalExceptionHandler.class)
class ItemControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ItemService itemService;
    private ItemResponseDTO tornillosResponse;
    private ItemResponseDTO taladroResponse;

    @BeforeEach
    void setUp() {
        tornillosResponse = new ItemResponseDTO(
            1,
            "Tornillos M6",
            "Caja de 100 unidades",
            TipoItem.CONSUMIBLE,
            50,
            20,
            null,
            null,
            new FamiliaResponseDTO(1, "Fijaciones"),
            new UbicacionResponseDTO(1, "Almacén A - Estante 1")
        );

        taladroResponse = new ItemResponseDTO(
            2,
            "Taladro percutor",
            "Taladro inalámbrico 18V",
            TipoItem.HERRAMIENTA,
            null,
            0,
            3,
            2,
            new FamiliaResponseDTO(4, "Herramientas eléctricas"),
            new UbicacionResponseDTO(3, "Almacén B")
        );
    }

    // GET /api/items

    @Test
    void whenListarItems_sinFiltros_shouldDevuelve200YLista() throws Exception {
        when(itemService.listarItems(null, null))
            .thenReturn(List.of(tornillosResponse, taladroResponse));

        mockMvc.perform(get("/api/items"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].nombre").value("Tornillos M6"))
            .andExpect(jsonPath("$[0].unidadesTotales").doesNotExist())
            .andExpect(jsonPath("$[1].nombre").value("Taladro percutor"))
            .andExpect(jsonPath("$[1].unidadesTotales").value(3));
    }

    @Test
    void whenListarItems_conFiltros_familiaId_shouldDevuelve200YLista() throws Exception {
        when(itemService.listarItems("tornillos", 1))
            .thenReturn(List.of(tornillosResponse));

        mockMvc.perform(get("/api/items")
                .param("nombre", "tornillos")
                .param("familiaId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].familia.nombre").value("Fijaciones"));

        verify(itemService).listarItems("tornillos", 1);
    }

    @Test
    void whenListarItems_familiaIdInvalido_shoulddevuelve400() throws Exception {
        mockMvc.perform(get("/api/items").param("familiaId", "abc"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(itemService);
    }

    // GET /api/items/{id}

    @Test
    void whenGetItemById_shouldDevuelve200() throws Exception {
        when(itemService.getItemById(1)).thenReturn(tornillosResponse);

        mockMvc.perform(get("/api/items/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.nombre").value("Tornillos M6"))
            .andExpect(jsonPath("$.stock").value(50));
    }

    @Test
    void whenGetItemById_noExistente_shouldDevuelve404() throws Exception {
        when(itemService.getItemById(999))
            .thenThrow(new NotFoundException("No existe el ítem con id 999"));

        mockMvc.perform(get("/api/items/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.mensaje").value("No existe el ítem con id 999"));
    }

    // POST /api/items

    @Test
    void whenCreateItem_shouldDevuelve201() throws Exception {
        ItemRequestDTO request = new ItemRequestDTO(
            "Tornillos M6",
            "Caja de 100 unidades",
            TipoItem.CONSUMIBLE,
            1,
            1,
            50,
            20
        );

        when(itemService.createItem(any(ItemRequestDTO.class))).thenReturn(tornillosResponse);

        mockMvc.perform(post("/api/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.nombre").value("Tornillos M6"));
    }

    @Test
    void whenCreateItem_invalida_shouldDevuelve400() throws Exception {
        ItemRequestDTO request = new ItemRequestDTO(
            "Consumible sin stock",
            null,
            TipoItem.CONSUMIBLE,
            1,
            null,
            null,
            0
        );

        when(itemService.createItem(any(ItemRequestDTO.class)))
            .thenThrow(new BadRequestException("Un ítem de tipo CONSUMIBLE debe tener stock inicial"));

        mockMvc.perform(post("/api/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.mensaje").value("Un ítem de tipo CONSUMIBLE debe tener stock inicial"));
    }

    // PUT /api/items/{id}

    @Test
    void whenUpdateItem_shouldDevuelve200() throws Exception {
        ItemRequestDTO request = new ItemRequestDTO(
            "Tornillos M6",
            "Caja de 100 unidades",
            TipoItem.CONSUMIBLE,
            1,
            1,
            50,
            20
        );

        when(itemService.updateItem(eq(1), any(ItemRequestDTO.class))).thenReturn(tornillosResponse);

        mockMvc.perform(put("/api/items/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void whenUpdateItem_noExistente_shouldDevuelve404() throws Exception {
        ItemRequestDTO request = new ItemRequestDTO(
            "Tornillos M6",
            null,
            TipoItem.CONSUMIBLE,
            1,
            null,
            10,
            0
        );

        when(itemService.updateItem(eq(999), any(ItemRequestDTO.class)))
            .thenThrow(new NotFoundException("No existe el ítem con id 999"));

        mockMvc.perform(put("/api/items/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    // DELETE /api/items/{id}

    @Test
    void whenDeleteItem_shouldDevuelve204() throws Exception {
        doNothing().when(itemService).deleteItem(1);

        mockMvc.perform(delete("/api/items/1"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        verify(itemService).deleteItem(1);
    }

    @Test
    void whenDeleteItem_noExistente_shouldDevuelve404() throws Exception {
        doThrow(new NotFoundException("No existe el ítem con id 999"))
            .when(itemService).deleteItem(999);

        mockMvc.perform(delete("/api/items/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void whenDeleteItem_shouldDevuelve409() throws Exception {
        doThrow(new ConflictException("No se puede borrar la herramienta porque tiene unidades asociadas"))
            .when(itemService).deleteItem(7);

        mockMvc.perform(delete("/api/items/7"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.mensaje").value("No se puede borrar la herramienta porque tiene unidades asociadas"));
    }
}
