package io.github.xatalvix.happytail.pet;

import io.github.xatalvix.happytail.client.Client;
import io.github.xatalvix.happytail.common.Gender;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * JPA-сущность (Entity) — объектное представление таблицы 'pets' в базе данных.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД (таблица pets) <-> Entity (Pet) -> Repository -> Service -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Сущность — это фундамент приложения на стороне Java:
 * каждый экземпляр этого класса соответствует одной строке в таблице питомцев, а его поля — колонкам таблицы.
 * Именно с этими объектами работают Repository и Service до того, как данные упакуются в DTO.
 *
 * Аннотации класса:
 * - @Entity               — указывает Hibernate, что этот класс связан с таблицей базы данных.
 * - @Table(name = "pets") — задаёт точное имя таблицы в БД.
 * - @Getter и @Setter     — аннотации Lombok, автоматически генерируют геттеры и сеттеры для всех полей
 *                           (не используем @Data и @ToString, чтобы избежать проблем с ленивыми связями JPA).
 */
@Entity
@Table(name = "pets")
@Getter
@Setter
public class Pet {

    /**
     * Первичный ключ (Primary Key) таблицы.
     * - @Id                    — помечает поле как уникальный идентификатор строки в таблице.
     * - @GeneratedValue(...)   — база данных сама генерирует порядковый номер (1, 2, 3...)
     *                            при вставке новой записи (аналог AUTO_INCREMENT / SERIAL в SQL).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Кличка питомца. Обязательное текстовое поле длиной до 100 символов.
     * - @NotBlank — запрещает null, пустую строку "" и строку из одних пробелов "   ".
     * - @Size     — ограничивает максимальную длину строки при валидации формы.
     * - @Column   — связывает поле с колонкой 'name' (nullable = false запрещает NULL на уровне БД).
     */
    @NotBlank(message = "Кличка питомца обязательна")
    @Size(max = 100, message = "Кличка не должна превышать 100 символов")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Вид животного (Собака, Кошка и т.д.). Обязательная связь "многие к одному" (много питомцев -> один вид).
     * - @ManyToOne(fetch = FetchType.LAZY) — ленивая загрузка: Hibernate не тянет данные из таблицы species,
     *                                        пока явно не вызовут getSpecies() (или не используют JOIN FETCH).
     * - optional = false                   — на уровне JPA запрещает сохранять питомца без указания вида.
     * - @JoinColumn                        — указывает имя колонки внешнего ключа (species_id) в таблице pets.
     */
    @NotNull(message = "Выберите вид животного")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "species_id", nullable = false)
    private Species species;

    /**
     * Порода питомца. Необязательная связь "многие к одному" (может быть null, например у метисов).
     * Именно из-за необязательности этого поля в PetRepository используется LEFT JOIN FETCH p.breed.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "breed_id")
    private Breed breed;

    /**
     * Пол питомца. По умолчанию устанавливается в Gender.UNKNOWN ("Не указан").
     * - @Enumerated(EnumType.STRING) — сохраняет в БД имя константы текстом ("MALE", "FEMALE"),
     *                                  а не её порядковый номер (0, 1), что защищает данные при расширении enum.
     */
    @NotNull(message = "Укажите пол питомца")
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender = Gender.UNKNOWN;

    /**
     * Дата рождения питомца.
     * - @PastOrPresent — правило валидации, запрещающее указывать дату из будущего.
     */
    @PastOrPresent(message = "Дата рождения не может быть в будущем")
    @Column(name = "birth_date")
    private LocalDate birthDate;

    /**
     * Вес питомца в килограммах. Для точных дробных значений используем BigDecimal вместо double/float.
     * - @DecimalMin              — минимально допустимое значение (вес не может быть нулевым или отрицательным).
     * - precision = 6, scale = 2 — всего до 6 значащих цифр, из них 2 после запятой (максимум 9999.99 кг).
     */
    @DecimalMin(value = "0.01", message = "Вес должен быть больше 0")
    @Digits(integer = 4, fraction = 2, message = "Некорректный формат веса")
    @Column(name = "weight", precision = 6, scale = 2)
    private BigDecimal weight;

    /**
     * Номер электронного чипа. Необязательное поле, но если заполнено — должно быть уникальным.
     * - unique = true — создаёт в БД ограничение UNIQUE, не позволяющее записать два одинаковых чипа.
     */
    @Size(max = 50, message = "Номер чипа не должен превышать 50 символов")
    @Column(name = "chip_number", unique = true, length = 50)
    private String chipNumber;

    /**
     * Владелец питомца. Обязательная связь "многие к одному" с таблицей clients через внешний ключ owner_id.
     */
    @NotNull(message = "Укажите владельца питомца")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Client owner;

    /**
     * Особые пометки грумера (характер, аллергии, пожелания к стрижке).
     */
    @Size(max = 1500, message = "Описание особенностей не должно превышать 1500 символов")
    @Column(name = "notes", length = 1500)
    private String notes;

    /**
     * Флаг активности записи (паттерн Soft Delete — "мягкое удаление").
     * Вместо физического удаления строки из БД питомца переводят в архив (active = false),
     * чтобы сохранить историю его прошлых визитов в салон.
     */
    @Column(name = "active", nullable = false)
    private boolean active = true;
}
