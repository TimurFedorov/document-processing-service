package com.tfedorov.document_processing_service.web;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedList;
import java.util.List;

@Getter
@Setter
public class Registry<T extends AbstractRegistryRow> {

	private List<T> correctRows = new LinkedList<>();
	private List<T> badRows = new LinkedList<>();
}
