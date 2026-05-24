package com.MoneyFool.project.repository;

import com.MoneyFool.project.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, String> {
}
