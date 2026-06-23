package com.santi.extraordinario.repository;

import com.santi.extraordinario.domain.Futbolista;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FutbolistaRepository extends JpaRepository<Futbolista, Long> {
}