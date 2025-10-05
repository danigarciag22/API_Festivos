package com.api.festivos.repository;

import com.api.festivos.domain.Festivo;
import com.api.festivos.domain.Pais;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FestivoRepository extends JpaRepository<Festivo, Long> {
    List<Festivo> findByPais(Pais pais);
}
