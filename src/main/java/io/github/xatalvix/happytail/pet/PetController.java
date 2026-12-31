package io.github.xatalvix.happytail.pet;

import io.github.xatalvix.happytail.client.ClientRepository;
import io.github.xatalvix.happytail.common.Gender;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Веб-контроллер (Controller) для обработки HTTP-запросов, связанных с питомцами.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (запрос к таблицам) -> Service (бизнес-логика) -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Контроллер — это финальное звено на стороне Java и входная точка для браузера:
 * он принимает запрос, запрашивает подготовленные данные у сервиса, кладёт их в модель
 * и возвращает имя HTML-шаблона Thymeleaf.
 *
 * Аннотации класса:
 * - @Controller            — говорит Spring, что этот класс обрабатывает веб-запросы и возвращает HTML-страницы.
 * - @RequestMapping("/pets") — задаёт общий базовый адрес для всех методов внутри класса (http://localhost:8080/pets).
 */
@Controller
@RequestMapping("/pets")
public class PetController {

    // Зависимости от сервисного слоя и репозиториев справочников. 'final' защищает ссылки от перезаписи.
    private final PetService petService;
    private final ClientRepository clientRepository;
    private final SpeciesRepository speciesRepository;
    private final BreedRepository breedRepository;

    /**
     * Внедрение зависимостей (Dependency Injection) через конструктор.
     * Spring сам находит все нужные бины и передаёт их сюда при запуске приложения.
     */
    public PetController(PetService petService,
                         ClientRepository clientRepository,
                         SpeciesRepository speciesRepository,
                         BreedRepository breedRepository) {
        this.petService = petService;
        this.clientRepository = clientRepository;
        this.speciesRepository = speciesRepository;
        this.breedRepository = breedRepository;
    }

    /**
     * Обработчик GET-запроса на адрес /pets — отображает страницу со списком активных питомцев.
     *
     * Как работает этот метод:
     * - @GetMapping (без пути) означает, что метод срабатывает при переходе по базовому адресу /pets;
     * - параметр Model model — это специальный «контейнер» Spring MVC для передачи данных из Java в HTML;
     * - возвращает String ("pet/list") — путь к файлу шаблона src/main/resources/templates/pet/list.html.
     *
     * Этапы обработки запроса:
     * 1. petService.getAllActivePets()    — запрашиваем у сервиса готовый список объектов List<PetListItemDto>.
     * 2. model.addAttribute("pets", ...)  — кладём список в модель под именем "pets" (в HTML обращаемся как ${pets}).
     * 3. return "pet/list"                — передаём управление шаблонизатору Thymeleaf для сборки HTML-страницы.
     */
    @GetMapping
    public String listPets(Model model) {
        model.addAttribute("pets", petService.getAllActivePets());
        return "pet/list";
    }

    /**
     * Обработчик GET-запроса на адрес /pets/new — открывает пустую форму для добавления нового питомца.
     *
     * Как работает этот метод:
     * - @GetMapping("/new") дополняет базовый путь класса, образуя итоговый URL /pets/new;
     * - в форму передаётся пустой объект PetFormDto для привязки полей ввода (th:object="${pet}")
     *   и списки справочников для заполнения выпадающих меню <select> в HTML.
     *
     * Этапы обработки запроса:
     * 1. model.addAttribute("pet", new PetFormDto())             — передаём пустой DTO для заполнения полей формы.
     * 2. model.addAttribute("owners", ...)                       — передаём всех клиентов для выбора владельца.
     * 3. model.addAttribute("speciesList", ...)                  — передаём активные виды животных (Собака, Кошка и др.).
     * 4. model.addAttribute("breeds", ...)                       — передаём активные породы животных.
     * 5. model.addAttribute("genders", Gender.values())          — передаём все варианты пола из перечисления Gender.
     * 6. return "pet/form"                                       — открываем шаблон src/main/resources/templates/pet/form.html.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        PetFormDto form = new PetFormDto();
        model.addAttribute("pet", form);
        populateFormDictionaries(model, null);
        return "pet/form";
    }

    /**
     * Обработчик GET-запроса на адрес /pets/{id}/edit — открывает форму для редактирования питомца.
     *
     * Как работает этот метод:
     * - @PathVariable Long id — извлекает числовой ID питомца прямо из адреса URL (например, /pets/5/edit);
     * - загружает в форму список пород именно для того вида животного, который уже указан у питомца.
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        PetFormDto form = petService.getPetFormById(id);
        model.addAttribute("pet", form);
        populateFormDictionaries(model, form.getSpeciesId());
        return "pet/form";
    }

    /**
     * Обработчик POST-запроса на адрес /pets/save — проверяет и сохраняет данные формы в БД.
     *
     * Как работает этот метод:
     * - @Valid @ModelAttribute("pet") PetFormDto form — Spring собирает поля из HTML-формы в объект PetFormDto
     *   и запускает проверку всех аннотаций валидации (@NotBlank, @NotNull, @PastOrPresent и др.);
     * - BindingResult bindingResult — обязательный параметр сразу после @Valid, куда Spring складывает
     *   найденные ошибки валидации (если они есть, возвращаем пользователя обратно на форму с подсказками);
     * - return "redirect:/pets" — паттерн Post-Redirect-Get (PRG): после успешного сохранения
     *   перенаправляем браузер на список, чтобы при обновлении страницы (F5) форма не отправилась повторно.
     */
    @PostMapping("/save")
    public String savePet(@Valid @ModelAttribute("pet") PetFormDto form,
                          BindingResult bindingResult,
                          Model model) {
        if (bindingResult.hasErrors()) {
            populateFormDictionaries(model, form.getSpeciesId());
            return "pet/form";
        }
        petService.savePet(form);
        return "redirect:/pets";
    }

    /**
     * Обработчик POST-запроса на адрес /pets/{id}/archive — переводит питомца в архив (Soft Delete).
     */
    @PostMapping("/{id}/archive")
    public String archivePet(@PathVariable Long id) {
        petService.archivePet(id);
        return "redirect:/pets";
    }

    /**
     * HTMX-эндпоинт: возвращает только HTML-фрагмент выпадающего списка пород для выбранного вида животного.
     *
     * Как работает связка HTMX + Thymeleaf:
     * 1. Когда пользователь меняет вид животного в <select id="speciesId">, HTMX отправляет фоновый GET-запрос
     *    на /pets/breeds?speciesId=1 (без перезагрузки всей страницы!).
     * 2. @RequestParam(required = false) Long speciesId — принимает ID выбранного вида из параметров запроса.
     * 3. return "pet/form :: breedOptions" — Thymeleaf рендерит не всю страницу, а только маленький кусочек
     *    (фрагмент th:fragment="breedOptions") внутри шаблона templates/pet/form.html.
     */
    @GetMapping("/breeds")
    public String loadBreedsFragment(@RequestParam(required = false) Long speciesId, Model model) {
        model.addAttribute("breeds", petService.getActiveBreedsBySpecies(speciesId));
        model.addAttribute("selectedBreedId", null);
        return "pet/form :: breedOptions";
    }

    /**
     * Вспомогательный метод для наполнения Model справочниками формы.
     * Устраняет дублирование кода в методах showCreateForm, showEditForm и savePet (при ошибках валидации).
     */
    private void populateFormDictionaries(Model model, Long speciesId) {
        model.addAttribute("owners", petService.getAllOwnersForSelect());
        model.addAttribute("speciesList", petService.getAllActiveSpecies());
        model.addAttribute("breeds", petService.getActiveBreedsBySpecies(speciesId));
        model.addAttribute("genders", Gender.values());
    }
}
