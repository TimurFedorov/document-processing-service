package com.tfedorov.document_processing_service.model;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Access(AccessType.FIELD)
@Table(name="division")
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Division implements Serializable {

    private static final long serialVersionUID = -7356358542847280170L;

    @Id
    @Column(name="id", nullable=false, updatable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Short id;

    @NotBlank(message = "Не указано название подразделения.")
    @Column(name="name", length=100, nullable=false, updatable = false)
    private String name;

    /**  Название подразделения в GUI. Если не должен отображаться-указываем NULL */
    @Column(name="gui_name", length=50, nullable=true, updatable = false)
    private String guiName;

    @NotNull
    @Column(name="start_date", nullable=false, updatable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name="expiry_date", nullable=false, updatable = false)
    private LocalDate expiryDate;

}
