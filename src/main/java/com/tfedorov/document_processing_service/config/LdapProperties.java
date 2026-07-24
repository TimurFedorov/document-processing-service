package com.tfedorov.document_processing_service.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "ldap")
public class LdapProperties {

    private String url;
    private String base;
    private String userDnPattern;
}
