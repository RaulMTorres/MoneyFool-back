package com.MoneyFool.project.repository;

import com.MoneyFool.project.model.MyUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import com.MoneyFool.project.model.Role;

import java.util.Optional;


public interface RoleRepository extends JpaRepository<Role, String>{

    Optional<Role> findByName(String name);
}
