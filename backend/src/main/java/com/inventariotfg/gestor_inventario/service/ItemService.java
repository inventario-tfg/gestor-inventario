package com.inventariotfg.gestor_inventario.service;

import com.inventariotfg.gestor_inventario.dto.request.ItemRequestDTO;
import com.inventariotfg.gestor_inventario.dto.response.FamiliaResponseDTO;
import com.inventariotfg.gestor_inventario.dto.response.ItemResponseDTO;
import com.inventariotfg.gestor_inventario.dto.response.UbicacionResponseDTO;
import com.inventariotfg.gestor_inventario.exception.BadRequestException;
import com.inventariotfg.gestor_inventario.exception.NotFoundException;
import com.inventariotfg.gestor_inventario.model.Familia;
import com.inventariotfg.gestor_inventario.model.Item;
import com.inventariotfg.gestor_inventario.model.TipoItem;
import com.inventariotfg.gestor_inventario.model.Ubicacion;
import com.inventariotfg.gestor_inventario.repository.FamiliaRepository;
import com.inventariotfg.gestor_inventario.repository.ItemRepository;
import com.inventariotfg.gestor_inventario.repository.UbicacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemService {
    private final ItemRepository itemRepository;
    private final FamiliaRepository familiaRepository;
    private final UbicacionRepository ubicacionRepository;

    @Transactional(readOnly = true)
    public List<ItemResponseDTO> listarItems(String nombre, Integer familiaId){
        return itemRepository.findByFilter(nombre, familiaId)
            .stream()
            .map(this::toResponseDTO)
            .toList();
    }

    @Transactional(readOnly = true)
    public ItemResponseDTO getItemById(Integer id){
        Item item = itemRepository.findById(id)
                        .orElseThrow(() -> new NotFoundException("No existe el ítem con id : " + id));
        return toResponseDTO(item);
    }

    @Transactional
    public ItemResponseDTO createItem(ItemRequestDTO request){
        validarStockSegunTipo(request.tipo(), request.stock());

        Familia familia = familiaRepository.findById(request.familiaId())
            .orElseThrow(() -> new BadRequestException("No existe la familia con id : " + request.familiaId()));

        Ubicacion ubicacion = null;
        if(request.ubicacionId() != null){
            ubicacion = ubicacionRepository.findById(request.ubicacionId())
                .orElseThrow(() -> new BadRequestException("No existe la ubicacion con id : " + request.ubicacionId()));
        }

        Item item = Item.builder()
            .nombre(request.nombre())
            .descripcion(request.descripcion() == null ? null : request.descripcion())
            .tipo(request.tipo())
            .familia(familia)
            .ubicacion(ubicacion)
            .stock(request.stock())
            .stockMinimo(request.stockMinimo() == null ? 0 : request.stockMinimo())
            .build();
        Item savedItem = itemRepository.save(item);
        return toResponseDTO(savedItem);
    }

    @Transactional
    public ItemResponseDTO updateItem(Integer id, ItemRequestDTO request){
        Item item = itemRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("No existe el ítem con id : " + id));

        validarStockSegunTipo(request.tipo(), request.stock());

        Familia familia = familiaRepository.findById(request.familiaId())
            .orElseThrow(() -> new BadRequestException("No existe la familia con id : " + request.familiaId()));

        Ubicacion ubicacion = null;
        if(request.ubicacionId() != null){
            ubicacion = ubicacionRepository.findById(request.ubicacionId())
                .orElseThrow(() -> new BadRequestException("No existe la ubicacion con id : " + request.ubicacionId()));
        }

        item.actualizar(
            request.nombre(),
            request.descripcion() == null ? null : request.descripcion(),
            request.tipo(),
            familia,
            ubicacion,
            request.stock(),
            request.stockMinimo()
        );

        return toResponseDTO(item);
    }

    @Transactional
    public void deleteItem(Integer id){
        Item item = itemRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("No existe el ítem con id : " + id));

        itemRepository.delete(item);
    }

    private void validarStockSegunTipo(TipoItem tipo, Integer stock){
        if (tipo == TipoItem.CONSUMIBLE && stock == null) {
            throw new BadRequestException("Un ítem de tipo CONSUMIBLE debe tener stock inicial");
        }
        if (tipo == TipoItem.HERRAMIENTA && stock != null) {
            throw new BadRequestException("Un ítem de tipo HERRAMIENTA debe ser stock null");
        }
    }

    private ItemResponseDTO toResponseDTO(Item item){
        FamiliaResponseDTO familiaDTO = FamiliaResponseDTO.builder()
            .id(item.getFamilia().getId())
            .nombre(item.getFamilia().getNombre())
            .build();

        UbicacionResponseDTO ubicacionDTO = (item.getUbicacion() == null) ? null : UbicacionResponseDTO.builder()
                                                                                                    .id(item.getUbicacion().getId())
                                                                                                    .nombre(item.getUbicacion().getNombre())
                                                                                                    .build();

        // Hasta que tengamos la tabla herramienta, HERRAMIENTA devuelve 0
        Integer unidadesTotales = (item.getTipo() == TipoItem.HERRAMIENTA) ? 0 : null;
        Integer unidadesDisponibles = (item.getTipo() == TipoItem.HERRAMIENTA) ? 0 : null;

        return ItemResponseDTO.builder()
            .id(item.getId())
            .nombre(item.getNombre())
            .descripcion(item.getDescripcion())
            .tipo(item.getTipo())
            .stock(item.getStock())
            .stockMinimo(item.getStockMinimo())
            .unidadesTotales(unidadesTotales)
            .unidadesDisponibles(unidadesDisponibles)
            .familia(familiaDTO)
            .ubicacion(ubicacionDTO)
            .build();
    }
}
