setx SPRING_PROFILES_ACTIVE "test"

setx DOCUMENT_PROCESSING_DB_URL "jdbc:postgresql://localhost:5432/document_processing"
setx DOCUMENT_PROCESSING_DB_USERNAME "document_processing_user"
setx DOCUMENT_PROCESSING_DB_PASSWORD "document_processing_password"

setx DOCUMENT_PROCESSING_LOG_PATH "D:\logs"

setx SUPPORT_EMAIL_ADDRESS "developer@example.com"

setx SMTP_HOST "localhost"
setx SMTP_PORT "1025"
setx MAIL_FROM "noreply@example.com"

setx LDAP_URL "ldap://localhost:8389"
setx LDAP_BASE "dc=example,dc=com"
setx LDAP_USER_DN_PATTERN "uid={0},ou=people"

setx DOCUMENT_PROCESSING_ENV_FILE ".\document_processing_service.env"

echo Close and reopen the command prompt before running the application.
pause