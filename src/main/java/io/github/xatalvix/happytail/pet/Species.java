package io.github.xatalvix.happytail.pet;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * JPA-сущность (Entity) — базовый справочник видов животных, связанный с таблицей 'species' в базе данных.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД (таблица species) <-> Entity (Species) -> Repository -> Service -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Сущность-справочник хранит основные категории животных (Собака, Кошка, Кролик, Хорёк и др.)
 * и служит родительским справочником как для питомцев (Pet), так и для пород (Breed).
 *
 * Аннотации класса:
 * - @Entity                  — указывает Hibernate, что этот класс связан с таблицей базы данных.
 * - @Table(name = "species") — задаёт точное имя таблицы в БД.
 * - @Getter и @Setter        — аннотации Lombok, автоматически генерируют геттеры и сеттеры для всех полей.
 */
@Entity
@Table(name = "species")
@Getter
@Setter
public class Species {

    /**
     * Первичный ключ (Primary Key) таблицы.
     * - @Id                  — помечает поле как уникальный идентификатор строки в таблице.
     * - @GeneratedValue(...) — база данных сама генерирует порядковый номер (1, 2, 3...)
     *                          при вставке новой записи (аналог AUTO_INCREMENT / SERIAL в SQL).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Название вида животного (например, "Собака", "Кошка").
     * - @NotBlank     — запрещает null, пустую строку "" и строку из одних пробелов "   ".
     * - @Size         — ограничивает максимальную длину строки (100 символов) при валидации формы.
     * - unique = true — создаёт в БД ограничение UNIQUE, чтобы в справочнике не появились два одинаковых вида.
     */
    @NotBlank(message = "Название вида животного обязательно")
    @Size(max = 100, message = "Название вида не должно превышать 100 символов")
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    /**
     * Флаг активности записи в справочнике (паттерн Soft Delete — "мягкое удаление").
     * Позволяет убрать вид животного из выбора при создании новых карточек (active = false),
     * сохранив целостность данных для уже существующих питомцев и пород.
     */
    @Column(name = "active", nullable = false)
    private boolean active = true;
}
