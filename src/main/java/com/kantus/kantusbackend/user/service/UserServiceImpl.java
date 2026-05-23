package com.kantus.kantusbackend.user.service;
import com.kantus.kantusbackend.config.exception.AuthException;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.employee.entity.Employee;
import com.kantus.kantusbackend.person.entity.Person;
import com.kantus.kantusbackend.security.session.entity.CustomUserDetails;
import com.kantus.kantusbackend.user.dto.CreateUserDto;
import com.kantus.kantusbackend.user.dto.UserRequest;
import com.kantus.kantusbackend.user.dto.UserResponse;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.mapper.UserMapper;
import com.kantus.kantusbackend.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final com.kantus.kantusbackend.employee.repository.EmployeeRepository employeeRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, com.kantus.kantusbackend.employee.repository.EmployeeRepository employeeRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userRepository.findUserResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAllUserResponse();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> searchUsers(String email, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("email").ascending());
        return userRepository.findUsersWithFilters(email, status, pageable);
    }

    @Override
    @Transactional
    public User createUserForPerson(UserRequest request, Person person) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("El correo ya está en uso");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPerson(person);
        user.setStatus(true);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    @Override
    public User getUserByEmailForAuth(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthException("Credenciales inválidas"));
    }

    @Override
    @Transactional
    public void activateUser(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setStatus(true);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deactivateUser(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setStatus(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserDto dto) {
        if (userRepository.existsByEmail(dto.getUsername())) {
            throw new DuplicateResourceException("El correo ya está en uso");
        }

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado con ID: " + dto.getEmployeeId()));

        User user = new User();
        user.setEmail(dto.getUsername()); // Map username from DTO to email field in DB
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        
        com.kantus.kantusbackend.user.enums.UserRole[] roles = com.kantus.kantusbackend.user.enums.UserRole.values();
        int roleIndex = dto.getRoleId() - 1;
        if (roleIndex >= 0 && roleIndex < roles.length) {
            user.setRole(roles[roleIndex]);
        } else {
            user.setRole(com.kantus.kantusbackend.user.enums.UserRole.CAJERO); // Default or throw exception
        }
        
        user.setPerson(employee);
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : true);

        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public String getAuthenticatedUserFullName() {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            return userRepository.findById(userDetails.getId())
                    .map(u -> u.getPerson().getName() + " " + u.getPerson().getLastname())
                    .orElse(userDetails.getUsername());
        } catch (Exception e) {
            log.error("No se pudo resolver el nombre del usuario autenticado para el registro financiero", e);
            return "Desconocido";
        }
    }
}