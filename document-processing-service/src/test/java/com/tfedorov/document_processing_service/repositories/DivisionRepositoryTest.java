package com.tfedorov.document_processing_service.repositories;

import com.tfedorov.document_processing_service.model.Division;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
				classes = DivisionRepository.class)
		},
	properties = {
		"spring.datasource.url=jdbc:h2:mem:DOC_PROCESSING;MODE=MariaDB;INIT=CREATE SCHEMA IF NOT EXISTS 'DOC_PROCESSING'",
		"spring.jpa.hibernate.dialect=org.hibernate.dialect.MariaDBDialect",
		"spring.jpa.hibernate.default_schema=doc-processing",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
public class DivisionRepositoryTest {
	
	@Autowired
	private DivisionRepository divisionRepository;

	@Autowired
	private TestEntityManager entityManager;

	@BeforeEach
	public void prepareTest() {
		Division validDiv = new Division(null, "FULL NAME", "Тест GUI", LocalDate.now().minusDays(1), LocalDate.now().plusDays(30));
		Division futureDiv = new Division(null, "FULL", "Будущий GUI", LocalDate.now().plusDays(31), LocalDate.now().plusDays(60));
		Division expiredDiv = new Division(null, "FULL", "Истекший GUI", LocalDate.now().minusDays(31), LocalDate.now().minusDays(2));

		entityManager.persist(validDiv);
		entityManager.persist(futureDiv);
		entityManager.persist(expiredDiv);
		entityManager.flush();
		entityManager.clear();
	}
	
	@Test
	public void findAllAvailableForGuiValidTest() {
		List<Division> divisions = divisionRepository.findAllAvailableForGui();

		Assertions.assertEquals(1, divisions.size());
		Assertions.assertEquals("Тест GUI", divisions.get(0).getGuiName());
		Assertions.assertEquals("FULL NAME", divisions.get(0).getName());
	}
	
	
}
