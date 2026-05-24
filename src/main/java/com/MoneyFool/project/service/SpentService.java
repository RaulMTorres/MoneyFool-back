package com.MoneyFool.project.service;

import com.MoneyFool.project.dto.spent_dtos.SpentRequestDTO;
import com.MoneyFool.project.exception.ResourceNotFoundException;
import com.MoneyFool.project.model.Spent;
import com.MoneyFool.project.model.MyUserEntity;
import com.MoneyFool.project.repository.SpentRepository;
import com.MoneyFool.project.util.AuthUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SpentService {

    private final SpentRepository spentRepository;
    private final AuthUtils authUtils;

    public SpentService(SpentRepository spentRepository, AuthUtils authUtils) {
        this.spentRepository = spentRepository;
        this.authUtils = authUtils;
    }

    public Page<Spent> getSpentPaged(int page, int size, LocalDate fechaDesde, LocalDate fechaHasta) {
        MyUserEntity currentUser = authUtils.getCurrentUser();
        Long ownerId = currentUser.getOwner() != null ? currentUser.getOwner().getId() : currentUser.getId();

        Pageable pageable = PageRequest.of(page, size, Sort.by("mesAnio").descending());

        if (fechaDesde != null && fechaHasta != null) {
            return spentRepository.findByUserIdAndMesAnioBetween(ownerId, fechaDesde, fechaHasta, pageable);
        } else if (fechaDesde != null) {
            return spentRepository.findByUserIdAndMesAnioGreaterThanEqual(ownerId, fechaDesde, pageable);
        } else if (fechaHasta != null) {
            return spentRepository.findByUserIdAndMesAnioLessThanEqual(ownerId, fechaHasta, pageable);
        } else {
            return spentRepository.findByOwnerId(ownerId, pageable);
        }
    }

    public Spent getById(Long id) {
        return spentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Spent record not found with id: " + id));
    }

    @Transactional
    public Spent create(SpentRequestDTO dto) {
        MyUserEntity currentUser = authUtils.getCurrentUser();

        Spent spent = new Spent();
        mapDtoToEntity(spent, dto);

        spent.setUser(currentUser.getOwner() != null ? currentUser.getOwner() : currentUser);
        spent.setCreatedBy(currentUser);

        return spentRepository.save(spent);
    }

    public List<Spent> getAll() {
        MyUserEntity currentUser = authUtils.getCurrentUser();
        Long ownerId = currentUser.getOwner() != null ? currentUser.getOwner().getId() : currentUser.getId();

        return spentRepository.findByOwnerId(ownerId);
    }

    @Transactional
    public Spent update(Long id, SpentRequestDTO dto) {
        Spent existing = this.getById(id);

        MyUserEntity currentUser = authUtils.getCurrentUser();
        Long ownerId = currentUser.getOwner() != null ? currentUser.getOwner().getId() : currentUser.getId();

        if (existing.getUser().getId() != ownerId) {
            throw new ResourceNotFoundException("No tienes permiso para editar este gasto");
        }

        mapDtoToEntity(existing, dto);

        return spentRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Spent existing = this.getById(id);
        spentRepository.delete(existing);
    }

    @Transactional
    public void deleteMultiple(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;

        MyUserEntity currentUser = authUtils.getCurrentUser();
        Long ownerId = currentUser.getOwner() != null ? currentUser.getOwner().getId() : currentUser.getId();

        List<Long> deletableIds = new ArrayList<>();

        for (Long id : ids) {
            if (id == null) continue;

            Spent spent = spentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Spent record not found: " + id));

            if (spent.getUser() != null && ownerId.equals(spent.getUser().getId())) {
                deletableIds.add(id);
            }
        }

        if (!deletableIds.isEmpty()) {
            spentRepository.deleteAllById(deletableIds);
        }
    }

    private void mapDtoToEntity(Spent entity, SpentRequestDTO dto) {
        entity.setMesAnio(dto.getMesAnio());
        entity.setHipoteca(dto.getHipoteca());
        entity.setAlquiler(dto.getAlquiler());
        entity.setLuz(dto.getLuz());
        entity.setAgua(dto.getAgua());
        entity.setWifi(dto.getWifi());
        entity.setGas(dto.getGas());
        entity.setGasolina(dto.getGasolina());
        entity.setTransportePublico(dto.getTransportePublico());
        entity.setRestaurante(dto.getRestaurante());
        entity.setComida(dto.getComida());
        entity.setGimnasio(dto.getGimnasio());
        entity.setTelefono(dto.getTelefono());
        entity.setSeguroSalud(dto.getSeguroSalud());
        entity.setSeguroHogar(dto.getSeguroHogar());
        entity.setSeguroCoche(dto.getSeguroCoche());
        entity.setOtrosPrestamos(dto.getOtrosPrestamos());
        entity.setOtrosGastos(dto.getOtrosGastos());
        entity.setInversiones(dto.getInversiones());
        entity.setViajes(dto.getViajes());
        entity.setIngresos(dto.getIngresos());
        entity.setComentario(dto.getComentario());
    }
}