package io.github.xatalvix.happytail.pet;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Слой доступа к данным (Repository) для справочника видов животных ('species').
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД (таблица species) -> Repository -> Service -> Controller -> Thymeleaf (выпадающий список <select>).
 *
 * Особенности интерфейса:
 * - extends JpaRepository<Species, Long> — даёт стандартные методы работы с БД (findById, save и др.).
 */
public interface SpeciesRepository extends JpaRepository<Species, Long> {

    /**
     * Производный запрос Spring Data JPA (Derived Query):
     * Spring сам строит SQL-запрос по имени метода без использования @Query:
     * SELECT * FROM species WHERE active = TRUE ORDER BY name ASC;
     */
    List<Species> findAllByActiveTrueOrderByNameAsc();
}
