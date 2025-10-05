package com.api.festivos.service;

import com.api.festivos.domain.Pais;

import java.util.List;
import java.util.Optional;

public interface PaisService {
    Pais crear(Pais pais);
    Pais actualizar(Long id, Pais pais);
    void eliminar(Long id);
    Optional<Pais> obtenerPorId(Long id);
    List<Pais> listar();
}
