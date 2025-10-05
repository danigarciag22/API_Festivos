package com.api.festivos.repository;

import com.api.festivos.domain.TipoFestivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TipoFestivoRepository extends JpaRepository<TipoFestivo, Long> {
    Optional<TipoFestivo> findByTipo(String tipo);
}
