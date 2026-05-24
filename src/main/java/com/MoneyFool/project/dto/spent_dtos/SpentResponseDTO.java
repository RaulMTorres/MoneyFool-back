package com.MoneyFool.project.dto.spent_dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class SpentResponseDTO {

    private Long id;
    private Long ownerId;
    private Long createdById;
    private LocalDateTime createdAt;

    private LocalDate mesAnio;
    private BigDecimal hipoteca;
    private BigDecimal alquiler;
    private BigDecimal luz;
    private BigDecimal agua;
    private BigDecimal wifi;
    private BigDecimal gas;
    private BigDecimal gasolina;
    private BigDecimal transportePublico;
    private BigDecimal restaurante;
    private BigDecimal comida;
    private BigDecimal gimnasio;
    private BigDecimal telefono;
    private BigDecimal seguroSalud;
    private BigDecimal seguroHogar;
    private BigDecimal seguroCoche;
    private BigDecimal otrosPrestamos;
    private BigDecimal otrosGastos;
    private BigDecimal inversiones;
    private BigDecimal viajes;
    private String comentario;

    private BigDecimal totalSpent;

    private BigDecimal ingresos;

    public Long getId() {
        return id;
    }

    public BigDecimal getIngresos() {
        return ingresos;
    }

    public void setIngresos(BigDecimal ingresos) {
        this.ingresos = ingresos;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getMesAnio() {
        return mesAnio;
    }

    public void setMesAnio(LocalDate mesAnio) {
        this.mesAnio = mesAnio;
    }

    public BigDecimal getHipoteca() {
        return hipoteca;
    }

    public void setHipoteca(BigDecimal hipoteca) {
        this.hipoteca = hipoteca;
    }

    public BigDecimal getAlquiler() {
        return alquiler;
    }

    public void setAlquiler(BigDecimal alquiler) {
        this.alquiler = alquiler;
    }

    public BigDecimal getLuz() {
        return luz;
    }

    public void setLuz(BigDecimal luz) {
        this.luz = luz;
    }

    public BigDecimal getAgua() {
        return agua;
    }

    public void setAgua(BigDecimal agua) {
        this.agua = agua;
    }

    public BigDecimal getWifi() {
        return wifi;
    }

    public void setWifi(BigDecimal wifi) {
        this.wifi = wifi;
    }

    public BigDecimal getGas() {
        return gas;
    }

    public void setGas(BigDecimal gas) {
        this.gas = gas;
    }

    public BigDecimal getGasolina() {
        return gasolina;
    }

    public void setGasolina(BigDecimal gasolina) {
        this.gasolina = gasolina;
    }

    public BigDecimal getTransportePublico() {
        return transportePublico;
    }

    public void setTransportePublico(BigDecimal transportePublico) {
        this.transportePublico = transportePublico;
    }

    public BigDecimal getRestaurante() {
        return restaurante;
    }

    public void setRestaurante(BigDecimal restaurante) {
        this.restaurante = restaurante;
    }

    public BigDecimal getComida() {
        return comida;
    }

    public void setComida(BigDecimal comida) {
        this.comida = comida;
    }

    public BigDecimal getGimnasio() {
        return gimnasio;
    }

    public void setGimnasio(BigDecimal gimnasio) {
        this.gimnasio = gimnasio;
    }

    public BigDecimal getTelefono() {
        return telefono;
    }

    public void setTelefono(BigDecimal telefono) {
        this.telefono = telefono;
    }

    public BigDecimal getSeguroSalud() {
        return seguroSalud;
    }

    public void setSeguroSalud(BigDecimal seguroSalud) {
        this.seguroSalud = seguroSalud;
    }

    public BigDecimal getSeguroHogar() {
        return seguroHogar;
    }

    public void setSeguroHogar(BigDecimal seguroHogar) {
        this.seguroHogar = seguroHogar;
    }

    public BigDecimal getSeguroCoche() {
        return seguroCoche;
    }

    public void setSeguroCoche(BigDecimal seguroCoche) {
        this.seguroCoche = seguroCoche;
    }

    public BigDecimal getOtrosPrestamos() {
        return otrosPrestamos;
    }

    public void setOtrosPrestamos(BigDecimal otrosPrestamos) {
        this.otrosPrestamos = otrosPrestamos;
    }

    public BigDecimal getOtrosGastos() {
        return otrosGastos;
    }

    public void setOtrosGastos(BigDecimal otrosGastos) {
        this.otrosGastos = otrosGastos;
    }

    public BigDecimal getInversiones() {
        return inversiones;
    }

    public void setInversiones(BigDecimal inversiones) {
        this.inversiones = inversiones;
    }

    public BigDecimal getViajes() {
        return viajes;
    }

    public void setViajes(BigDecimal viajes) {
        this.viajes = viajes;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(BigDecimal totalSpent) {
        this.totalSpent = totalSpent;
    }
}