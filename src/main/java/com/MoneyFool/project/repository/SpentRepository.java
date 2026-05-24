package com.MoneyFool.project.repository;

import com.MoneyFool.project.model.Spent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SpentRepository extends JpaRepository<Spent, Long> {

    @Query("SELECT s FROM Spent s WHERE s.user.id = :ownerId")
    List<Spent> findByOwnerId(@Param("ownerId") Long ownerId);

    @Query("SELECT s FROM Spent s WHERE s.user.id = :ownerId")
    Page<Spent> findByOwnerId(@Param("ownerId") Long ownerId, Pageable pageable);

    Page<Spent> findByUserIdAndMesAnioBetween(Long userId, LocalDate fechaDesde, LocalDate fechaHasta, Pageable pageable);

    Page<Spent> findByUserIdAndMesAnioGreaterThanEqual(Long userId, LocalDate fechaDesde, Pageable pageable);

    Page<Spent> findByUserIdAndMesAnioLessThanEqual(Long userId, LocalDate fechaHasta, Pageable pageable);
}