package com.api.festivos.controller;

import com.api.festivos.domain.Festivo;
import com.api.festivos.service.FestivoService;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/festivos")
@CrossOrigin(origins = {"http://localhost:4200"})
public class FestivoController {
    private final FestivoService festivoService;

    public FestivoController(FestivoService festivoService) {
        this.festivoService = festivoService;
    }

    @PostMapping
    public ResponseEntity<Festivo> crear(@RequestBody Festivo festivo) {
        Festivo creado = festivoService.crear(festivo);
        return ResponseEntity.created(URI.create("/api/festivos/" + creado.getId())).body(creado);
    }

    @GetMapping
    public List<Festivo> listar() { return festivoService.listar(); }

    @GetMapping("/{id}")
    public ResponseEntity<Festivo> obtener(@PathVariable Long id) {
        return festivoService.obtenerPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Festivo> actualizar(@PathVariable Long id, @RequestBody Festivo festivo) {
        return ResponseEntity.ok(festivoService.actualizar(id, festivo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        festivoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/validar")
    public ResponseEntity<?> validar(@RequestParam("paisId") @NotNull Long paisId,
                                     @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        boolean esFestivo = festivoService.esFestivo(paisId, fecha);
        return ResponseEntity.ok(ValidacionResponse.of(esFestivo, fecha));
    }

    @GetMapping("/listar")
    public ResponseEntity<List<LocalDate>> listarPorAnio(@RequestParam("paisId") Long paisId,
                                                          @RequestParam("anio") Integer anio) {
        return ResponseEntity.ok(festivoService.listarFestivosPorAnio(paisId, anio));
    }

    static class ValidacionResponse {
        private boolean festivo;
        private LocalDate fecha;

        public ValidacionResponse() {}
        public ValidacionResponse(boolean festivo, LocalDate fecha) {
            this.festivo = festivo;
            this.fecha = fecha;
        }
        public static ValidacionResponse of(boolean festivo, LocalDate fecha) { return new ValidacionResponse(festivo, fecha); }
        public boolean isFestivo() { return festivo; }
        public void setFestivo(boolean festivo) { this.festivo = festivo; }
        public LocalDate getFecha() { return fecha; }
        public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    }
}
