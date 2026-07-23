package com.tfedorov.document_processing_service.repositories;

import com.tfedorov.document_processing_service.model.DocumentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentHistoryRepository extends JpaRepository<DocumentHistory, Long>{

}
