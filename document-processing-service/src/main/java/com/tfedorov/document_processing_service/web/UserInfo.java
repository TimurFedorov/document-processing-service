package com.tfedorov.document_processing_service.web;

import java.io.Serializable;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Getter
@Setter
@NoArgsConstructor
@Component
@SessionScope
public class UserInfo<T extends AbstractRegistryRow> implements Serializable {

	private static final long serialVersionUID = -4250755938475082509L;
	
	private List<T> badRows;
	private Integer correctRowsAmount;

}
