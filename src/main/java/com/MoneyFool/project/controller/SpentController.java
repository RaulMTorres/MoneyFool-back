package com.MoneyFool.project.controller;

import com.MoneyFool.project.dto.spent_dtos.SpentRequestDTO;
import com.MoneyFool.project.dto.spent_dtos.SpentResponseDTO;
import com.MoneyFool.project.mappers.SpentMapper;
import com.MoneyFool.project.model.Spent;
import com.MoneyFool.project.service.SpentService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/spent")
public class SpentController {

    private final SpentService service;

    public SpentController(SpentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SpentResponseDTO> create(@Valid @RequestBody SpentRequestDTO dto) {
        Spent created = service.create(dto);
        return ResponseEntity.status(201).body(SpentMapper.toResponse(created));
    }

    @GetMapping
    public ResponseEntity<List<SpentResponseDTO>> getAll() {
        List<SpentResponseDTO> dtos = service.getAll().stream()
                .map(SpentMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/paged")
    public ResponseEntity<Page<SpentResponseDTO>> getPagedSpent(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta) {

        Page<Spent> spentPage = service.getSpentPaged(page, size, fechaDesde, fechaHasta);

        Page<SpentResponseDTO> dtoPage = spentPage.map(SpentMapper::toResponse);

        return ResponseEntity.ok(dtoPage);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SpentResponseDTO> getById(@PathVariable Long id) {
        Spent spent = service.getById(id);
        return ResponseEntity.ok(SpentMapper.toResponse(spent));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SpentResponseDTO> update(@PathVariable Long id, @Valid @RequestBody SpentRequestDTO dto) {
        Spent updated = service.update(id, dto);
        return ResponseEntity.ok(SpentMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/delete-multiple")
    public ResponseEntity<Void> deleteMultiple(@RequestBody List<Long> ids) {
        service.deleteMultiple(ids);
        return ResponseEntity.noContent().build();
    }
}