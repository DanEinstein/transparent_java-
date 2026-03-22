package com.transparentprocure.repository;

import com.transparentprocure.entity.County;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CountyRepository extends JpaRepository<County, String> {
    
    Optional<County> findByCode(String code);
    
    Optional<County> findByName(String name);
}
