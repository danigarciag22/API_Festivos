package com.api.festivos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "festivo")
public class Festivo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_pais")
    private Pais pais;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_tipo")
    private TipoFestivo tipoFestivo;

    @Column(nullable = false)
    private String nombre;

    // Para tipos 1 y 2
    private Integer dia; // 1-31
    private Integer mes; // 1-12

    // Para tipos 3 y 4 (offset relativo a domingo de Pascua)
    private Integer diasPascua; // puede ser negativo o positivo

    public Festivo() {}

    public Festivo(Long id, Pais pais, TipoFestivo tipoFestivo, String nombre, Integer dia, Integer mes, Integer diasPascua) {
        this.id = id;
        this.pais = pais;
        this.tipoFestivo = tipoFestivo;
        this.nombre = nombre;
        this.dia = dia;
        this.mes = mes;
        this.diasPascua = diasPascua;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Pais getPais() { return pais; }
    public void setPais(Pais pais) { this.pais = pais; }
    public TipoFestivo getTipoFestivo() { return tipoFestivo; }
    public void setTipoFestivo(TipoFestivo tipoFestivo) { this.tipoFestivo = tipoFestivo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getDia() { return dia; }
    public void setDia(Integer dia) { this.dia = dia; }
    public Integer getMes() { return mes; }
    public void setMes(Integer mes) { this.mes = mes; }
    public Integer getDiasPascua() { return diasPascua; }
    public void setDiasPascua(Integer diasPascua) { this.diasPascua = diasPascua; }
}
