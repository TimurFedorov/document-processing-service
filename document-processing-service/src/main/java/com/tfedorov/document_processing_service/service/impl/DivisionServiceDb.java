package com.tfedorov.document_processing_service.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import com.tfedorov.document_processing_service.model.Division;
import com.tfedorov.document_processing_service.service.DivisionService;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import com.tfedorov.document_processing_service.repositories.DivisionRepository;

@Service("divisionServiceDb")
@AllArgsConstructor
public class DivisionServiceDb implements DivisionService {

	private final DivisionRepository divisionRepository;

	@Override
    @Transactional(readOnly=true, timeout = 120)
	public Map<Short, String> getDivisionsForGui() {
		return divisionRepository.findAllAvailableForGui().stream().collect(
				Collectors.toMap(Division::getId,
						Division::getGuiName,
						(a, b) -> a, LinkedHashMap::new));
	}
	
}
