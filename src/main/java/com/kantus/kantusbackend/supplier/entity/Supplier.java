package com.kantus.kantusbackend.supplier.entity;

import com.kantus.kantusbackend.security.auditory.entity.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "suppliers")
public class Supplier extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre", nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String ruc;

    @Column(name = "contacto", nullable = false)
    private String contact;

    @Column(nullable = false)
    private String email;

    @Column(name = "telefono", nullable = false)
    private String phone;

    @Column(name = "estado", nullable = false)
    private Boolean status;
}
