package com.tfedorov.document_processing_service.service.impl;

import com.tfedorov.document_processing_service.service.DivisionService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Map;

@Primary
@Service
@AllArgsConstructor
public class DivisionServiceCache implements DivisionService {
	
	@Qualifier("divisionServiceDb")
	private final DivisionService divisionServiceDb;

	@Override
    @Cacheable(value = "divisionsForGui")
	public Map<Short, String> getDivisionsForGui() {
		return divisionServiceDb.getDivisionsForGui();
	}
	
}
