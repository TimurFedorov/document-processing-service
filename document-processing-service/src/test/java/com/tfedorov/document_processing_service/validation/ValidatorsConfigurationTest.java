package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.validation.rows.activation.MassActivationRowFieldValueValidator;
import com.tfedorov.document_processing_service.validation.rows.activation.MassActiveLoginsValidator;
import com.tfedorov.document_processing_service.validation.rows.activation.MassActivePassportValidator;
import com.tfedorov.document_processing_service.validation.rows.activation.MassAlreadyExistsDocNumberValidator;
import com.tfedorov.document_processing_service.validation.rows.activation.MassDocNumberDuplicationValidator;
import com.tfedorov.document_processing_service.validation.rows.activation.MassLoginDuplicationValidator;
import com.tfedorov.document_processing_service.validation.rows.activation.MassPassportDuplicationValidator;
import com.tfedorov.document_processing_service.validation.rows.deactivation.MassDeactivationRowFieldValueValidator;
import com.tfedorov.document_processing_service.validation.rows.deactivation.MassDocumentForDeactivationValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class ValidatorsConfigurationTest {

    @Autowired
    private List<MassRowsValidator<ActivationRegistryRow>> activationValidators;
    @Autowired
    private List<MassRowsValidator<DeactivationRegistryRow>> deactivationValidators;

    @Test
    void shouldLoadActivationValidatorsInCorrectOrder() {
        Assertions.assertEquals(7,activationValidators.size());
        Assertions.assertInstanceOf(MassActivationRowFieldValueValidator.class, activationValidators.get(0));
        Assertions.assertInstanceOf(MassDocNumberDuplicationValidator.class, activationValidators.get(1));
        Assertions.assertInstanceOf(MassLoginDuplicationValidator.class, activationValidators.get(2));
        Assertions.assertInstanceOf(MassPassportDuplicationValidator.class, activationValidators.get(3));
        Assertions.assertInstanceOf(MassActiveLoginsValidator.class, activationValidators.get(4));
        Assertions.assertInstanceOf(MassActivePassportValidator.class, activationValidators.get(5));
        Assertions.assertInstanceOf(MassAlreadyExistsDocNumberValidator.class, activationValidators.get(6));
    }



    @Test
    void shouldLoadDeactivationValidatorsInCorrectOrder() {
        Assertions.assertEquals(2,deactivationValidators.size());
        Assertions.assertInstanceOf(MassDeactivationRowFieldValueValidator.class, deactivationValidators.get(0));
        Assertions.assertInstanceOf(MassDocumentForDeactivationValidator.class, deactivationValidators.get(1));
    }
}
