package com.api.festivos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "tipo_festivo")
public class TipoFestivo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String tipo; // 1=fijo, 2=trasladado, 3=pascua, 4=pascua+lunes

    public TipoFestivo() {}

    public TipoFestivo(Long id, String tipo) {
        this.id = id;
        this.tipo = tipo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
