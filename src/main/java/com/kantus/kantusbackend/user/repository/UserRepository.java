package com.kantus.kantusbackend.user.repository;

import com.kantus.kantusbackend.user.dto.UserResponse;
import com.kantus.kantusbackend.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    @Query("SELECT new com.peruanojapones.peruanojapones.user.dto.UserResponse(u.id, u.email, u.role, u.status, p.id, p.name, p.lastname) FROM User u JOIN u.person p WHERE u.id = :id")
    Optional<UserResponse> findUserResponseById(@Param("id") Long id);

    @Query("SELECT new com.peruanojapones.peruanojapones.user.dto.UserResponse(u.id, u.email, u.role, u.status, p.id, p.name, p.lastname) FROM User u JOIN u.person p")
    List<UserResponse> findAllUserResponse();

    @Query("SELECT new com.peruanojapones.peruanojapones.user.dto.UserResponse(u.id, u.email, u.role, u.status, p.id, p.name, p.lastname) " +
            "FROM User u JOIN u.person p " +
            "WHERE (:email IS NULL OR LOWER(CAST(u.email AS text)) LIKE LOWER(CONCAT('%', CAST(:email AS text), '%'))) " +
            "AND (:status IS NULL OR u.status = :status)")
    Page<UserResponse> findUsersWithFilters(
            @Param("email") String email,
            @Param("status") Boolean status,
            Pageable pageable
    );
}