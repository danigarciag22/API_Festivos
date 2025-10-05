package com.api.festivos.service.impl;

import com.api.festivos.domain.TipoFestivo;
import com.api.festivos.repository.TipoFestivoRepository;
import com.api.festivos.service.TipoFestivoService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TipoFestivoServiceImpl implements TipoFestivoService {
    private final TipoFestivoRepository repo;

    public TipoFestivoServiceImpl(TipoFestivoRepository repo) {
        this.repo = repo;
    }

    @Override
    public TipoFestivo crear(TipoFestivo tipo) {
        return repo.save(tipo);
    }

    @Override
    public TipoFestivo actualizar(Long id, TipoFestivo tipo) {
        return repo.findById(id)
                .map(t -> {
                    t.setTipo(tipo.getTipo());
                    return repo.save(t);
                })
                .orElseThrow(() -> new IllegalArgumentException("TipoFestivo no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    @Override
    public Optional<TipoFestivo> obtenerPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public List<TipoFestivo> listar() {
        return repo.findAll();
    }
}
