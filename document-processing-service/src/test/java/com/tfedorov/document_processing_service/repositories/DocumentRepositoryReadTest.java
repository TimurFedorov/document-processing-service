package com.tfedorov.document_processing_service.repositories;

import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.dto.Passport;
import com.tfedorov.document_processing_service.model.Division;
import com.tfedorov.document_processing_service.model.Document;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

import java.time.LocalDate;
import java.util.Set;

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
public class DocumentRepositoryReadTest {

	@Autowired
	private DocumentRepository documentRepository;

	@Autowired
	private TestEntityManager entityManager;
	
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

		Assertions.assertEquals(2, documentRepository.count());
	}

	@Test
	public void findAllActiveDeactivationDocsValidTest() {
		Set<String> docNums = Set.of("123456", "1234567", "not_exists_docNum");

		Set<DeactivationDocumentDTO> dTOs = documentRepository.findAllActiveDeactivationDocsByDocNumbers(docNums);

		Assertions.assertEquals(2, dTOs.size());
	}

	@Test
	public void findAllActiveDocNumberValidTest() {
		Set<String> docNums = Set.of("123456", "1234567", "not_exists_docNum");

		Set<String> result = documentRepository.findAllDocNumber(docNums);

		Assertions.assertEquals(2, result.size());
		Assertions.assertTrue(result.contains("123456"));
		Assertions.assertTrue(result.contains("1234567"));
	}

	@Test
	public void findAllActiveLoginsValidTest() {
		Set<String> logins = Set.of("123456789", "0123456789", "not_exists_login");

		Set<String> result = documentRepository.findAllActiveLogins(logins);

		Assertions.assertEquals(2, result.size());
		Assertions.assertTrue(result.contains("123456789"));
		Assertions.assertTrue(result.contains("0123456789"));
	}

	@Test
	public void findAllActivePassportsByNumbersValidTest() {
		Set<String> passportNumbers = Set.of( "123456", "654321", "not_exist");

		Set<Passport> result = documentRepository.findAllActivePassportsByNumbers(passportNumbers);

		Assertions.assertEquals(2, result.size());
		Assertions.assertTrue(result.contains(new Passport("1234", "123456")));
		Assertions.assertTrue(result.contains(new Passport("1111", "654321")));
	}

	private Division createAndSaveDivision() {
		Division division = new Division(null, "FULL NAME", "Тест GUI", LocalDate.now().minusDays(1), LocalDate.now().plusDays(30));
		entityManager.persist(division);
		return division;
	}
}