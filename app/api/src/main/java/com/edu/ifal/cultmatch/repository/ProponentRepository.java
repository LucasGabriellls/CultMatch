package com.edu.ifal.cultmatch.repository;

import com.edu.ifal.cultmatch.entity.Proponent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProponentRepository extends JpaRepository<Proponent, Long> {

    boolean existsByDocument(String document);
}
