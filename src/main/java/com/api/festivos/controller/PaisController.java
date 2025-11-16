package com.api.festivos.controller;

import com.api.festivos.domain.Pais;
import com.api.festivos.service.PaisService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/paises")
@CrossOrigin(origins = {"http://localhost:4200"})
public class PaisController {
    private final PaisService service;

    public PaisController(PaisService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Pais> crear(@Valid @RequestBody Pais pais) {
        Pais creado = service.crear(pais);
        return ResponseEntity.created(URI.create("/api/paises/" + creado.getId())).body(creado);
    }

    @GetMapping
    public List<Pais> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ResponseEntity<Pais> obtener(@PathVariable Long id) {
        return service.obtenerPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pais> actualizar(@PathVariable Long id, @Valid @RequestBody Pais pais) {
        return ResponseEntity.ok(service.actualizar(id, pais));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
