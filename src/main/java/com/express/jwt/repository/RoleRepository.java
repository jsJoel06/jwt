package com.express.jwt.repository;

import com.express.jwt.entity.ERole;
import com.express.jwt.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

    RoleEntity findByName(ERole name);
}
