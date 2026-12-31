package io.github.xatalvix.happytail.pet;

import java.time.LocalDate;
import java.time.Period;

/**
 * Объект передачи данных (DTO) для вывода списка питомцев в HTML-таблицу.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (запрос к таблицам) -> Service (бизнес-логика) -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * DTO — это промежуточный контейнер между сервисом и контроллером:
 * он берёт разрозненные данные из сущности БД (Pet), форматирует их и отбрасывает всё лишнее,
 * чтобы шаблон Thymeleaf мог просто вывести готовые значения без сложной логики в HTML.
 *
 * Особенности объявления record (появилось в Java 16):
 * - автоматически создаёт неизменяемые (final) поля и конструктор со всеми аргументами;
 * - генерирует геттеры без приставки 'get' (например, id(), name(), ownerFullName()),
 *   к которым Thymeleaf обращается как ${p.id}, ${p.name}, ${p.ownerFullName}.
 */
public record PetListItemDto(
        Long id,                // Уникальный номер питомца (для ссылок редактирования и архивации)
        String name,            // Кличка питомца
        String speciesAndBreed, // Готовая строка вида "Собака (Йорик)" или "Кошка"
        String physicalInfo,    // Готовая строка вида "М / 4 г. / 4.20 кг"
        String chipNumber,      // Номер чипа или прочерк "—", если чип не указан
        String ownerFullName,   // Полное ФИО владельца одной строкой
        String notes            // Особенности питомца или прочерк "—"
) {

    /**
     * Фабричный метод: принимает сущность из БД (Pet) и упаковывает её в готовый PetListItemDto.
     *
     * Как работает этот метод:
     * - модификатор 'static' позволяет вызывать метод напрямую у класса (PetListItemDto.from(pet))
     *   без предварительного создания объекта;
     * - вызывается в сервисном слое (PetService) внутри конвейера Stream API (.map(PetListItemDto::from)).
     *
     * Этапы сборки DTO:
     * 1. Формируем строку "Вид (Порода)" — если порода не указана (breed == null), оставляем только вид.
     * 2. Собираем блок "Пол / Возраст / Вес" — берём русское название пола из enum Gender и считаем возраст.
     * 3. Собираем полное ФИО владельца — склеиваем фамилию, имя и необязательное отчество без лишних пробелов.
     * 4. Создаём и возвращаем объект PetListItemDto, подставляя прочерк "—" вместо пустых необязательных полей.
     */
    public static PetListItemDto from(Pet pet) {
        // 1. Формируем "Вид (Порода)" с помощью тернарного оператора (условие ? если_да : если_нет)
        String speciesAndBreed = pet.getSpecies().getName()
                + (pet.getBreed() != null ? " (" + pet.getBreed().getName() + ")" : "");

        // 2. Собираем блок "Пол / Возраст / Вес"
        String gender = pet.getGender() != null ? pet.getGender().getDisplayName() : "—";
        String age = formatAge(pet.getBirthDate());
        String weight = pet.getWeight() != null ? pet.getWeight() + " кг" : "—";
        String physicalInfo = gender + " / " + age + " / " + weight;

        // 3. Собираем полное ФИО владельца
        String ownerFullName = "—";
        if (pet.getOwner() != null) {
            // 'var' — сокращённая запись типа (компилятор сам определяет, что o — это Client)
            var o = pet.getOwner();
            // Проверяем отчество: оно не должно быть null и не должно состоять из одних пробелов (!isBlank())
            ownerFullName = o.getLastName() + " " + o.getFirstName()
                    + (o.getMiddleName() != null && !o.getMiddleName().isBlank() ? " " + o.getMiddleName() : "");
        }

        // 4. Создаём и возвращаем готовый объект PetListItemDto (порядок полей должен совпадать с шапкой record)
        return new PetListItemDto(
                pet.getId(),
                pet.getName(),
                speciesAndBreed,
                physicalInfo,
                pet.getChipNumber() != null && !pet.getChipNumber().isBlank() ? pet.getChipNumber() : "—",
                ownerFullName,
                pet.getNotes() != null && !pet.getNotes().isBlank() ? pet.getNotes() : "—"
        );
    }

    /**
     * Вспомогательный метод для расчёта возраста питомца по дате рождения.
     *
     * Как работает этот метод:
     * - модификатор 'private' ограничивает видимость метода только внутри этого файла;
     * - использует встроенный класс Period из пакета java.time, который сам учитывает високосные годы
     *   и разное количество дней в месяцах.
     *
     * Этапы расчёта возраста:
     * 1. Проверяем дату на null — если дата рождения не указана, сразу возвращаем прочерк "—".
     * 2. Вычисляем разницу между birthDate и текущей датой (LocalDate.now()).
     * 3. Возвращаем возраст в наиболее крупной единице: годы ("4 г."), месяцы ("6 мес.") или "< 1 мес.".
     */
    private static String formatAge(LocalDate birthDate) {
        // 1. Если дата рождения не заполнена в карточке, возвращаем прочерк
        if (birthDate == null) {
            return "—";
        }

        // 2. Считаем точную разницу между датой рождения и сегодняшним днём
        Period period = Period.between(birthDate, LocalDate.now());

        // 3. Выбираем подходящий формат вывода
        if (period.getYears() > 0) {
            return period.getYears() + " г.";
        }
        if (period.getMonths() > 0) {
            return period.getMonths() + " мес.";
        }
        return "< 1 мес.";
    }
}
