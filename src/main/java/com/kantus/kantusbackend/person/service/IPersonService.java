package com.kantus.kantusbackend.person.service;

import com.kantus.kantusbackend.person.entity.Person;

public interface IPersonService {
    boolean existsByDocumentNumber(Integer documentNumber);
    void validateDocument(Integer documentNumber);
    Person getPersonById(Integer id);
}