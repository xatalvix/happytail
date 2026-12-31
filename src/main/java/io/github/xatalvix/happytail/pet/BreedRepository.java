package io.github.xatalvix.happytail.pet;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Слой доступа к данным (Repository) для справочника пород животных ('breeds').
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД (таблица breeds) -> Repository -> Service -> Controller -> Thymeleaf (выпадающий список <select>).
 */
public interface BreedRepository extends JpaRepository<Breed, Long> {

    /**
     * Достаёт активные породы только для выбранного вида животного (speciesId), отсортированные по алфавиту.
     * Используется при динамической подгрузке пород через HTMX и при открытии формы редактирования.
     *
     * Эквивалентный SQL-запрос:
     * SELECT * FROM breeds WHERE species_id = ? AND active = TRUE ORDER BY name ASC;
     */
    List<Breed> findAllBySpeciesIdAndActiveTrueOrderByNameAsc(Long speciesId);
}
