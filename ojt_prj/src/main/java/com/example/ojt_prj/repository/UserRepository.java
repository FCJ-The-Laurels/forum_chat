package com.example.ojt_prj.repository;

import com.example.ojt_prj.entity.User;
import com.example.ojt_prj.entity.enums.UserRole;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.QueryHint;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, UserRepositoryCustom {
    @Cacheable(value = "users", key = "#username")
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    Optional<User> findByUsername(String username);

    @Cacheable(value = "users", key = "#email")
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    Optional<User> findByEmail(String email);

    @Cacheable(value = "userRoles", key = "#role")
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    List<User> findByRole(UserRole role);

    @Query(value = "SELECT u FROM User u WHERE u.role = :role AND u.status = :status",
            countQuery = "SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.status = :status")
    @QueryHints({
            @QueryHint(name = "org.hibernate.cacheable", value = "true"),
            @QueryHint(name = "org.hibernate.fetchSize", value = "50")
    })
    List<User> findByRoleAndStatus(@Param("role") UserRole role, @Param("status") String status);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Cacheable(value = "premiumUsers", key = "#userId")
    @Query(value = "SELECT EXISTS(SELECT 1 FROM users WHERE id = :userId AND role IN ('PREMIUM', 'VIP'))",
            nativeQuery = true)
    boolean hasPremiumAccess(@Param("userId") Long userId);

    @Cacheable(value = "premiumUsers")
    @Query(value = "SELECT u FROM User u WHERE u.status = 'ACTIVE' AND (u.role = 'PREMIUM' OR u.role = 'VIP')")
    @QueryHints({
            @QueryHint(name = "org.hibernate.cacheable", value = "true"),
            @QueryHint(name = "org.hibernate.fetchSize", value = "50")
    })
    List<User> findAllPremiumUsers();

    @Caching(evict = {
            @CacheEvict(value = "users", allEntries = true),
            @CacheEvict(value = "userRoles", allEntries = true),
            @CacheEvict(value = "premiumUsers", allEntries = true)
    })
    @Override
    <S extends User> S save(S user);
}
