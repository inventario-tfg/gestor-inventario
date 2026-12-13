package com.inventariotfg.gestor_inventario.controller;

import com.inventariotfg.gestor_inventario.dto.request.ItemRequestDTO;
import com.inventariotfg.gestor_inventario.dto.response.ItemResponseDTO;
import com.inventariotfg.gestor_inventario.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping
    public ResponseEntity<List<ItemResponseDTO>> listarItems(
        @RequestParam(required = false) String nombre,
        @RequestParam(required = false) Integer familiaId
    ) {
        return ResponseEntity.ok(itemService.listarItems(nombre, familiaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponseDTO> getItemById(@PathVariable Integer id) {
        return ResponseEntity.ok(itemService.getItemById(id));
    }

    @PostMapping
    public ResponseEntity createItem(@Valid @RequestBody ItemRequestDTO request) {
        ItemResponseDTO createdItem = itemService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemResponseDTO> updateItem(
        @PathVariable Integer id,
        @Valid @RequestBody ItemRequestDTO request
    ) {
        return ResponseEntity.ok(itemService.updateItem(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Integer id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
