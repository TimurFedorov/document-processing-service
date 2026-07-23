package com.tfedorov.document_processing_service.repositories;

import com.tfedorov.document_processing_service.model.Division;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DivisionRepository extends JpaRepository<Division, Short>{
   
	@Query(value = """
			    select op
			    from Division op
			    where op.guiName is not null
			      and CURRENT_TIMESTAMP BETWEEN op.startDate AND op.expiryDate
			    order by op.guiName
			""")
	List<Division> findAllAvailableForGui();
}
