package com.santi.extraordinario;

import com.santi.extraordinario.domain.AppUser;
import com.santi.extraordinario.domain.Futbolista;
import com.santi.extraordinario.repository.AppUserRepository;
import com.santi.extraordinario.repository.FutbolistaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;

import java.util.Objects;

@SpringBootApplication
public class ExtraordinarioBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExtraordinarioBackendApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(
            FutbolistaRepository futbolistaRepository,
            AppUserRepository appUserRepository,
            @Value("${app.admin.username:admin}") String adminUsername,
            @Value("${app.admin.password:admin}") String adminPassword) {
        return args -> {
            AppUser admin = appUserRepository.findByUsername(adminUsername).orElseGet(() -> {
                AppUser created = new AppUser();
                created.setUsername(adminUsername);
                created.setPassword(adminPassword);
                created.setRole("ADMIN");
                return appUserRepository.save(created);
            });

            if (!Objects.equals(admin.getPassword(), adminPassword)) {
                admin.setPassword(adminPassword);
                admin.setRole("ADMIN");
                appUserRepository.save(admin);
            }

            if (futbolistaRepository.count() == 0) {
                Futbolista messi = new Futbolista();
                messi.setNombre("Lionel Messi");
                messi.setNacionalidad("Argentina");
                messi.setEdad(38);
                messi.setGoles(843);
                messi.setEquipos("Barcelona, PSG, Inter Miami");
                messi.setOwnerUsername(adminUsername);

                Futbolista ronaldo = new Futbolista();
                ronaldo.setNombre("Cristiano Ronaldo");
                ronaldo.setNacionalidad("Portugal");
                ronaldo.setEdad(41);
                ronaldo.setGoles(900);
                ronaldo.setEquipos("Sporting CP, Manchester United, Real Madrid, Juventus, Al Nassr");
                ronaldo.setOwnerUsername(adminUsername);

                futbolistaRepository.save(messi);
                futbolistaRepository.save(ronaldo);
                return;
            }

            var futbolistas = futbolistaRepository.findAll();
            boolean needsBackfill = false;
            for (Futbolista futbolista : futbolistas) {
                if (futbolista.getOwnerUsername() == null || futbolista.getOwnerUsername().isBlank()) {
                    futbolista.setOwnerUsername(adminUsername);
                    needsBackfill = true;
                }
            }
            if (needsBackfill) {
                futbolistaRepository.saveAll(futbolistas);
            }
        };
    }
}