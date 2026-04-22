package com.kantus.kantusbackend.person.repository;

import com.kantus.kantusbackend.person.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Integer> {
    boolean existsByDocumentNumber(Integer documentNumber);
}