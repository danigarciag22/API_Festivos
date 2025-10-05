package com.api.festivos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.festivos.domain.TipoFestivo;
import com.api.festivos.service.TipoFestivoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tipos-festivo")
public class TipoFestivoController {
    private final TipoFestivoService service;

    public TipoFestivoController(TipoFestivoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TipoFestivo> crear(@Valid @RequestBody TipoFestivo tipo) {
        TipoFestivo creado = service.crear(tipo);
        return ResponseEntity.created(URI.create("/api/tipos-festivo/" + creado.getId())).body(creado);
    }

    @GetMapping
    public List<TipoFestivo> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ResponseEntity<TipoFestivo> obtener(@PathVariable Long id) {
        return service.obtenerPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoFestivo> actualizar(@PathVariable Long id, @Valid @RequestBody TipoFestivo tipo) {
        return ResponseEntity.ok(service.actualizar(id, tipo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
