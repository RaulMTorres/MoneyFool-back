package com.MoneyFool.project.model;

import com.MoneyFool.project.model.MyUserEntity;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "gastos")
@Data
public class Spent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private MyUserEntity user;

    @Column(name = "mes_anio", nullable = false)
    private LocalDate mesAnio;
    private BigDecimal hipoteca;
    private BigDecimal alquiler;
    private BigDecimal luz;
    private BigDecimal agua;
    private BigDecimal wifi;
    private BigDecimal gas;
    private BigDecimal gasolina;
    private BigDecimal ingresos;

    @Column(name = "transporte_publico")
    private BigDecimal transportePublico;

    private BigDecimal restaurante;
    private BigDecimal comida;
    private BigDecimal gimnasio;
    private BigDecimal telefono;

    @Column(name = "seguro_salud")
    private BigDecimal seguroSalud;

    @Column(name = "seguro_hogar")
    private BigDecimal seguroHogar;

    @Column(name = "seguro_coche")
    private BigDecimal seguroCoche;

    @Column(name = "otros_prestamos")
    private BigDecimal otrosPrestamos;

    @Column(name = "otros_gastos")
    private BigDecimal otrosGastos;

    @Column(columnDefinition = "TEXT")
    private String comentario;
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private MyUserEntity createdBy;

    private BigDecimal inversiones;

    private BigDecimal viajes;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MyUserEntity getUser() { return user; }
    public void setUser(MyUserEntity user) { this.user = user; }

    public LocalDate getMesAnio() { return mesAnio; }
    public void setMesAnio(LocalDate mesAnio) { this.mesAnio = mesAnio; }

    public BigDecimal getHipoteca() { return hipoteca; }
    public void setHipoteca(BigDecimal hipoteca) { this.hipoteca = hipoteca; }

    public BigDecimal getLuz() { return luz; }
    public void setLuz(BigDecimal luz) { this.luz = luz; }

    public BigDecimal getAgua() { return agua; }
    public void setAgua(BigDecimal agua) { this.agua = agua; }

    public BigDecimal getGas() { return gas; }
    public void setGas(BigDecimal gas) { this.gas = gas; }

    public BigDecimal getGasolina() { return gasolina; }
    public void setGasolina(BigDecimal gasolina) { this.gasolina = gasolina; }

    public BigDecimal getWifi() { return wifi; }
    public void setWifi(BigDecimal wifi) { this.wifi = wifi; }
    public BigDecimal getRestaurante() { return restaurante; }
    public void setRestaurante(BigDecimal restaurante) { this.restaurante = restaurante; }
    public BigDecimal getComida() { return comida; }
    public void setComida(BigDecimal comida) { this.comida = comida; }

    public BigDecimal getSeguroSalud() {
        return seguroSalud;
    }

    public void setSeguroSalud(BigDecimal seguroSalud) {
        this.seguroSalud = seguroSalud;
    }

    // Getters y Setters para Seguro Hogar
    public BigDecimal getSeguroHogar() {
        return seguroHogar;
    }

    public void setSeguroHogar(BigDecimal seguroHogar) {
        this.seguroHogar = seguroHogar;
    }

    public BigDecimal getIngresos() {
        return ingresos;
    }

    public void setIngresos(BigDecimal ingresos) {
        this.ingresos = ingresos;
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

    // Getters y Setters para Otros Gastos
    public BigDecimal getOtrosGastos() {
        return otrosGastos;
    }

    public void setOtrosGastos(BigDecimal otrosGastos) {
        this.otrosGastos = otrosGastos;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public MyUserEntity getCreatedBy() { return createdBy; }
    public void setCreatedBy(MyUserEntity createdBy) { this.createdBy = createdBy; }

    public BigDecimal getInversiones() { return inversiones;}
    public void setInversiones (BigDecimal inversiones ){ this.inversiones = inversiones;}

    public BigDecimal getViajes() { return viajes;}
    public void setViajes (BigDecimal viajes ){ this.viajes = viajes;}

    public BigDecimal getAlquiler() { return alquiler;}
    public void setAlquiler (BigDecimal alquiler ){ this.alquiler = alquiler;}

    public BigDecimal getTelefono() { return telefono;}
    public void setTelefono (BigDecimal telefono ){ this.telefono = telefono;}

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public BigDecimal getGimnasio() { return gimnasio;}
    public void setGimnasio (BigDecimal gimnasio ){ this.gimnasio = gimnasio;}
    public BigDecimal getTransportePublico() { return transportePublico;}
    public void setTransportePublico (BigDecimal transportePublico ){ this.transportePublico = transportePublico;}
}