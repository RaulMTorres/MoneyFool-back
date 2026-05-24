package com.MoneyFool.project.mappers;


import com.MoneyFool.project.dto.spent_dtos.SpentRequestDTO;
import com.MoneyFool.project.model.Spent;
import com.MoneyFool.project.dto.spent_dtos.SpentRequestDTO;
import com.MoneyFool.project.dto.spent_dtos.SpentResponseDTO;
import com.MoneyFool.project.model.MyUserEntity;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.stream.Stream;

public class SpentMapper {

    public static Spent toEntity(SpentRequestDTO request) {
        if (request == null) return null;

        Spent gasto = new Spent();
        gasto.setMesAnio(request.getMesAnio());
        gasto.setHipoteca(request.getHipoteca());
        gasto.setAlquiler(request.getAlquiler());
        gasto.setLuz(request.getLuz());
        gasto.setAgua(request.getAgua());
        gasto.setWifi(request.getWifi());
        gasto.setGas(request.getGas());
        gasto.setGasolina(request.getGasolina());
        gasto.setTransportePublico(request.getTransportePublico());
        gasto.setRestaurante(request.getRestaurante());
        gasto.setComida(request.getComida());
        gasto.setGimnasio(request.getGimnasio());
        gasto.setTelefono(request.getTelefono());
        gasto.setSeguroSalud(request.getSeguroSalud());
        gasto.setSeguroHogar(request.getSeguroHogar());
        gasto.setSeguroCoche(request.getSeguroCoche());
        gasto.setOtrosPrestamos(request.getOtrosPrestamos());
        gasto.setOtrosGastos(request.getOtrosGastos());
        gasto.setInversiones(request.getInversiones());
        gasto.setViajes(request.getViajes());
        gasto.setComentario(request.getComentario());
        gasto.setIngresos(request.getIngresos());

        return gasto;
    }

    public static SpentResponseDTO toResponse(Spent entity) {
        if (entity == null) return null;

        SpentResponseDTO response = new SpentResponseDTO();
        response.setId(entity.getId());
        response.setMesAnio(entity.getMesAnio());
        response.setHipoteca(entity.getHipoteca());
        response.setAlquiler(entity.getAlquiler());
        response.setLuz(entity.getLuz());
        response.setAgua(entity.getAgua());
        response.setWifi(entity.getWifi());
        response.setGas(entity.getGas());
        response.setGasolina(entity.getGasolina());
        response.setTransportePublico(entity.getTransportePublico());
        response.setRestaurante(entity.getRestaurante());
        response.setComida(entity.getComida());
        response.setGimnasio(entity.getGimnasio());
        response.setTelefono(entity.getTelefono());
        response.setSeguroSalud(entity.getSeguroSalud());
        response.setSeguroHogar(entity.getSeguroHogar());
        response.setSeguroCoche(entity.getSeguroCoche());
        response.setOtrosPrestamos(entity.getOtrosPrestamos());
        response.setOtrosGastos(entity.getOtrosGastos());
        response.setInversiones(entity.getInversiones());
        response.setViajes(entity.getViajes());
        response.setIngresos(entity.getIngresos());
        response.setComentario(entity.getComentario());
        response.setCreatedAt(entity.getCreatedAt());

        if (entity.getUser() != null) {
            response.setOwnerId(entity.getUser().getId());
        }
        if (entity.getCreatedBy() != null) {
            response.setCreatedById(entity.getCreatedBy().getId());
        }

        response.setTotalSpent(calculateTotal(entity));

        return response;
    }

    private static BigDecimal calculateTotal(Spent g) {
        return Stream.of(
                        g.getHipoteca(), g.getAlquiler(), g.getLuz(), g.getAgua(), g.getWifi(),
                        g.getGas(), g.getGasolina(), g.getTransportePublico(), g.getRestaurante(),
                        g.getComida(), g.getGimnasio(), g.getTelefono(), g.getSeguroSalud(),
                        g.getSeguroHogar(), g.getSeguroCoche(), g.getOtrosPrestamos(),
                        g.getOtrosGastos(), g.getInversiones(), g.getViajes()
                )
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
