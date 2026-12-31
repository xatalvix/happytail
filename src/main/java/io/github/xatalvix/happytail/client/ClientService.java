package io.github.xatalvix.happytail.client;

import io.github.xatalvix.happytail.common.Address;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервисный слой (Service) для работы с клиентами (владельцами питомцев).
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (запрос к таблицам) -> Service (бизнес-логика) -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Сервис — это связующее звено между базой данных и веб-слоем:
 * здесь находится бизнес-логика, сборка встраиваемого адреса (Address) и преобразование между Entity и DTO.
 * Контроллер общается только с этим классом и не обращается к ClientRepository напрямую.
 *
 * Аннотации класса:
 * - @Service — говорит Spring создать один экземпляр этого класса (бин) и управлять им.
 */
@Service
public class ClientService {

    // Зависимость от репозитория клиентов. 'final' гарантирует, что ссылка не изменится после создания сервиса.
    private final ClientRepository clientRepository;

    /**
     * Внедрение зависимости (Dependency Injection) через конструктор.
     * Spring сам находит реализацию ClientRepository и передаёт её сюда при запуске приложения.
     */
    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    /**
     * Достаёт всех клиентов из БД (отсортированных по фамилии и имени по алфавиту)
     * и упаковывает каждого в плоский объект ClientListItemDto для вывода в HTML-таблицу.
     *
     * Как работает этот метод:
     * - getAllClients() — обычный метод с телом, который вызывается из контроллера (ClientController);
     * - @Transactional(readOnly = true) открывает транзакцию только на чтение и отключает dirty checking.
     *
     * Этапы конвейера Stream API:
     * 1. findAllByOrderByLastNameAscFirstNameAsc() — получаем отсортированный список List<Client> из БД.
     * 2. .stream()                                 — открываем поток для последовательной обработки элементов.
     * 3. .map(ClientListItemDto::from)             — каждый объект Client конвертируем в ClientListItemDto.
     * 4. .toList()                                 — собираем результат в неизменяемый список List<ClientListItemDto>.
     */
    @Transactional(readOnly = true)
    public List<ClientListItemDto> getAllClients() {
        return clientRepository.findAllByOrderByLastNameAscFirstNameAsc()
                .stream()
                .map(ClientListItemDto::from)
                .toList();
    }

    /**
     * Находит клиента по ID и упаковывает его в ClientFormDto для открытия формы редактирования.
     */
    @Transactional(readOnly = true)
    public ClientFormDto getClientFormById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Клиент с ID " + id + " не найден"));
        return ClientFormDto.from(client);
    }

    /**
     * Сохраняет нового клиента или обновляет существующего на основе данных из формы (ClientFormDto).
     *
     * Как работает этот метод:
     * - @Transactional открывает полноценную транзакцию на запись в БД:
     *   при любой ошибке все изменения автоматически откатятся (Rollback).
     *
     * Этапы сохранения:
     * 1. Определяем, создание это или редактирование:
     *    - если form.getId() == null -> создаём новый объект new Client();
     *    - если form.getId() != null -> загружаем существующую запись из БД по ID.
     * 2. Переносим личные данные (ФИО, пол, телефон, email) из формы в сущность Client.
     * 3. Собираем встраиваемый объект Address из плоских полей адреса (если заполнено хотя бы одно поле).
     * 4. Вызываем clientRepository.save(client) — Hibernate выполнит INSERT или UPDATE.
     */
    @Transactional
    public void saveClient(ClientFormDto form) {
        // 1. Создаём новую сущность или достаём существующую для обновления
        Client client = (form.getId() == null)
                ? new Client()
                : clientRepository.findById(form.getId())
                .orElseThrow(() -> new IllegalArgumentException("Клиент с ID " + form.getId() + " не найден"));

        // 2. Переносим основные поля (пустое отчество и email превращаем в null)
        client.setLastName(form.getLastName().trim());
        client.setFirstName(form.getFirstName().trim());
        client.setMiddleName(trimToNull(form.getMiddleName()));
        client.setGender(form.getGender());
        client.setPhone(form.getPhone().trim());
        client.setEmail(trimToNull(form.getEmail()));

        // 3. Собираем встраиваемый адрес (@Embedded Address)
        client.setAddress(buildAddress(form));

        // 4. Сохраняем в базу данных
        clientRepository.save(client);
    }

    /**
     * Вспомогательный метод: собирает объект Address из плоских полей формы.
     * Если все поля адреса пустые, возвращает null, чтобы не хранить пустой объект.
     */
    private Address buildAddress(ClientFormDto form) {
        String city = trimToNull(form.getCity());
        String street = trimToNull(form.getStreet());
        String house = trimToNull(form.getHouse());
        String entrance = trimToNull(form.getEntrance());
        String apartment = trimToNull(form.getApartment());

        if (city == null && street == null && house == null && entrance == null && apartment == null) {
            return null;
        }

        Address address = new Address();
        address.setCity(city);
        address.setStreet(street);
        address.setHouse(house);
        address.setEntrance(entrance);
        address.setApartment(apartment);
        return address;
    }

    /**
     * Вспомогательный метод: убирает пробелы по краям строки и превращает пустую строку в null.
     */
    private String trimToNull(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }
}
