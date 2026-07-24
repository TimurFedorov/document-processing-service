[English](README.en.md) | [Русский](README.md)

# Document Processing Service

A Spring Boot application for validating, activating, and deactivating documents supplied through Excel registries.

The service provides a web interface for uploading activation and deactivation registries, validates their structure and business rules, persists valid documents in PostgreSQL, and records document status changes in history.

## Use cases

The application can be used as a foundation for systems that process documents in batches and manage their lifecycle.

Possible use cases include:

- issuing and revoking employee powers of attorney;
- issuing and cancelling access passes;
- activating and deactivating certificates and identity documents;
- managing temporary permissions and access rights;
- processing HR and internal administrative documents;
- importing registry data during migrations between information systems.

The business domain can be changed without redesigning the core workflow: uploading an Excel registry, validating its data, saving the result, recording status history, and generating an error report.

## Features

- Upload activation and deactivation Excel registries
- Validate individual fields and cross-row business rules
- Detect duplicate document numbers, logins, and passport data
- Activate and deactivate documents in batches
- Store document status history
- Generate Excel reports with processing results
- Authenticate users through LDAP
- Run an embedded UnboundID LDAP server with the `test` profile
- Cache available divisions with Ehcache
- Provide a healthcheck through Spring Boot Actuator
- Support JMX monitoring
- Run directly on Windows or in a Docker container on Linux

## Interface

<table>
  <tr>
    <th>Authentication</th>
    <th>Main page</th>
  </tr>
  <tr>
    <td>
      <img src="docs/images/auth_screen.png"
           alt="Authentication page"
           width="450">
    </td>
    <td>
      <img src="docs/images/main_screen.png"
           alt="Main page"
           width="450">
    </td>
  </tr>

  <tr>
    <th>Registry upload</th>
    <th>Processing result</th>
  </tr>
  <tr>
    <td>
      <img src="docs/images/load_screen.png"
           alt="Registry upload"
           width="450">
    </td>
    <td>
      <img src="docs/images/successful_screen.png"
           alt="Successful registry processing"
           width="450">
    </td>
  </tr>

  <tr>
    <th colspan="2">Registry processing result with validation errors</th>
  </tr>
  <tr>
    <td colspan="2" align="center">
      <img src="docs/images/unsuccessful_screen.png"
           alt="Registry processing result with validation errors"
           width="450">
    </td>
  </tr>
</table>

## Technology stack

- Java 21
- Spring Boot 3.5.12
- Spring MVC and Thymeleaf
- Spring Security and LDAP
- Spring Data JPA and Hibernate
- PostgreSQL
- H2 for repository tests
- Apache POI 5.2.5
- Ehcache
- Log4j 2
- Maven
- JUnit 5 and Mockito
- Docker and Docker Compose

## Requirements

For a local launch:

- JDK 21
- Maven 3.9+
- PostgreSQL
- SMTP server for email notifications (optional)

For a container launch:

- Docker Engine with Docker Compose

The database schema must already exist because the application uses:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

## Configuration

The application reads its configuration from environment variables.

| Variable | Purpose | Windows example |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `test` |
| `DOCUMENT_PROCESSING_DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/document_processing` |
| `DOCUMENT_PROCESSING_DB_USERNAME` | Database username | `document_processing_user` |
| `DOCUMENT_PROCESSING_DB_PASSWORD` | Database password | `document_processing_password` |
| `DOCUMENT_PROCESSING_LOG_PATH` | Base log directory | `D:\logs` |
| `SUPPORT_EMAIL_ADDRESS` | Support email address | `developer@example.com` |
| `SMTP_HOST` | SMTP server host | `localhost` |
| `SMTP_PORT` | SMTP server port | `1025` |
| `MAIL_FROM` | Sender email address | `noreply@example.com` |
| `LDAP_URL` | LDAP server URL | `ldap://localhost:8389` |
| `LDAP_BASE` | LDAP base DN | `dc=example,dc=com` |
| `LDAP_USER_DN_PATTERN` | Relative user DN pattern | `uid={0},ou=people` |

An example Windows configuration is available in:

```text
src/main/resources/setenvexample.bat
```

After running a script that uses `setx`, close and reopen the terminal or IntelliJ IDEA.

## Local launch

Set the required environment variables and prepare the PostgreSQL database, then run:

```bash
mvn clean test
mvn spring-boot:run
```

Alternatively, build the executable JAR:

```bash
mvn clean package
```

and run the generated Windows script from the `target` directory:

```bat
run_document_processing_service.bat
```

The application is available at:

```text
http://localhost:8451/processing-service
```

## Test LDAP account

When the `test` profile is active, the application starts an embedded UnboundID LDAP server and imports entries from:

```text
src/main/resources/ldap/users.ldif
```

Default test credentials:

```text
Username: testUser
Password: password
```

The embedded LDAP server is intended only for development and testing. Production environments should provide a real LDAP or Active Directory URL through environment variables.

## Docker deployment

Deployment files are stored in:

```text
deploy_scripts/
```

During the Maven build, they are copied and filtered into `target`:

```text
target/
├── document-processing-service-<version>.jar
├── Dockerfile
├── docker-compose.yml
├── run_document_processing_service.bat
└── stop_start.sh
```

The `stop_start.sh` script expects the files to be deployed on Linux in:

```text
/opt/document-processing-service
```

After copying the contents of `target`, run:

```bash
chmod +x stop_start.sh
./stop_start.sh
```

The script:

1. Builds a versioned Docker image.
2. Stops and removes the previous application container.
3. Starts the new container through Docker Compose.
4. Waits for the container healthcheck to pass.

## Logs

The base log directory is configured through:

```text
DOCUMENT_PROCESSING_LOG_PATH
```

The final path is constructed by:

```properties
logs.path=${DOCUMENT_PROCESSING_LOG_PATH}/processing-service
```

For example, with:

```text
DOCUMENT_PROCESSING_LOG_PATH=/opt/document-processing-service/logs
```

logs are written to:

```text
/opt/document-processing-service/logs/processing-service
```

## Healthcheck

Spring Boot Actuator endpoint:

```text
http://localhost:8451/processing-service/actuator/health
```

Expected response:

```json
{"status":"UP"}
```

## JMX

JMX monitoring is enabled on port:

```text
9451
```

JMX authentication is disabled in the current Docker configuration. Expose this port only in a trusted environment. Enable authentication before allowing access from an external network.

## Testing

Run all tests with:

```bash
mvn clean test
```

The test suite includes:

- field validator tests
- registry-level validator tests
- service tests with Mockito
- repository tests with H2
- MVC controller tests
- Spring Security access tests

## Registry examples

Ready-to-use examples of correctly completed registries are available in:

```text
src/test/resources/excel/validActiveRegistry.xlsx
src/test/resources/excel/validDeactiveRegistry.xlsx
```

Activation registry example:

<p align="center">
  <img src="docs/images/registry_activate_screen.png"
       alt="Activation registry example"
       height="100">
</p>

Deactivation registry example:

<p align="center">
  <img src="docs/images/registry_deactivate_screen.png"
       alt="Deactivation registry example"
       height="100">
</p>
