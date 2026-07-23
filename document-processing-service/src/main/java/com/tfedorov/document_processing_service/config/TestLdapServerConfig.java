package com.tfedorov.document_processing_service.config;

import java.net.InetAddress;
import java.net.URI;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;

import com.unboundid.ldap.listener.InMemoryDirectoryServer;
import com.unboundid.ldap.listener.InMemoryDirectoryServerConfig;
import com.unboundid.ldap.listener.InMemoryListenerConfig;
import com.unboundid.ldif.LDIFReader;

@Configuration
@Profile("test")
public class TestLdapServerConfig {

    @Bean(destroyMethod = "close")
    public InMemoryDirectoryServer embeddedLdapServer(LdapProperties ldapProperties) throws Exception {

        URI ldapUri = URI.create(ldapProperties.getUrl());

        InMemoryDirectoryServerConfig config = new InMemoryDirectoryServerConfig(ldapProperties.getBase());

        config.setListenerConfigs(
                InMemoryListenerConfig.createLDAPConfig(
                        "LDAP",
                        InetAddress.getByName(ldapUri.getHost()),
                        ldapUri.getPort(),
                        null
                )
        );

        InMemoryDirectoryServer server = new InMemoryDirectoryServer(config);

        ClassPathResource ldifResource = new ClassPathResource("ldap/users.ldif");

        try (LDIFReader ldifReader = new LDIFReader(ldifResource.getInputStream())) {
            server.importFromLDIF(true, ldifReader);
        }

        server.startListening();

        return server;
    }
}