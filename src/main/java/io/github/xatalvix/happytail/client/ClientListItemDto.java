package io.github.xatalvix.happytail.client;

import io.github.xatalvix.happytail.common.Address;

/**
 * Объект передачи данных (DTO) для вывода списка клиентов в HTML-таблицу.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (запрос к таблицам) -> Service (бизнес-логика) -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * DTO — это промежуточный контейнер между сервисом и контроллером:
 * он берёт разрозненные поля из сущности БД (Client) и встраиваемого адреса (Address),
 * безопасно обрабатывает null-значения и склеивает их в готовые строки для HTML-таблицы.
 *
 * Особенности объявления record (появилось в Java 16):
 * - автоматически создаёт неизменяемые (final) поля и конструктор со всеми аргументами;
 * - генерирует геттеры без приставки 'get' (например, id(), fullName(), formattedAddress()).
 */
public record ClientListItemDto(
        Long id,                // Уникальный номер клиента (для ссылок редактирования)
        String fullName,        // Полное ФИО одной строкой без слова "null" вместо отчества
        String genderLabel,     // Русское обозначение пола ("М", "Ж", "Не указан")
        String phone,           // Номер телефона
        String email,           // Email или прочерк "—", если почта не указана
        String formattedAddress // Собранный адрес (город, улица, дом, подъезд, квартира) или "—"
) {

    /**
     * Фабричный метод: принимает сущность из БД (Client) и упаковывает её в готовый ClientListItemDto.
     *
     * Этапы сборки DTO:
     * 1. Склеиваем ФИО — добавляем отчество только если оно не null и не пустое.
     * 2. Получаем русское название пола из enum Gender.
     * 3. Форматируем встраиваемый объект Address в единую читаемую строку.
     * 4. Создаём и возвращаем объект ClientListItemDto.
     */
    public static ClientListItemDto from(Client client) {
        // 1. Собираем полное ФИО
        String fullName = client.getLastName() + " " + client.getFirstName()
                + (client.getMiddleName() != null && !client.getMiddleName().isBlank()
                ? " " + client.getMiddleName()
                : "");

        // 2. Получаем отображаемое название пола
        String genderLabel = client.getGender() != null ? client.getGender().getDisplayName() : "—";

        // 3. Форматируем адрес с защитой от null (у многих клиентов в демо-данных нет подъезда и квартиры)
        String formattedAddress = formatAddress(client.getAddress());

        // 4. Возвращаем упакованный DTO
        return new ClientListItemDto(
                client.getId(),
                fullName,
                genderLabel,
                client.getPhone(),
                client.getEmail() != null && !client.getEmail().isBlank() ? client.getEmail() : "—",
                formattedAddress
        );
    }

    /**
     * Вспомогательный метод для красивой сборки адреса из полей @Embedded класса Address.
     */
    private static String formatAddress(Address address) {
        if (address == null) {
            return "—";
        }
        StringBuilder sb = new StringBuilder();
        if (address.getCity() != null && !address.getCity().isBlank()) {
            sb.append(address.getCity());
        }
        if (address.getStreet() != null && !address.getStreet().isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(address.getStreet());
        }
        if (address.getHouse() != null && !address.getHouse().isBlank()) {
            if (!sb.isEmpty()) sb.append(", д. ");
            sb.append(address.getHouse());
        }
        if (address.getEntrance() != null && !address.getEntrance().isBlank()) {
            sb.append(", под. ").append(address.getEntrance());
        }
        if (address.getApartment() != null && !address.getApartment().isBlank()) {
            sb.append(", кв. ").append(address.getApartment());
        }
        return sb.isEmpty() ? "—" : sb.toString();
    }
}
