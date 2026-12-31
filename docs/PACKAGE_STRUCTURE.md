src/main/
├── java/io/github/xatalvix/happytail/
│   ├── HappyTailApplication.java           # Точка входа в Spring Boot приложение
│   │
│   ├── common/                             # Общие компоненты, перечисления и обработка ошибок
│   │   ├── Address.java                    # Встраиваемый адрес (@Embeddable) для салона, клиентов и сотрудников
│   │   ├── Gender.java                     # Enum: MALE ("М"), FEMALE ("Ж"), UNKNOWN ("Не указан")
│   │   ├── HomeController.java             # Главная страница / дашборд (сводка визитов и остатков склада)
│   │   └── GlobalExceptionHandler.java     # Единая обработка исключений (404, ошибки бизнес-логики)
│   │
│   ├── client/                             # [ГОТОВО] Клиенты (владельцы питомцев)
│   │   ├── Client.java                     # JPA-сущность клиента
│   │   ├── ClientListItemDto.java          # DTO (record) для вывода таблицы клиентов
│   │   ├── ClientFormDto.java              # DTO для формы создания/редактирования клиента
│   │   ├── ClientRepository.java           # Запросы к БД (сортировка по ФИО)
│   │   ├── ClientService.java              # Бизнес-логика и маппинг DTO
│   │   └── ClientController.java           # Обработка веб-запросов (/clients)
│   │
│   ├── pet/                                # [ГОТОВО] Питомцы, виды и справочник пород
│   │   ├── Pet.java                        # JPA-сущность питомца (с поддержкой Soft Delete)
│   │   ├── Species.java                    # JPA-сущность справочника видов (Собака, Кошка, Пони, Альпака...)
│   │   ├── Breed.java                      # JPA-сущность справочника пород (привязана к Species)
│   │   ├── PetListItemDto.java             # DTO (record) для таблицы питомцев (расчёт возраста, склейка ФИО)
│   │   ├── PetFormDto.java                 # DTO для формы питомца
│   │   ├── PetRepository.java              # Запросы к БД (JPQL с JOIN FETCH против проблемы N+1)
│   │   ├── SpeciesRepository.java          # Запросы к справочнику видов
│   │   ├── BreedRepository.java            # Запросы к справочнику пород (фильтрация по speciesId)
│   │   ├── PetService.java                 # Бизнес-логика, работа со справочниками, маппинг DTO
│   │   └── PetController.java              # Веб-запросы (/pets) и HTMX-фрагмент подгрузки пород
│   │
│   ├── salon/                              # [ПЛАН] Информация об организации (название, адрес, график, реквизиты)
│   │   ├── SalonInfo.java                  # JPA-сущность (использует @Embedded Address)
│   │   ├── SalonInfoFormDto.java           # DTO для редактирования карточки салона
│   │   ├── SalonInfoRepository.java
│   │   ├── SalonInfoService.java
│   │   └── SalonInfoController.java
│   │
│   ├── employee/                           # [ПЛАН] Сотрудники и штатное расписание
│   │   ├── Employee.java                   # JPA-сущность сотрудника (ФИО, контакты, должность, допуск к видам)
│   │   ├── Position.java                   # JPA-сущность должности (Руководитель, Администратор, Грумер...)
│   │   ├── EmployeeListItemDto.java        # DTO (record) для таблицы персонала
│   │   ├── EmployeeFormDto.java            # DTO для формы приёма/редактирования сотрудника
│   │   ├── EmployeeRepository.java
│   │   ├── PositionRepository.java
│   │   ├── EmployeeService.java
│   │   └── EmployeeController.java
│   │
│   ├── service/                            # [ПЛАН] Каталог услуг салона и прайс-лист
│   │   ├── GroomingServiceItem.java        # JPA-сущность услуги (название, цена, длительность, выезд)
│   │   ├── ServiceListItemDto.java         # DTO (record) для прайс-листа
│   │   ├── ServiceFormDto.java             # DTO для формы услуги
│   │   ├── GroomingServiceRepository.java
│   │   ├── GroomingService.java
│   │   └── GroomingServiceController.java
│   │
│   ├── appointment/                        # [ПЛАН] Журнал записей на приём
│   │   ├── Appointment.java                # JPA-сущность визита (клиент, питомец, мастер, услуги, дата/время)
│   │   ├── AppointmentStatus.java          # Enum: SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED
│   │   ├── AppointmentListItemDto.java     # DTO (record) для расписания визитов
│   │   ├── AppointmentFormDto.java         # DTO для формы записи на приём
│   │   ├── AppointmentRepository.java
│   │   ├── AppointmentService.java
│   │   └── AppointmentController.java
│   │
│   └── inventory/                          # [ПЛАН] Склад: закуп, учёт остатков и списание расходников
│       ├── SupplyItem.java                 # JPA-сущность номенклатуры (шампунь, пудра, ед. изм., мин. остаток)
│       ├── SupplyCategory.java             # Enum: COSMETICS, TOOLS, CLEANING, DISPOSABLES, HORSE_CARE
│       ├── StockTransaction.java           # JPA-сущность движения товара (приход, расход на визит, списание)
│       ├── TransactionType.java            # Enum: PURCHASE, SERVICE_USAGE, WRITE_OFF
│       ├── SupplyItemListDto.java          # DTO (record) для остатков склада с подсветкой дефицита
│       ├── StockTransactionFormDto.java    # DTO для оформления прихода/списания
│       ├── SupplyItemRepository.java
│       ├── StockTransactionRepository.java
│       ├── InventoryService.java
│       └── InventoryController.java
│
└── resources/
├── application.properties              # Настройки БД H2, консоли H2, Hibernate и Thymeleaf
├── data.sql                            # Демо-данные (клиенты, виды, породы, питомцы, сотрудники, услуги, склад)
├── static/                             # Локальные файлы Bootstrap 5, Bootstrap Icons, HTMX, CSS, favicon.svg
└── templates/                          # HTML-шаблоны Thymeleaf (папки названы по именам сущностей)
├── fragments/                      # Общие переиспользуемые фрагменты интерфейса
│   └── sidebar.html                # Боковое меню навигации по всем разделам CRM
├── client/
│   ├── list.html                   # [ГОТОВО] Список клиентов
│   └── form.html                   # [ГОТОВО] Форма клиента
├── pet/
│   ├── list.html                   # [ГОТОВО] Список питомцев
│   └── form.html                   # [ГОТОВО] Форма питомца (с HTMX-фильтрацией пород)
├── salon/
├── employee/
├── service/
├── appointment/
└── inventory/
