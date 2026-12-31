package io.github.xatalvix.happytail.pet;

import io.github.xatalvix.happytail.common.Gender;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Объект передачи данных (DTO) для работы с HTML-формой создания и редактирования питомца.
 *
 * Архитектурная цепочка прохождения данных при работе с формой:
 * Thymeleaf (поля формы) <-> DTO (PetFormDto + валидация @Valid) <-> Service <-> Entity (Pet) <-> Repository <-> БД.
 *
 * Почему здесь используется обычный класс, а не record:
 * - record в Java является неизменяемым (final);
 * - Spring MVC при отправке формы из браузера создаёт пустой объект через конструктор без параметров
 *   и по очереди заполняет его поля через сеттеры (@Setter).
 *
 * Почему вместо объектов Client, Species и Breed используются числовые ID (Long):
 * - выпадающие списки <select> в HTML передают на сервер только идентификатор выбранного пункта (например, 15).
 */
@Getter
@Setter
public class PetFormDto {

    /** Идентификатор питомца (null при создании нового, заполнен при редактировании). */
    private Long id;

    @NotBlank(message = "Кличка питомца обязательна")
    @Size(max = 100, message = "Кличка не должна превышать 100 символов")
    private String name;

    @NotNull(message = "Укажите владельца питомца")
    private Long ownerId;

    @NotNull(message = "Выберите вид животного")
    private Long speciesId;

    /** Необязательное поле (null, если питомец без породы / метис). */
    private Long breedId;

    @NotNull(message = "Укажите пол питомца")
    private Gender gender = Gender.UNKNOWN;

    @PastOrPresent(message = "Дата рождения не может быть в будущем")
    private LocalDate birthDate;

    @DecimalMin(value = "0.01", message = "Вес должен быть больше 0")
    @Digits(integer = 4, fraction = 2, message = "Некорректный формат веса")
    private BigDecimal weight;

    @Size(max = 50, message = "Номер чипа не должен превышать 50 символов")
    private String chipNumber;

    @Size(max = 1500, message = "Описание особенностей не должно превышать 1500 символов")
    private String notes;

    /**
     * Фабричный метод: заполняет форму данными из существующей сущности Pet при нажатии кнопки «Редактировать».
     *
     * Этапы заполнения формы:
     * 1. Создаём пустой бланк PetFormDto.
     * 2. Переносим простые поля (id, кличка, пол, дата рождения, вес, чип, примечания).
     * 3. Из связанных объектов (owner, species, breed) извлекаем только их числовые идентификаторы (ID).
     */
    public static PetFormDto from(Pet pet) {
        PetFormDto dto = new PetFormDto();
        dto.setId(pet.getId());
        dto.setName(pet.getName());
        dto.setOwnerId(pet.getOwner().getId());
        dto.setSpeciesId(pet.getSpecies().getId());
        dto.setBreedId(pet.getBreed() != null ? pet.getBreed().getId() : null);
        dto.setGender(pet.getGender());
        dto.setBirthDate(pet.getBirthDate());
        dto.setWeight(pet.getWeight());
        dto.setChipNumber(pet.getChipNumber());
        dto.setNotes(pet.getNotes());
        return dto;
    }
}
