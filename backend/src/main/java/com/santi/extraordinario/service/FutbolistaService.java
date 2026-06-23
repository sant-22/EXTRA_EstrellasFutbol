package com.santi.extraordinario.service;

import com.santi.extraordinario.domain.AppUser;
import com.santi.extraordinario.dto.FutbolistaRequest;
import com.santi.extraordinario.dto.FutbolistaResponse;
import java.util.List;

public interface FutbolistaService {

    List<FutbolistaResponse> findAll(AppUser currentUser);

    FutbolistaResponse findById(Long id, AppUser currentUser);

    FutbolistaResponse create(FutbolistaRequest request, AppUser currentUser);

    FutbolistaResponse update(Long id, FutbolistaRequest request, AppUser currentUser);

    void delete(Long id, AppUser currentUser);
}