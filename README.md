[English](README.en.md) | [Русский](README.md)

# Document Processing Service

Spring Boot-приложение для проверки, активации и деактивации документов, передаваемых в Excel-реестрах.

Сервис предоставляет веб-интерфейс для загрузки реестров активации и деактивации, проверяет их структуру и бизнес-правила, сохраняет корректные документы в PostgreSQL и записывает историю изменения статусов.

## Варианты применения

Приложение можно использовать как основу для систем пакетной обработки и учёта жизненного цикла документов.

Возможные варианты применения:

- выпуск и отзыв доверенностей сотрудников;
- оформление и аннулирование пропусков;
- активация и деактивация удостоверений и сертификатов;
- управление временными разрешениями и доступами;
- обработка кадровых или внутренних организационных документов;
- загрузка данных из реестров при миграции между информационными системами.

Предметная область может быть изменена без переработки основного процесса: загрузка Excel-реестра, валидация данных, сохранение результата, ведение истории и формирование отчёта об ошибках.

## Возможности

- Загрузка Excel-реестров активации и деактивации
- Проверка отдельных полей и межстрочных бизнес-правил
- Поиск дубликатов номеров документов, логинов и паспортных данных
- Пакетная активация и деактивация документов
- Хранение истории изменения статусов
- Формирование Excel-отчётов с результатами обработки
- Аутентификация пользователей через LDAP
- Запуск embedded LDAP на UnboundID в профиле `test`
- Кеширование доступных подразделений через Ehcache
- Healthcheck через Spring Boot Actuator
- Мониторинг через JMX
- Запуск непосредственно в Windows или в Docker-контейнере на Linux

## Интерфейс

<table>
  <tr>
    <th>Авторизация</th>
    <th>Главная страница</th>
  </tr>
  <tr>
    <td>
      <img src="docs/images/auth_screen.png"
           alt="Страница авторизации"
           width="450">
    </td>
    <td>
      <img src="docs/images/main_screen.png"
           alt="Главная страница"
           width="450">
    </td>
  </tr>

  <tr>
    <th>Загрузка реестра</th>
    <th>Результат обработки</th>
  </tr>
  <tr>
    <td>
      <img src="docs/images/load_screen.png"
           alt="Загрузка реестра"
           width="450">
    </td>
    <td>
      <img src="docs/images/successful_screen.png"
           alt="Успешная обработка реестра"
           width="450">
    </td>
  </tr>

  <tr>
    <th colspan="2">Результат обработки реестра с ошибками</th>
  </tr>
  <tr>
    <td colspan="2" align="center">
      <img src="docs/images/unsuccessful_screen.png"
           alt="Результат обработки реестра с ошибками"
           width="450">
    </td>
  </tr>
</table>

## Стек

- Java 21
- Spring Boot 3.5.12
- Spring MVC и Thymeleaf
- Spring Security и LDAP
- Spring Data JPA и Hibernate
- PostgreSQL
- H2 для тестов репозиториев
- Apache POI 5.2.5
- Ehcache
- Log4j 2
- Maven
- Junit 5 и Mockito
- Docker и Docker Compose

## Требования

Для локального запуска:

- JDK 21
- Maven 3.9+
- PostgreSQL
- SMTP-сервер для отправки уведомлений (не обязателен)

Для запуска в контейнере:

- Docker Engine с Docker Compose

Схема базы данных должна быть создана заранее, поскольку приложение использует:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

## Настройка

Приложение получает настройки из переменных окружения.

| Переменная | Назначение | Пример для Windows |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Активный профиль Spring | `test` |
| `DOCUMENT_PROCESSING_DB_URL` | JDBC URL PostgreSQL | `jdbc:postgresql://localhost:5432/document_processing` |
| `DOCUMENT_PROCESSING_DB_USERNAME` | Пользователь БД | `document_processing_user` |
| `DOCUMENT_PROCESSING_DB_PASSWORD` | Пароль пользователя БД | `document_processing_password` |
| `DOCUMENT_PROCESSING_LOG_PATH` | Базовый каталог логов | `D:\logs` |
| `SUPPORT_EMAIL_ADDRESS` | Адрес службы поддержки | `developer@example.com` |
| `SMTP_HOST` | Адрес SMTP-сервера | `localhost` |
| `SMTP_PORT` | Порт SMTP-сервера | `1025` |
| `MAIL_FROM` | Адрес отправителя | `noreply@example.com` |
| `LDAP_URL` | URL LDAP-сервера | `ldap://localhost:8389` |
| `LDAP_BASE` | Базовый DN LDAP | `dc=example,dc=com` |
| `LDAP_USER_DN_PATTERN` | Относительный DN пользователя | `uid={0},ou=people` |

