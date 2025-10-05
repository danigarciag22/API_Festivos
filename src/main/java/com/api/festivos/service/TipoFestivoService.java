package com.api.festivos.service;

import com.api.festivos.domain.TipoFestivo;

import java.util.List;
import java.util.Optional;

public interface TipoFestivoService {
    TipoFestivo crear(TipoFestivo tipo);
    TipoFestivo actualizar(Long id, TipoFestivo tipo);
    void eliminar(Long id);
    Optional<TipoFestivo> obtenerPorId(Long id);
    List<TipoFestivo> listar();
}
