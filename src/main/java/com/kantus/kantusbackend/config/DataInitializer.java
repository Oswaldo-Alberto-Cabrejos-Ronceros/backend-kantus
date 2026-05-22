package com.kantus.kantusbackend.config;

import com.kantus.kantusbackend.person.entity.Person;
import com.kantus.kantusbackend.person.repository.PersonRepository;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.enums.UserRole;
import com.kantus.kantusbackend.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PersonRepository personRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            Person person = new Person();
            person.setName("Admin");
            person.setLastname("Kantus");
            person.setDocumentType("DNI");
            person.setDocumentNumber("00000000");
            person.setStatus(true);
            person = personRepository.save(person);

            User admin = new User();
            admin.setEmail("admin@kantus.com");
            admin.setPassword(passwordEncoder.encode("Admin123!"));
            admin.setRole(UserRole.ADMIN);
            admin.setPerson(person);
            admin.setStatus(true);
            userRepository.save(admin);

            System.out.println("========================================");
            System.out.println("  Usuario admin creado por defecto:");
            System.out.println("  Email:    admin@kantus.com");
            System.out.println("  Password: Admin123!");
            System.out.println("========================================");
        }
    }
}
