package io.github.xatalvix.happytail.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Встраиваемый компонент (Embeddable) для хранения почтового адреса.
 *
 * Архитектурная цепочка использования в Spring-приложении:
 * БД (колонки city, street, house, entrance, apartment внутри таблицы 'clients')
 *    <-> @Embeddable (Address) внутри Entity (Client) -> Service -> DTO (ClientListItemDto) -> Thymeleaf.
 *
 * Как работает связка @Embeddable и @Embedded:
 * - у класса Address НЕТ собственной таблицы в базе данных и нет первичного ключа (@Id);
 * - при использовании внутри сущности (например, @Embedded private Address address в классе Client)
 *   Hibernate разворачивает все поля этого класса прямо в колонки родительской таблицы 'clients';
 * - это позволяет группировать логически связанные поля в отдельный аккуратный Java-класс
 *   и переиспользовать его в других сущностях (например, для адресов филиалов салона или сотрудников).
 *
 * Аннотации класса:
 * - @Embeddable        — говорит Hibernate, что поля этого класса можно встраивать в другие JPA-сущности.
 * - @Getter и @Setter  — аннотации Lombok, автоматически генерируют геттеры и сеттеры для всех полей.
 */
@Embeddable
@Getter
@Setter
public class Address {

    /**
     * Населённый пункт (город, посёлок, село — например, "Оренбург", "с. Нежинка", "п. Ростоши").
     * - @Size   — ограничивает максимальную длину строки (100 символов) при валидации формы.
     * - @Column — связывает поле с колонкой 'city' в таблице родительской сущности ('clients').
     */
    @Size(max = 100, message = "Название города не должно превышать 100 символов")
    @Column(name = "city", length = 100)
    private String city;

    /**
     * Улица, проспект, переулок, бульвар или шоссе.
     */
    @Size(max = 150, message = "Название улицы не должно превышать 150 символов")
    @Column(name = "street", length = 150)
    private String street;

    /**
     * Номер дома. Хранится строкой (String), а не числом, так как в адресах встречаются
     * корпуса, дроби и литеры (например, "14А", "34/1", "36/2").
     */
    @Size(max = 20, message = "Номер дома не должен превышать 20 символов")
    @Column(name = "house", length = 20)
    private String house;

    /**
     * Номер подъезда. Необязательное поле (может быть null для частных домов).
     */
    @Size(max = 10, message = "Номер подъезда не должен превышать 10 символов")
    @Column(name = "entrance", length = 10)
    private String entrance;

    /**
     * Номер квартиры. Необязательное поле (остаётся null для частных домов и коттеджей).
     */
    @Size(max = 20, message = "Номер квартиры не должен превышать 20 символов")
    @Column(name = "apartment", length = 20)
    private String apartment;
}
