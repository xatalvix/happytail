package io.github.xatalvix.happytail.common;

import io.github.xatalvix.happytail.client.ClientRepository;
import io.github.xatalvix.happytail.pet.PetRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Веб-контроллер главной страницы (Dashboard) приложения HappyTail.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (подсчёт записей count()) -> HomeController (передача в Model)
 *    -> Thymeleaf (отрисовка стартовой страницы index.html).
 *
 * Контроллер обрабатывает переход по корневому адресу http://localhost:8080/
 * и передаёт в шаблон сводную статистику по салону и индикатор активного меню "home".
 *
 * Аннотации класса:
 * - @Controller — говорит Spring, что этот класс обрабатывает веб-запросы и возвращает HTML-страницы.
 */
@Controller
public class HomeController {

    // Зависимости для получения базовой статистики для карточек на главной странице
    private final ClientRepository clientRepository;
    private final PetRepository petRepository;

    /**
     * Внедрение зависимостей (Dependency Injection) через конструктор.
     */
    public HomeController(ClientRepository clientRepository, PetRepository petRepository) {
        this.clientRepository = clientRepository;
        this.petRepository = petRepository;
    }

    /**
     * Обработчик GET-запроса на корневой адрес "/" — открывает главную страницу (дашборд).
     *
     * Этапы обработки запроса:
     * 1. Передаём activeMenu = "home" для подсветки первого пункта в боковом меню (sidebar.html).
     * 2. Считаем общее количество клиентов через встроенный метод clientRepository.count().
     * 3. Считаем количество активных питомцев через petRepository.countByActiveTrue().
     * 4. Возвращаем имя шаблона "index" -> src/main/resources/templates/index.html.
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("activeMenu", "home");
        model.addAttribute("clientsCount", clientRepository.count());
        model.addAttribute("petsCount", petRepository.countByActiveTrue());
        return "index";
    }
}
