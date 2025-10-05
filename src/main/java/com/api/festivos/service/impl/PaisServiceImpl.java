package com.api.festivos.service.impl;

import com.api.festivos.domain.Pais;
import com.api.festivos.repository.PaisRepository;
import com.api.festivos.service.PaisService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PaisServiceImpl implements PaisService {
    private final PaisRepository repo;

    public PaisServiceImpl(PaisRepository repo) {
        this.repo = repo;
    }

    @Override
    public Pais crear(Pais pais) {
        return repo.save(pais);
    }

    @Override
    public Pais actualizar(Long id, Pais pais) {
        return repo.findById(id)
                .map(p -> {
                    p.setNombre(pais.getNombre());
                    return repo.save(p);
                })
                .orElseThrow(() -> new IllegalArgumentException("Pais no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    @Override
    public Optional<Pais> obtenerPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public List<Pais> listar() {
        return repo.findAll();
    }
}
