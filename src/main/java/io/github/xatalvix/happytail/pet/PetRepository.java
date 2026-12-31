package io.github.xatalvix.happytail.pet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Слой доступа к данным (Repository) для работы с таблицей питомцев в БД.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (запрос к таблицам) -> Service (бизнес-логика) -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Репозиторий — это первое звено на стороне Java, которое напрямую общается с базой данных:
 * он отправляет SQL/JPQL-запросы и возвращает в сервис готовые сущности (Entity).
 *
 * Особенности интерфейса:
 * - extends JpaRepository<Pet, Long> — автоматически даёт готовые базовые методы (save, findById, delete и др.),
 *                                      где Pet — тип сущности, а Long — тип её первичного ключа (id);
 * - реализацию этого интерфейса Spring Data JPA создаёт сам при запуске приложения (аннотация @Repository не нужна).
 */
public interface PetRepository extends JpaRepository<Pet, Long> {

    /**
     * Пользовательский метод репозитория: достаёт всех активных питомцев (active = true)
     * одним SQL-запросом вместе со связанными сущностями.
     *
     * Как работает этот метод:
     * - findAllActiveWithDetails() — абстрактный метод интерфейса (без тела в фигурных скобках { ... }),
     *   имя которого мы придумали сами;
     * - Spring Data JPA при запуске программы видит аннотацию @Query над методом
     *   и сам генерирует скрытый класс-реализацию, который выполняет указанный запрос в БД;
     * - решает проблему N+1 (вместо десятков отдельных запросов к справочникам выполняется ровно один)
     *   и сразу загружает ленивые связи (FetchType.LAZY), чтобы не обращаться к БД повторно при сборке DTO.
     *
     * Аннотация @Query:
     * - позволяет написать запрос вручную на языке JPQL (работает с именами Java-классов и полей, а не таблиц);
     * - ключевое слово FETCH указывает Hibernate сразу заполнить вложенные объекты (species, breed, owner);
     * - LEFT JOIN FETCH p.breed — обязательно LEFT, чтобы не потерять метисов, у которых breed = null.
     *
     * Этапы JPQL-запроса:
     * 1. SELECT p FROM Pet p       — выбираем объекты сущности Pet (псевдоним p).
     * 2. JOIN FETCH p.species      — внутреннее соединение + загрузка в память обязательного поля species.
     * 3. LEFT JOIN FETCH p.breed   — левое соединение + загрузка поля breed (если порода указана).
     * 4. JOIN FETCH p.owner        — внутреннее соединение + загрузка в память обязательного поля owner.
     * 5. WHERE p.active = true     — отфильтровываем архивных питомцев (берём только активных).
     * 6. ORDER BY p.id ASC         — сортируем результат по возрастанию ID питомца.
     *
     * Эквивалентный SQL-запрос, который Hibernate отправит в базу данных:
     * SELECT p.*, s.*, b.*, c.*                   -- 1. Выбираем все колонки из всех четырёх таблиц сразу
     * FROM pets p                                 -- 2. Главная (левая) таблица — питомцы (псевдоним p)
     * INNER JOIN species s ON s.id = p.species_id -- 3. Приклеиваем вид животного по внешнему ключу
     * LEFT JOIN breeds b   ON b.id = p.breed_id   -- 4. Приклеиваем породу, если она есть (иначе колонки b.* будут NULL)
     * INNER JOIN clients c ON c.id = p.owner_id   -- 5. Приклеиваем владельца по внешнему ключу
     * WHERE p.active = TRUE                       -- 6. Оставляем только активные записи
     * ORDER BY p.id ASC;                          -- 7. Сортируем итоговые строки по возрастанию ID
     */
    @Query("""
            SELECT p FROM Pet p
            JOIN FETCH p.species
            LEFT JOIN FETCH p.breed
            JOIN FETCH p.owner
            WHERE p.active = true
            ORDER BY p.id ASC
            """)
    List<Pet> findAllActiveWithDetails();

    long countByActiveTrue();
}
