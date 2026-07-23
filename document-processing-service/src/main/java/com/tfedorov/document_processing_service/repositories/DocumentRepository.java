package com.tfedorov.document_processing_service.repositories;

import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.dto.Passport;
import com.tfedorov.document_processing_service.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Set;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

	@Query(value = """
			   SELECT doc.login
			   FROM Document doc
			   WHERE doc.login IN (?1)
			   AND doc.isActive = true
			""")
	Set<String> findAllActiveLogins(Collection<String> logins);

	@Query(value = """
			SELECT new com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO(
				doc.id,
			    doc.docNumber,
			    doc.login
			)
			FROM Document doc
			WHERE doc.docNumber IN (?1)
			AND doc.isActive = true
			""")
	Set<DeactivationDocumentDTO> findAllActiveDeactivationDocsByDocNumbers(Collection<String> docNumbers);

	@Query(value = """
			SELECT doc.docNumber
			FROM Document doc
			WHERE doc.docNumber IN (?1)
			""")
	Set<String> findAllDocNumber(Collection<String> docNumbers);

	@Modifying
	@Query(value = """
			    update Document d
			    set d.isActive = false
			    where d.id in (?1)
			""")
	int deactivateDocumentsByIds(Collection<Long> ids);

	@Query(value = """
			SELECT new com.tfedorov.document_processing_service.dto.Passport(
			    d.passportSeries,
			    d.passportNumber
			)
			FROM Document d
			WHERE d.passportNumber IN (?1)
			AND d.isActive = true
			""")
	Set<Passport> findAllActivePassportsByNumbers(Collection<String> passportNumbers);
}
