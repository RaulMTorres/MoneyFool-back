package com.MoneyFool.project.repository;

import com.MoneyFool.project.model.MyUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MyUserEntityRepository extends JpaRepository<MyUserEntity, Long> {

    Optional<MyUserEntity> findByEmail(String email);
    Optional<MyUserEntity> findByUsername(String username);

}
