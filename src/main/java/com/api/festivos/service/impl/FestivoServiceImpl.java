package com.api.festivos.service.impl;

import com.api.festivos.domain.Festivo;
import com.api.festivos.domain.Pais;
import com.api.festivos.repository.FestivoRepository;
import com.api.festivos.repository.PaisRepository;
import com.api.festivos.service.FestivoService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FestivoServiceImpl implements FestivoService {
    private final FestivoRepository festivoRepository;
    private final PaisRepository paisRepository;

    public FestivoServiceImpl(FestivoRepository festivoRepository, PaisRepository paisRepository) {
        this.festivoRepository = festivoRepository;
        this.paisRepository = paisRepository;
    }

    @Override
    public Festivo crear(Festivo festivo) {
        return festivoRepository.save(festivo);
    }

    @Override
    public Festivo actualizar(Long id, Festivo festivo) {
        return festivoRepository.findById(id)
                .map(f -> {
                    f.setPais(festivo.getPais());
                    f.setTipoFestivo(festivo.getTipoFestivo());
                    f.setNombre(festivo.getNombre());
                    f.setDia(festivo.getDia());
                    f.setMes(festivo.getMes());
                    f.setDiasPascua(festivo.getDiasPascua());
                    return festivoRepository.save(f);
                })
                .orElseThrow(() -> new IllegalArgumentException("Festivo no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        festivoRepository.deleteById(id);
    }

    @Override
    public Optional<Festivo> obtenerPorId(Long id) {
        return festivoRepository.findById(id);
    }

    @Override
    public List<Festivo> listar() {
        return festivoRepository.findAll();
    }

    @Override
    public List<Festivo> listarPorPais(Long paisId) {
        Pais pais = paisRepository.findById(paisId).orElseThrow(() -> new IllegalArgumentException("Pais no encontrado"));
        return festivoRepository.findByPais(pais);
    }

    @Override
    public boolean esFestivo(Long paisId, LocalDate fecha) {
        return listarFestivosPorAnio(paisId, fecha.getYear()).contains(fecha);
    }

    @Override
    public List<LocalDate> listarFestivosPorAnio(Long paisId, int anio) {
        Pais pais = paisRepository.findById(paisId).orElseThrow(() -> new IllegalArgumentException("Pais no encontrado"));
        List<Festivo> festivos = festivoRepository.findByPais(pais);

        LocalDate domingoPascua = calcularDomingoPascua(anio);

        List<LocalDate> fechas = new ArrayList<>();
        for (Festivo f : festivos) {
            int tipo = Integer.parseInt(f.getTipoFestivo().getTipo());
            switch (tipo) {
                case 1 -> { // fijo
                    if (f.getDia() != null && f.getMes() != null) {
                        fechas.add(LocalDate.of(anio, f.getMes(), f.getDia()));
                    }
                }
                case 2 -> { // trasladado a lunes
                    if (f.getDia() != null && f.getMes() != null) {
                        LocalDate base = LocalDate.of(anio, f.getMes(), f.getDia());
                        fechas.add(trasladarAlLunes(base));
                    }
                }
                case 3 -> { // basado en Pascua
                    if (f.getDiasPascua() != null) {
                        LocalDate base = domingoPascua.plusDays(f.getDiasPascua());
                        fechas.add(base);
                    }
                }
                case 4 -> { // basado en Pascua y trasladado si no es lunes
                    if (f.getDiasPascua() != null) {
                        LocalDate base = domingoPascua.plusDays(f.getDiasPascua());
                        fechas.add(trasladarAlLunes(base));
                    }
                }
                default -> {
                }
            }
        }

        // Eliminar duplicados y ordenar
        return fechas.stream().distinct().sorted().collect(Collectors.toList());
    }

    private LocalDate trasladarAlLunes(LocalDate fecha) {
        return switch (fecha.getDayOfWeek()) {
            case MONDAY -> fecha;
            case TUESDAY -> fecha.plusDays(6);
            case WEDNESDAY -> fecha.plusDays(5);
            case THURSDAY -> fecha.plusDays(4);
            case FRIDAY -> fecha.plusDays(3);
            case SATURDAY -> fecha.plusDays(2);
            case SUNDAY -> fecha.plusDays(1);
        };
    }

    private LocalDate calcularDomingoPascua(int anio) {
        int a = anio % 19;
        int b = anio % 4;
        int c = anio % 7;
        int d = (19 * a + 24) % 30;
        int dias = d + (2 * b + 4 * c + 6 * d + 5) % 7;
        LocalDate domingoRamos = LocalDate.of(anio, Month.MARCH, 15).plusDays(dias);
        return domingoRamos.plusDays(7);
    }
}
