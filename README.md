# Лабораторная работа № 7. Получение JSON в приложениях

## Цель работы
Изучить способы взаимодействия с REST API из сторонних приложений на примере обмена данными в формате JSON между двумя Spring Boot приложениями (серверной частью с БД и клиентским веб-приложением на Thymeleaf).

## Архитектура проекта
- **Стек:** Java 17+, Spring Boot 3, Spring Web, Spring JDBC, Thymeleaf, Jackson, `java.net.http.HttpClient`, Spring `RestClient`, Maven.
- **СУБД:** Реляционная БД (подключена к серверному приложению через `JdbcTemplate`, клиентское приложение получает данные по HTTP).
- **Основные слои:**
    - **Серверное приложение (порт 8080):**
        - `EnrolleeRestController` – REST-контроллер (`/api/enrollees`), реализующий CRUD-эндпоинты и поиск по параметрам (`GET`, `POST`, `PUT`, `DELETE`) в формате JSON.
        - `EnrolleeRepository` – слой доступа к данным, выполняющий SQL-запросы через `JdbcTemplate`.
    - **Клиентское приложение (порт 8081):**
        - `EnrolleeService` – сервисный слой, выполняющий HTTP-запросы к внешнему API через `HttpClient` и `RestClient` и сериализацию/десериализацию JSON через `ObjectMapper`.
        - `EnrolleeController` – MVC-контроллер (`/client/enrollees`), обрабатывающий запросы браузера и передающий полученные от сервиса данные в шаблоны Thymeleaf.
        - **Представления (Thymeleaf):** `main.html` (таблица абитуриентов и поиск), `edit_enrollee.html` (форма создания и редактирования), `details.html` (карточка абитуриента).
- **Ключевые аннотации:**
    - `@SpringBootApplication` – точка входа и автоконфигурация Spring Boot приложения.
    - `@Service` – регистрация `EnrolleeService` как сервисного компонента в контексте Spring.
    - `@Controller` – обозначение веб-контроллера клиентского приложения, возвращающего имена HTML-шаблонов.
    - `@RestController` – обозначение REST-контроллера серверного приложения, возвращающего данные в формате JSON.
    - `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` – маршрутизация HTTP-запросов по URL и типам методов.
    - `@PathVariable` – извлечение идентификатора `id` из пути URL.
    - `@RequestParam` – получение параметров фильтрации (`searchType`, `keyword`) из строки запроса.
    - `@RequestBody` – десериализация тела входящего JSON-запроса в объект DTO на сервере.
    - `@ModelAttribute` – связывание данных HTML-формы с объектом `EnrolleeDTO` в клиентском контроллере.
    - `@Value` – внедрение базового URL внешнего API (`api.base-url`) из файла `application.properties`.
- **Описание моделей данных и DTO в серверном Spring-приложении:**
    - `Enrollee` – основная сущность абитуриента (`id`, `lastName`, `firstName`, `middleName`, `gender`, `nationality`, `birthDate`, `passingScore`), содержащая вложенный объект `Address` и список оценок `ExamScore`.
    - `Address` – сущность адреса (`id`, `zipCode`, `country`, `city`, `street`, `house`, `apartment`).
    - `EnrolleeDTO` – плоский объект передачи данных, объединяющий поля абитуриента и поля его адреса для обмена по REST API и валидации входных данных.
- **Описание моделей данных и DTO в клиентском Spring-приложении:**
    - Класс `EnrolleeDTO` (`ru.kafpin.Lab7.EnrolleeDTO`), структура полей из DTO серверного приложения (`id`, ФИО, пол, национальность, `LocalDate birthDate`, `passingScore` и поля адреса).
- **Какие компоненты доступа к данным были изменены для работы с внешним сервисом:**
    - Реализован сервисный класс `EnrolleeService`, инкапсулирующий сетевое взаимодействие по HTTP:
        - `getAllEnrollees(searchType, keyword)` – отправляет `GET`-запрос (с кодированием параметров поиска через `URLEncoder`) с помощью `HttpClient` и преобразует JSON-массив в `List<EnrolleeDTO>` через `ObjectMapper` и `TypeReference`.
        - `getEnrolleeById(id)` – отправляет `GET`-запрос по пути `/{id}` через `HttpClient` и десериализует JSON в объект `EnrolleeDTO`.
        - `createEnrollee(dto)` – сериализует `EnrolleeDTO` в JSON-строку (`writeValueAsString`) и отправляет `POST`-запрос с заголовком `Content-Type: application/json` через `HttpClient`.
        - `updateEnrollee(id, dto)` – отправляет `PUT`-запрос с JSON-телом на `/{id}` с использованием Spring `RestClient`.
        - `deleteEnrollee(id)` – отправляет `DELETE`-запрос на `/{id}` с использованием Spring `RestClient`.

## Алгоритм работы
1. **Запуск приложений:** Сначала запускается серверное приложение на порту `8080`, обеспечивающее доступ к БД через эндпоинты `/api/enrollees`. Затем запускается клиентское приложение на порту `8081` (`Lab7Application`).
2. **Загрузка списка и поиск:** Пользователь открывает страницу `http://localhost:8081/client/enrollees`. `EnrolleeController` вызывает `EnrolleeService.getAllEnrollees()`, который формирует HTTP `GET`-запрос (при наличии фильтра добавляются query-параметры `searchType` и `keyword`). Полученный от сервера JSON преобразуется через Jackson (`ObjectMapper` + `TypeReference`) в `List<EnrolleeDTO>` и отображается в таблице на странице `main.html`.
3. **Просмотр карточки абитуриента:** При нажатии «Подробнее» клиентский контроллер запрашивает запись по ID (`GET /client/enrollees/{id}`), сервис обращается к API сервера (`/api/enrollees/{id}`), десериализует одиночный JSON-объект в `EnrolleeDTO` и передаёт его на страницу `details.html`.
4. **Создание и редактирование записи:** Пользователь переходит на форму `edit_enrollee.html` и отправляет её методом `POST` на `/client/enrollees/save`. Если `id` равен `null`, сервис сериализует DTO в JSON и отправляет `POST`-запрос через `HttpClient`; если `id` заполнен – отправляет `PUT`-запрос через `RestClient`. После выполнения происходит редирект на главный список.
5. **Удаление записи:** При нажатии «Удалить» контроллер вызывает `EnrolleeService.deleteEnrollee(id)`, который отправляет `DELETE`-запрос через `RestClient` на серверное API, после чего обновляет главную страницу.

## Скриншоты работы приложения
### Главная страница - вывод списка и панель фильтрации (поиск по 3 критериям)
![img.png](img.png)
![img_2.png](img_2.png)
![img_3.png](img_3.png)
![img_4.png](img_4.png)

### Форма добавления
![img_1.png](img_1.png)