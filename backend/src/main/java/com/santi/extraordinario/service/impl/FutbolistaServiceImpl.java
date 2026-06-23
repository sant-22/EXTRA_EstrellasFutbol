package com.santi.extraordinario.service.impl;

import com.santi.extraordinario.domain.AppUser;
import com.santi.extraordinario.domain.Futbolista;
import com.santi.extraordinario.dto.FutbolistaRequest;
import com.santi.extraordinario.dto.FutbolistaResponse;
import com.santi.extraordinario.exception.ForbiddenOperationException;
import com.santi.extraordinario.exception.FutbolistaNotFoundException;
import com.santi.extraordinario.repository.FutbolistaRepository;
import com.santi.extraordinario.service.FutbolistaService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FutbolistaServiceImpl implements FutbolistaService {

    private final FutbolistaRepository futbolistaRepository;

    public FutbolistaServiceImpl(FutbolistaRepository futbolistaRepository) {
        this.futbolistaRepository = futbolistaRepository;
    }

    @Override
    public List<FutbolistaResponse> findAll(AppUser currentUser) {
        return futbolistaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public FutbolistaResponse findById(Long id, AppUser currentUser) {
        return toResponse(findEntity(id));
    }

    @Override
    public FutbolistaResponse create(FutbolistaRequest request, AppUser currentUser) {
        Futbolista futbolista = new Futbolista();
        applyRequest(futbolista, request);
        futbolista.setOwnerUsername(currentUser.getUsername());
        return toResponse(futbolistaRepository.save(futbolista));
    }

    @Override
    public FutbolistaResponse update(Long id, FutbolistaRequest request, AppUser currentUser) {
        Futbolista futbolista = findEntity(id);
        assertOwnership(futbolista, currentUser);
        applyRequest(futbolista, request);
        return toResponse(futbolistaRepository.save(futbolista));
    }

    @Override
    public void delete(Long id, AppUser currentUser) {
        Futbolista futbolista = findEntity(id);
        assertOwnership(futbolista, currentUser);
        futbolistaRepository.delete(futbolista);
    }

    @SuppressWarnings("null")
    private Futbolista findEntity(Long id) {
        return futbolistaRepository.findById(id).orElseThrow(() -> new FutbolistaNotFoundException(id));
    }

    private void assertOwnership(Futbolista futbolista, AppUser currentUser) {
        if (currentUser.isAdmin()) {
            return;
        }

        if (futbolista.getOwnerUsername() == null || !futbolista.getOwnerUsername().equals(currentUser.getUsername())) {
            throw new ForbiddenOperationException("Solo puedes modificar o eliminar tus propios futbolistas");
        }
    }

    private void applyRequest(Futbolista futbolista, FutbolistaRequest request) {
        futbolista.setNombre(requireText(request.nombre(), "nombre"));
        futbolista.setNacionalidad(requireText(request.nacionalidad(), "nacionalidad"));
        futbolista.setEdad(requirePositive(request.edad(), "edad"));
        futbolista.setGoles(requireNonNegative(request.goles(), "goles"));
        futbolista.setEquipos(requireText(request.equipos(), "equipos"));
    }

    private String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + field + " es obligatorio");
        }
        return value.trim();
    }

    private Integer requirePositive(Integer value, String field) {
        if (value == null || value < 1) {
            throw new IllegalArgumentException("El campo " + field + " debe ser mayor que cero");
        }
        return value;
    }

    private Integer requireNonNegative(Integer value, String field) {
        if (value == null || value < 0) {
            throw new IllegalArgumentException("El campo " + field + " no puede ser negativo");
        }
        return value;
    }

    private FutbolistaResponse toResponse(Futbolista futbolista) {
        return new FutbolistaResponse(
                futbolista.getId(),
                futbolista.getNombre(),
                futbolista.getNacionalidad(),
                futbolista.getEdad(),
                futbolista.getGoles(),
                futbolista.getEquipos(),
                futbolista.getOwnerUsername());
    }
}