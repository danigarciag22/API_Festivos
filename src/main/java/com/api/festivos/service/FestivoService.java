package com.api.festivos.service;

import com.api.festivos.domain.Festivo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FestivoService {
    Festivo crear(Festivo festivo);
    Festivo actualizar(Long id, Festivo festivo);
    void eliminar(Long id);
    Optional<Festivo> obtenerPorId(Long id);
    List<Festivo> listar();
    List<Festivo> listarPorPais(Long paisId);

    boolean esFestivo(Long paisId, LocalDate fecha);
    List<LocalDate> listarFestivosPorAnio(Long paisId, int anio);
}