Пример настройки Windows находится в файле:

```text
src/main/resources/setenvexample.bat
```

После запуска скрипта с командами `setx` необходимо закрыть и заново открыть терминал или IntelliJ IDEA.

## Локальный запуск

Установите необходимые переменные окружения и подготовьте базу PostgreSQL, затем выполните:

```bash
mvn clean test
mvn spring-boot:run
```

Либо соберите исполняемый JAR:

```bash
mvn clean package
```

и запустите созданный Windows-скрипт из каталога `target`:

```bat
run_document_processing_service.bat
```

Приложение будет доступно по адресу:

```text
http://localhost:8451/processing-service
```

## Тестовая учётная запись LDAP

При активном профиле `test` приложение запускает embedded LDAP-сервер UnboundID и загружает записи из:

```text
src/main/resources/ldap/users.ldif
```

Тестовые данные для входа:

```text
Логин: testUser
Пароль: password
```

Embedded LDAP предназначен только для разработки и тестирования. В production URL настоящего LDAP или Active Directory передаётся через переменные окружения.

## Развёртывание в Docker

Файлы развёртывания хранятся в:

```text
deploy_scripts/
```

Во время Maven-сборки они копируются с фильтрацией в `target`:

```text
target/
├── document-processing-service-<version>.jar
├── Dockerfile
├── docker-compose.yml
├── run_document_processing_service.bat
└── stop_start.sh
```

Скрипт `stop_start.sh` ожидает размещение файлов на Linux в каталоге:

```text
/opt/document-processing-service
```

После копирования содержимого `target` выполните:

```bash
chmod +x stop_start.sh
./stop_start.sh
```

Скрипт:

1. Собирает версионный Docker-образ.
2. Останавливает и удаляет предыдущий контейнер приложения.
3. Запускает новый контейнер через Docker Compose.
4. Ожидает успешного прохождения healthcheck.

## Логи

Базовый каталог логов задаётся переменной окружения:

```text
DOCUMENT_PROCESSING_LOG_PATH
```

Итоговый путь формируется настройкой:

```properties
logs.path=${DOCUMENT_PROCESSING_LOG_PATH}/processing-service
```

Например, если указано:

```text
DOCUMENT_PROCESSING_LOG_PATH=/opt/document-processing-service/logs
```

логи будут записываться в:

```text
/opt/document-processing-service/logs/processing-service
```

## Healthcheck

Endpoint Spring Boot Actuator:

```text
http://localhost:8451/processing-service/actuator/health
```

Ожидаемый ответ:

```json
{"status":"UP"}
```

## JMX

Для мониторинга приложения включён JMX на порту:

```text
9451
```

В текущей Docker-конфигурации аутентификация JMX отключена. Открывать этот порт следует только в доверенной среде. Перед предоставлением доступа из внешней сети необходимо включить аутентификацию.

## Тестирование

Запуск всех тестов:

```bash
mvn clean test
```

Набор тестов включает:

- тесты валидаторов полей
- тесты валидаторов реестров
- тесты сервисов с Mockito
- тесты репозиториев с H2
- MVC-тесты контроллеров
- тесты правил доступа Spring Security

## Примеры реестров

Готовые примеры корректно заполненных реестров находятся в:

```text
src/test/resources/excel/validActiveRegistry.xlsx
src/test/resources/excel/validDeactiveRegistry.xlsx
```

Пример заполнения реестра активации:

<p align="center">
  <img src="docs/images/registry_activate_screen.png"
       alt="Пример реестра активации"
       height="100">
</p>

Пример заполнения реестра деактивации:
<p align="center">
  <img src="docs/images/registry_deactivate_screen.png"
       alt="Пример реестра деактивации"
       height="100">
</p>