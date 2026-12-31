package io.github.xatalvix.happytail.client;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Слой доступа к данным (Repository) для работы с таблицей клиентов ('clients') в БД.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (запрос к таблицам) -> Service (бизнес-логика) -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Репозиторий — это первое звено на стороне Java, которое напрямую общается с базой данных:
 * он отправляет SQL/JPQL-запросы и возвращает в сервис готовые сущности (Entity).
 *
 * Особенности интерфейса:
 * - extends JpaRepository<Client, Long> — автоматически даёт готовые базовые методы (save, findById, delete и др.),
 *                                         где Client — тип сущности, а Long — тип её первичного ключа (id);
 * - реализацию этого интерфейса Spring Data JPA создаёт сам при запуске приложения (аннотация @Repository не нужна).
 */
public interface ClientRepository extends JpaRepository<Client, Long> {

    /**
     * Производный запрос Spring Data JPA (Derived Query):
     * достаёт всех клиентов из БД, отсортированных по фамилии и имени по алфавиту (от А до Я).
     *
     * Как работает этот метод без тела и без аннотации @Query:
     * - Spring Data JPA разбирает имя метода по ключевым словам (findAll + By + OrderBy + LastNameAsc + FirstNameAsc)
     *   и сам строит эквивалентный SQL-запрос при запуске приложения;
     * - используется для заполнения выпадающего списка владельцев в карточке питомца, чтобы грумеру
     *   было удобно искать клиента по фамилии.
     *
     * Эквивалентный SQL-запрос, который выполнит база данных:
     * SELECT * FROM clients ORDER BY last_name ASC, first_name ASC;
     */
    List<Client> findAllByOrderByLastNameAscFirstNameAsc();
}
