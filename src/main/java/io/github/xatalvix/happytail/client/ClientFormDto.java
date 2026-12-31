package io.github.xatalvix.happytail.client;

import io.github.xatalvix.happytail.common.Address;
import io.github.xatalvix.happytail.common.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Объект передачи данных (DTO) для HTML-формы создания и редактирования клиента.
 *
 * Архитектурная цепочка прохождения данных при работе с формой:
 * Thymeleaf (поля формы) <-> DTO (ClientFormDto + валидация @Valid) <-> Service <-> Entity (Client) <-> Repository <-> БД.
 *
 * Почему здесь используется обычный класс, а не record:
 * - Spring MVC при отправке формы создаёт пустой объект и заполняет его поля через сеттеры (@Setter).
 *
 * Почему поля адреса сделаны плоскими (city, street, house...):
 * - избавляет форму от риска NullPointerException, если у клиента в базе ещё не был заполнен вложенный объект Address.
 */
@Getter
@Setter
public class ClientFormDto {

    /** Идентификатор клиента (null при создании нового, заполнен при редактировании). */
    private Long id;

    @NotBlank(message = "Фамилия обязательна для заполнения")
    @Size(max = 100, message = "Фамилия не должна превышать 100 символов")
    private String lastName;

    @NotBlank(message = "Имя обязательно для заполнения")
    @Size(max = 100, message = "Имя не должно превышать 100 символов")
    private String firstName;

    @Size(max = 100, message = "Отчество не должно превышать 100 символов")
    private String middleName;

    @NotNull(message = "Укажите пол")
    private Gender gender = Gender.UNKNOWN;

    @NotBlank(message = "Номер телефона обязателен")
    @Size(max = 30, message = "Номер телефона не должен превышать 30 символов")
    private String phone;

    @Email(message = "Некорректный формат Email")
    @Size(max = 150, message = "Email не должен превышать 150 символов")
    private String email;

    // Плоские поля встраиваемого адреса (Address)
    @Size(max = 100, message = "Название города не должно превышать 100 символов")
    private String city;

    @Size(max = 150, message = "Название улицы не должно превышать 150 символов")
    private String street;

    @Size(max = 20, message = "Номер дома не должен превышать 20 символов")
    private String house;

    @Size(max = 10, message = "Номер подъезда не должен превышать 10 символов")
    private String entrance;

    @Size(max = 20, message = "Номер квартиры не должен превышать 20 символов")
    private String apartment;

    /**
     * Фабричный метод: заполняет бланк формы данными из существующей сущности Client при редактировании.
     */
    public static ClientFormDto from(Client client) {
        ClientFormDto dto = new ClientFormDto();
        dto.setId(client.getId());
        dto.setLastName(client.getLastName());
        dto.setFirstName(client.getFirstName());
        dto.setMiddleName(client.getMiddleName());
        dto.setGender(client.getGender());
        dto.setPhone(client.getPhone());
        dto.setEmail(client.getEmail());

        if (client.getAddress() != null) {
            Address addr = client.getAddress();
            dto.setCity(addr.getCity());
            dto.setStreet(addr.getStreet());
            dto.setHouse(addr.getHouse());
            dto.setEntrance(addr.getEntrance());
            dto.setApartment(addr.getApartment());
        }
        return dto;
    }
}
