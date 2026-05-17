package com.kantus.kantusbackend.person.service;

import com.kantus.kantusbackend.person.entity.Person;

public interface IPersonService {
    boolean existsByDocumentNumber(String documentNumber);
    void validateDocument(String documentNumber);
    Person getPersonById(Integer id);
}