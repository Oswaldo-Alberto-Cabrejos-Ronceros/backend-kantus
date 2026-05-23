package com.kantus.kantusbackend.user.service;

import com.kantus.kantusbackend.person.entity.Person;
import com.kantus.kantusbackend.user.dto.CreateUserDto;
import com.kantus.kantusbackend.user.dto.UserRequest;
import com.kantus.kantusbackend.user.dto.UserResponse;
import com.kantus.kantusbackend.user.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IUserService {
    UserResponse getUserById(Long id);
    List<UserResponse> getAllUsers();
    Page<UserResponse> searchUsers(String email, Boolean status, int page, int size);
    User createUserForPerson(UserRequest request, Person person);
    User getUserByEmailForAuth(String email);
    void activateUser(Long id);
    void deactivateUser(Long id);
    UserResponse createUser(CreateUserDto dto);
    String getAuthenticatedUserFullName();
}