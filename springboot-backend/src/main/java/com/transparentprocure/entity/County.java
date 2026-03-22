package com.transparentprocure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "counties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class County {
    
    @Id
    private String id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(name = "county_code", nullable = false, unique = true)
    private String code;
}
