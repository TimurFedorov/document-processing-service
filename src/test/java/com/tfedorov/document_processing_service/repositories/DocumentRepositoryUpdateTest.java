package com.tfedorov.document_processing_service.repositories;

import com.tfedorov.document_processing_service.model.Division;
import com.tfedorov.document_processing_service.model.Document;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

import java.time.LocalDate;
import java.util.List;

@DataJpaTest(
		includeFilters = {
			@ComponentScan.Filter(
				type = FilterType.ASSIGNABLE_TYPE,
				classes = DocumentRepository.class),
			@ComponentScan.Filter(
				type = FilterType.ASSIGNABLE_TYPE,
				classes = DivisionRepository.class)
		},
	properties = {
			"spring.datasource.url=jdbc:h2:mem:DOC_PROCESSING;MODE=MariaDB;INIT=CREATE SCHEMA IF NOT EXISTS 'DOC_PROCESSING'",
			"spring.jpa.hibernate.dialect=org.hibernate.dialect.MariaDBDialect",
			"spring.jpa.hibernate.default_schema=DOC_PROCESSING",
			"spring.jpa.hibernate.ddl-auto=create-drop"
})
public class DocumentRepositoryUpdateTest {

	@Autowired
	private DocumentRepository documentRepository;

	@Autowired
	private TestEntityManager entityManager;
	
	private Long docId1;
	private Long docId2;

	@BeforeEach
	public void prepareTest() {
		Division division = createAndSaveDivision();

		Document doc1 = new Document(
				null,
				"123456",
				division,
				"123456789",
				"1234",
				"123456",
				"Иванов Иван Иванович",
				LocalDate.of(1980, 6, 1),
				LocalDate.now(),
				LocalDate.now().plusDays(10),
				true
		);

		Document doc2 = new Document(
				null,
				"1234567",
				division,
				"0123456789",
				"1111",
				"654321",
				"Петров Петр Петрович",
				LocalDate.of(1985, 5, 5),
				LocalDate.now(),
				LocalDate.now().plusDays(10),
				true
		);

		entityManager.persist(doc1);
		entityManager.persist(doc2);
		entityManager.flush();
		entityManager.clear();

		docId1 = doc1.getId();
		docId2 = doc2.getId();
		
		Assertions.assertEquals(2, documentRepository.count());
	}

	@Test
	public void deactivateDocumentsByIdsTest() {
		int updatedRows = documentRepository.deactivateDocumentsByIds(List.of(docId1));

		entityManager.clear();/*Нужно очистить контекст от сущностей, которые лежат в 1-м уровне кэша*/

		Assertions.assertEquals(1, updatedRows);

		Document updatedDoc = documentRepository.findById(docId1).orElseThrow();
		Assertions.assertFalse(updatedDoc.getIsActive());

		Document notUpdatedDoc = documentRepository.findById(docId2).orElseThrow();
		Assertions.assertTrue(notUpdatedDoc.getIsActive());
	}

	private Division createAndSaveDivision() {
		Division division = new Division(null, "FULL NAME", "Тест GUI", LocalDate.now().minusDays(1), LocalDate.now().plusDays(30));
		entityManager.persist(division);
		return division;
	}
}
