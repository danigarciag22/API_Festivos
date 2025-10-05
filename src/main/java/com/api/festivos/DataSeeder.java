package com.api.festivos;

import com.api.festivos.domain.Festivo;
import com.api.festivos.domain.Pais;
import com.api.festivos.domain.TipoFestivo;
import com.api.festivos.repository.FestivoRepository;
import com.api.festivos.repository.PaisRepository;
import com.api.festivos.repository.TipoFestivoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final PaisRepository paisRepo;
    private final TipoFestivoRepository tipoRepo;
    private final FestivoRepository festivoRepo;

    public DataSeeder(PaisRepository paisRepo, TipoFestivoRepository tipoRepo, FestivoRepository festivoRepo) {
        this.paisRepo = paisRepo;
        this.tipoRepo = tipoRepo;
        this.festivoRepo = festivoRepo;
    }

    @Override
    public void run(String... args) {
        if (paisRepo.count() == 0) {
            Pais co = new Pais();
            co.setNombre("Colombia");
            paisRepo.save(co);
        }
        if (tipoRepo.count() == 0) {
            tipoRepo.save(new TipoFestivo(null, "1"));
            tipoRepo.save(new TipoFestivo(null, "2"));
            tipoRepo.save(new TipoFestivo(null, "3"));
            tipoRepo.save(new TipoFestivo(null, "4"));
        }
        if (festivoRepo.count() == 0) {
            Pais co = paisRepo.findAll().stream().filter(p -> "Colombia".equalsIgnoreCase(p.getNombre())).findFirst().orElseThrow();
            TipoFestivo t1 = tipoRepo.findAll().stream().filter(t -> "1".equals(t.getTipo())).findFirst().orElseThrow();
            TipoFestivo t2 = tipoRepo.findAll().stream().filter(t -> "2".equals(t.getTipo())).findFirst().orElseThrow();
            TipoFestivo t3 = tipoRepo.findAll().stream().filter(t -> "3".equals(t.getTipo())).findFirst().orElseThrow();
            TipoFestivo t4 = tipoRepo.findAll().stream().filter(t -> "4".equals(t.getTipo())).findFirst().orElseThrow();

            List<Festivo> datos = new ArrayList<>();
            // Tipo 1: fijo
            datos.add(new Festivo(null, co, t1, "Año Nuevo", 1, 1, null));
            datos.add(new Festivo(null, co, t1, "Día del Trabajo", 1, 5, null));
            datos.add(new Festivo(null, co, t1, "Independencia de Colombia", 20, 7, null));
            datos.add(new Festivo(null, co, t1, "Inmaculada Concepción", 8, 12, null));
            datos.add(new Festivo(null, co, t1, "Navidad", 25, 12, null));

            // Tipo 2: se traslada al lunes
            datos.add(new Festivo(null, co, t2, "Epifanía", 6, 1, null));
            datos.add(new Festivo(null, co, t2, "San José", 19, 3, null));
            datos.add(new Festivo(null, co, t2, "San Pedro y San Pablo", 29, 6, null));
            datos.add(new Festivo(null, co, t2, "Asunción de la Virgen", 15, 8, null));
            datos.add(new Festivo(null, co, t2, "Día de la Raza", 12, 10, null));
            datos.add(new Festivo(null, co, t2, "Todos los Santos", 1, 11, null));
            datos.add(new Festivo(null, co, t2, "Independencia de Cartagena", 11, 11, null));

            // Tipo 3: relativo a Pascua (sin traslado)
            datos.add(new Festivo(null, co, t3, "Jueves Santo", null, null, -3));
            datos.add(new Festivo(null, co, t3, "Viernes Santo", null, null, -2));

            // Tipo 4: relativo a Pascua y trasladado al lunes si no cae lunes
            datos.add(new Festivo(null, co, t4, "Ascensión del Señor", null, null, 43));
            datos.add(new Festivo(null, co, t4, "Corpus Christi", null, null, 64));
            datos.add(new Festivo(null, co, t4, "Sagrado Corazón de Jesús", null, null, 71));

            festivoRepo.saveAll(datos);
        }
    }
}
