package com.kantus.kantusbackend.person.service;

import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.person.entity.Person;
import com.kantus.kantusbackend.person.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonServiceImpl implements IPersonService {

    private final PersonRepository personRepository;

    @Autowired
    public PersonServiceImpl(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByDocumentNumber(Integer documentNumber) {
        return personRepository.existsByDocumentNumber(documentNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public void validateDocument(Integer documentNumber) {
        if (existsByDocumentNumber(documentNumber)) {
            throw new DuplicateResourceException("El número de documento ya está registrado en el sistema");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Person getPersonById(Integer id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Persona no encontrada con id: " + id));
    }
}