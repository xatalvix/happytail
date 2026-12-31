package io.github.xatalvix.happytail.client;

import io.github.xatalvix.happytail.common.Address;
import io.github.xatalvix.happytail.common.Gender;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "clients")
@Getter
@Setter
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Фамилия */
    @NotBlank(message = "Фамилия обязательна для заполнения")
    @Size(max = 100, message = "Фамилия не должна превышать 100 символов")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /** Имя */
    @NotBlank(message = "Имя обязательно для заполнения")
    @Size(max = 100, message = "Имя не должно превышать 100 символов")
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    /** Отчество */
    @Size(max = 100, message = "Отчество не должно превышать 100 символов")
    @Column(name = "middle_name", length = 100)
    private String middleName;

    /** Пол */
    @NotNull(message = "Укажите пол")
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;

    /** Номер телефона */
    @NotBlank(message = "Номер телефона обязателен")
    @Size(max = 30, message = "Номер телефона не должен превышать 30 символов")
    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    /** Электронная почта */
    @Email(message = "Некорректный формат Email")
    @Size(max = 150, message = "Email не должен превышать 150 символов")
    @Column(name = "email", length = 150)
    private String email;

    /** Место жительства клиента */
    @Valid
    @Embedded
    private Address address;
}
