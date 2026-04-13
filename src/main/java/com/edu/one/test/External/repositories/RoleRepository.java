package com.edu.one.test.External.repositories;

import com.edu.one.test.Domain.entities.Role;
import com.edu.one.test.Domain.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
