package com.transparentprocure.repository;

import com.transparentprocure.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WardRepository extends JpaRepository<Ward, String> {
    
    List<Ward> findByCounty(String county);
    
    List<Ward> findByCode(String code);
}
