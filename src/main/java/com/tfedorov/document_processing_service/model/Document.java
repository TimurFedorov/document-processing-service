package com.tfedorov.document_processing_service.model;

import com.tfedorov.document_processing_service.validation.fields.DocumentNumberPattern;
import com.tfedorov.document_processing_service.validation.fields.ExpiryDateIsAfterStartDate;
import com.tfedorov.document_processing_service.validation.fields.FullNamePattern;
import com.tfedorov.document_processing_service.validation.fields.LocalDateInRange;
import com.tfedorov.document_processing_service.validation.fields.LoginPattern;
import com.tfedorov.document_processing_service.validation.fields.PassportNumberPattern;
import com.tfedorov.document_processing_service.validation.fields.PassportSeriesPattern;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Access(AccessType.FIELD)
@Table(name = "document", uniqueConstraints = {
                @UniqueConstraint(columnNames = {"doc_number"})
})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ExpiryDateIsAfterStartDate
public class Document implements Serializable {

        private static final long serialVersionUID = -3302185039665842L;

        @Id
        @GeneratedValue(strategy= GenerationType.IDENTITY)
        @Column(name="id", nullable=false, updatable=false)
        private Long id;

        @NotBlank(message = "Не указан номер документа.")
        @DocumentNumberPattern
        @Column(name="doc_number", nullable=false, updatable=false)
        private String docNumber;

        @NotNull(message = "Не указано подразделение.")
        @ManyToOne(fetch = FetchType.LAZY, optional=false)
        @JoinColumn(name = "division_id", referencedColumnName = "id", nullable=false)
        private Division division;

        @NotBlank(message = "Не указан логин сотрудника торговой точки.")
        @LoginPattern
        @Column(name="login", nullable=false, length=30, updatable=false)
        private String login;

        @NotBlank(message = "Не указана серия паспорта.")
        @PassportSeriesPattern
        @Column(name = "passport_series", nullable=false, length=4, updatable=false)
        private String passportSeries;

        @NotBlank(message = "Не указан номер паспорта")
        @PassportNumberPattern
        @Column(name = "passport_number", nullable=false, length=6, updatable=false)
        private String passportNumber;

        @NotBlank(message = "Не указано ФИО")
        @FullNamePattern
        @Column(name = "full_name", nullable=false, length=100, updatable=false)
        private String fullName;

        @NotNull(message = "Не указана дата рождения")
        @LocalDateInRange(minAge = 18, maxAge = 75, message = "Возраст должен быть в диапазоне от {minAge} до {maxAge} лет.")
        @Column(name = "birth_date", nullable=false, updatable=false)
        private LocalDate birthDate;

        @NotNull(message = "Не указана дата начала действия документа.")
        @Column(name="start_date", nullable=false, updatable=false)
        private LocalDate startDate;

        @NotNull(message = "Не указана дата окончания действия документа.")
        @Column(name="expiry_date", nullable=false, updatable=false)
        private LocalDate expiryDate;

        @NotNull(message = "Не указан флаг isActive.")
        @Column(name="is_active", nullable=false, updatable=true)
        private Boolean isActive;

}
