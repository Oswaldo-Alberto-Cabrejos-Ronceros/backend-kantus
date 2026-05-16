package com.kantus.kantusbackend.user.service;
import com.kantus.kantusbackend.config.exception.AuthException;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.person.entity.Person;
import com.kantus.kantusbackend.user.dto.UserRequest;
import com.kantus.kantusbackend.user.dto.UserResponse;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.mapper.UserMapper;
import com.kantus.kantusbackend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;


    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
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
}