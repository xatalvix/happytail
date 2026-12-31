package io.github.xatalvix.happytail.client;

import io.github.xatalvix.happytail.common.Gender;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Веб-контроллер (Controller) для обработки HTTP-запросов, связанных с клиентами.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (запрос к таблицам) -> Service (бизнес-логика) -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Контроллер — это «тонкий» веб-слой: он не знает о репозиториях и базе данных,
 * а отвечает только за приём HTTP-запросов, проверку валидации форм (@Valid) и выбор HTML-шаблона.
 *
 * Аннотации класса:
 * - @Controller               — говорит Spring, что этот класс обрабатывает веб-запросы и возвращает HTML-страницы.
 * - @RequestMapping("/clients") — задаёт общий базовый адрес для всех методов класса (http://localhost:8080/clients).
 */
@Controller
@RequestMapping("/clients")
public class ClientController {

    // Единственная зависимость контроллера — сервисный слой. 'final' защищает ссылку от перезаписи.
    private final ClientService clientService;

    /**
     * Внедрение зависимости (Dependency Injection) через конструктор.
     * Spring сам передаёт сюда готовый бин ClientService при запуске приложения.
     */
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    /**
     * Обработчик GET-запроса на адрес /clients — отображает страницу со списком клиентов.
     */
    @GetMapping
    public String listClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "client/list";
    }

    /**
     * Обработчик GET-запроса на адрес /clients/new — открывает пустую форму для добавления нового клиента.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("client", new ClientFormDto());
        model.addAttribute("genders", Gender.values());
        return "client/form";
    }

    /**
     * Обработчик GET-запроса на адрес /clients/{id}/edit — открывает форму для редактирования клиента.
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("client", clientService.getClientFormById(id));
        model.addAttribute("genders", Gender.values());
        return "client/form";
    }

    /**
     * Обработчик POST-запроса на адрес /clients/save — проверяет и сохраняет данные формы в БД.
     *
     * Как работает этот метод:
     * - @Valid @ModelAttribute("client") ClientFormDto form — собирает поля формы и запускает валидацию;
     * - BindingResult bindingResult — хранит ошибки валидации (если они есть, возвращаем форму обратно);
     * - return "redirect:/clients" — паттерн Post-Redirect-Get (PRG), защищающий от повторной отправки по F5.
     */
    @PostMapping("/save")
    public String saveClient(@Valid @ModelAttribute("client") ClientFormDto form,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("genders", Gender.values());
            return "client/form";
        }
        clientService.saveClient(form);
        return "redirect:/clients";
    }
}
