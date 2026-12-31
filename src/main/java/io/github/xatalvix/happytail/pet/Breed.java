package io.github.xatalvix.happytail.pet;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * JPA-сущность (Entity) — справочник пород животных, связанный с таблицей 'breeds' в базе данных.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД (таблица breeds) <-> Entity (Breed) -> Repository -> Service -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Сущность-справочник используется для хранения пород и привязки их к конкретному виду животного (Species).
 * Каждый экземпляр этого класса соответствует одной строке в таблице пород.
 *
 * Аннотации класса:
 * - @Entity                 — указывает Hibernate, что этот класс связан с таблицей базы данных.
 * - @Table(name = "breeds") — задаёт точное имя таблицы в БД.
 * - @Getter и @Setter       — аннотации Lombok, автоматически генерируют геттеры и сеттеры для всех полей
 *                             (не используем @Data и @ToString, чтобы избежать проблем с ленивыми связями JPA).
 */
@Entity
@Table(name = "breeds")
@Getter
@Setter
public class Breed {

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
     * Название породы (например, "Йоркширский терьер", "Мейн-кун").
     * - @NotBlank — запрещает null, пустую строку "" и строку из одних пробелов "   ".
     * - @Size     — ограничивает максимальную длину строки (120 символов) при валидации формы.
     * - @Column   — связывает поле с колонкой 'name' (nullable = false запрещает NULL на уровне БД).
     */
    @NotBlank(message = "Название породы обязательно")
    @Size(max = 120, message = "Название породы не должно превышать 120 символов")
    @Column(name = "name", nullable = false, length = 120)
    private String name;

    /**
     * Вид животного, к которому относится эта порода (например, Собака или Кошка).
     * Обязательная связь "многие к одному" (много пород -> один вид).
     * - @ManyToOne(fetch = FetchType.LAZY) — ленивая загрузка: Hibernate не тянет данные из таблицы species,
     *                                        пока явно не вызовут getSpecies().
     * - optional = false                   — на уровне JPA запрещает сохранять породу без привязки к виду.
     * - @JoinColumn                        — указывает имя колонки внешнего ключа (species_id) в таблице breeds.
     */
    @NotNull(message = "Укажите вид животного для породы")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "species_id", nullable = false)
    private Species species;

    /**
     * Флаг активности записи в справочнике (паттерн Soft Delete — "мягкое удаление").
     * Вместо удаления породы из БД её можно скрыть из выпадающих списков (active = false),
     * не ломая карточки уже зарегистрированных питомцев этой породы.
     */
    @Column(name = "active", nullable = false)
    private boolean active = true;
}
