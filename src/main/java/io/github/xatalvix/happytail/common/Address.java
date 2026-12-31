package io.github.xatalvix.happytail.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class Address {
    /** Населенный пункт (город, поселок и т.д.) */
    @Size(max = 100, message = "Название города не должно превышать 100 символов")
    @Column(name = "city", length = 100)
    private String city;

    /** Улица, проспект, переулок, бульвар */
    @Size(max = 150, message = "Название улицы не должно превышать 150 символов")
    @Column(name = "street", length = 150)
    private String street;

    /** Номер дома (строкой, так как бывают корпуса и литеры: "12А", "15/2") */
    @Size(max = 20, message = "Номер дома не должен превышать 20 символов")
    @Column(name = "house", length = 20)
    private String house;

    /** Подъезд (необязательное поле) */
    @Size(max = 10, message = "Номер подъезда не должен превышать 10 символов")
    @Column(name = "entrance", length = 10)
    private String entrance;

    /** Квартира (необязательное поле, пустое для частных домов) */
    @Size(max = 20, message = "Номер квартиры не должен превышать 20 символов")
    @Column(name = "apartment", length = 20)
    private String apartment;
}
