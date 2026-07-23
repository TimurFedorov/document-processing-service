package com.tfedorov.document_processing_service.dto;

import com.tfedorov.document_processing_service.validation.fields.DocumentNumberPattern;
import com.tfedorov.document_processing_service.validation.fields.LoginPattern;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DeactivationDocumentDTO {

    private Long id;

    @NotBlank(message = "Не указан номер документа.")
    @DocumentNumberPattern
    private String docNumber;

    @NotBlank(message = "Не указан логин сотрудника торговой точки.")
    @LoginPattern
    private String login;
}
