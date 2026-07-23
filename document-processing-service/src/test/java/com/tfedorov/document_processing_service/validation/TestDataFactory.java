package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.model.Division;
import com.tfedorov.document_processing_service.model.Document;

import java.time.LocalDate;

public final class TestDataFactory {

    private TestDataFactory() {
    }
    public static Document getValidDocument() {
    	return new Document(
				null, 										  	 //id
				"123456",                   				 		 // docNumber
				new Division(),        								 // Division
				"123456789",           						         // login
    	        "1234",                     						 // passportSeries
    	        "123456",                    						 // passportNumber
				"Иванов Иван Иванович",      						 // fullName
    	        LocalDate.of(1980, 6, 1),    	 // birthDate
    	        LocalDate.now(),             						 // startDate
    	        LocalDate.now().plusWeeks(2),             // expiryDate
    	        true                         						 // isActive
    	);
    }
}
