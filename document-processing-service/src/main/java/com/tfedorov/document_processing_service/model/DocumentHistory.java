package com.tfedorov.document_processing_service.model;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Immutable
@Access(AccessType.FIELD)
@Table(name = "document_history", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"document_id", "event_time"})
})
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class DocumentHistory implements Serializable {

    private static final long serialVersionUID = 8269674390356288901L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "event_time", nullable = false, updatable = false)
    @NotNull(message = "Не указана дата события.")
    private LocalDateTime eventTime;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", referencedColumnName = "id", nullable = false)
    private Document document;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 8, nullable = false, updatable = false)
    @NotNull(message = "Не указан статус.")
    private DocumentStatus status;

    /**
     * Логин менеджера, загрузившего реестр
     */
    @Column(name = "manager_login", length = 50, nullable = false, updatable = false)
    @NotBlank(message = "Не указан логин менеджера, загрузившего реестр.")
    private String managerLogin;

}

