package com.tfedorov.document_processing_service.web;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedList;
import java.util.List;

@Getter
@Setter
public abstract class AbstractRegistryRow {

	private List<String> errors = new LinkedList<>();
}
