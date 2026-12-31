package io.github.xatalvix.happytail.pet;

import io.github.xatalvix.happytail.client.Client;
import io.github.xatalvix.happytail.client.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервисный слой (Service) для работы с питомцами.
 *
 * Архитектурная цепочка прохождения данных в Spring-приложении:
 * БД -> Repository (запрос к таблицам) -> Service (бизнес-логика) -> DTO (упаковка обработанных данных)
 *    -> Controller (передача в Model) -> Thymeleaf (отрисовка HTML-страницы).
 *
 * Сервис — это связующее звено между базой данных и веб-слоем:
 * здесь находится бизнес-логика, работа со справочниками и преобразование между Entity и DTO.
 * Контроллер общается только с этим классом и не обращается к репозиториям напрямую.
 *
 * Аннотации класса:
 * - @Service — говорит Spring создать один экземпляр этого класса (бин) и управлять им.
 */
@Service
public class PetService {

    // Зависимость от репозитория. 'final' гарантирует, что ссылка не изменится после создания сервиса.
    // Зависимости от репозиториев. 'final' гарантирует, что ссылки не изменятся после создания сервиса.
    private final PetRepository petRepository;
    private final ClientRepository clientRepository;
    private final SpeciesRepository speciesRepository;
    private final BreedRepository breedRepository;

    /**
     * Внедрение зависимостей (Dependency Injection) через конструктор.
     * Spring сам находит все 4 репозитория и передаёт их сюда при запуске приложения.
     */
    public PetService(PetRepository petRepository,
                      ClientRepository clientRepository,
                      SpeciesRepository speciesRepository,
                      BreedRepository breedRepository) {
        this.petRepository = petRepository;
        this.clientRepository = clientRepository;
        this.speciesRepository = speciesRepository;
        this.breedRepository = breedRepository;
    }

    /**
     * Метод сервисного слоя: достаёт всех активных питомцев (active = true) из БД одним оптимизированным запросом
     * и превращает каждого в плоский объект PetListItemDto для вывода в HTML-таблицу.
     *
     * Как работает этот метод:
     * - getAllActivePets() — обычный метод с телом, который вызывается из контроллера (PetController);
     * - он связывает слой базы данных (PetRepository) и слой представления (DTO), скрывая детали работы с БД;
     * - @Transactional(readOnly = true) открывает транзакцию только на чтение, удерживает сессию Hibernate
     *   до завершения метода и отключает отслеживание изменений (dirty checking), ускоряя чтение из БД.
     *
     * Этапы конвейера Stream API:
     * 1. findAllActiveWithDetails() — вызываем метод репозитория и получаем список сущностей List<Pet>.
     * 2. .stream()                  — открываем поток для последовательной обработки элементов списка.
     * 3. .map(PetListItemDto::from) — каждый объект Pet конвертируем в PetListItemDto.
     * 4. .toList()                  — собираем результат в неизменяемый список List<PetListItemDto>.
     */
    @Transactional(readOnly = true)
    public List<PetListItemDto> getAllActivePets() {
        return petRepository.findAllActiveWithDetails()
                .stream()
                .map(PetListItemDto::from)
                .toList();
    }

    /**
     * Находит питомца по ID и упаковывает его в PetFormDto для открытия формы редактирования.
     */
    @Transactional(readOnly = true)
    public PetFormDto getPetFormById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Питомец с ID " + id + " не найден"));
        return PetFormDto.from(pet);
    }

    /**
     * Сохраняет нового питомца или обновляет существующего на основе данных из формы (PetFormDto).
     *
     * Как работает этот метод:
     * - @Transactional (без readOnly = true) открывает полноценную транзакцию на запись в БД:
     *   если на любом этапе произойдёт ошибка, все изменения автоматически откатятся (Rollback).
     *
     * Этапы сохранения:
     * 1. Определяем, создание это или редактирование:
     *    - если form.getId() == null -> создаём новый объект new Pet();
     *    - если form.getId() != null -> загружаем существующую запись из БД по ID.
     * 2. Находим связанные сущности (владельца, вид и необязательную породу) в справочниках по их ID.
     * 3. Переносим все поля из формы PetFormDto в сущность Pet (пустой номер чипа превращаем в null).
     * 4. Вызываем petRepository.save(pet) — Hibernate сам выполнит INSERT (для нового) или UPDATE (для старого).
     */
    @Transactional
    public void savePet(PetFormDto form) {
        // 1. Создаём новую сущность или достаём существующую для обновления
        Pet pet = (form.getId() == null)
                ? new Pet()
                : petRepository.findById(form.getId())
                .orElseThrow(() -> new IllegalArgumentException("Питомец с ID " + form.getId() + " не найден"));

        // 2. Загружаем обязательные связи (владельца и вид животного) по их ID
        Client owner = clientRepository.findById(form.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("Владелец с ID " + form.getOwnerId() + " не найден"));
        Species species = speciesRepository.findById(form.getSpeciesId())
                .orElseThrow(() -> new IllegalArgumentException("Вид животного с ID " + form.getSpeciesId() + " не найден"));

        // Порода необязательна: если breedId не выбран, ставим null
        Breed breed = (form.getBreedId() != null)
                ? breedRepository.findById(form.getBreedId()).orElse(null)
                : null;

        // 3. Заполняем поля сущности данными из формы
        pet.setName(form.getName().trim());
        pet.setOwner(owner);
        pet.setSpecies(species);
        pet.setBreed(breed);
        pet.setGender(form.getGender());
        pet.setBirthDate(form.getBirthDate());
        pet.setWeight(form.getWeight());
        // Пустую строку в номере чипа заменяем на null, чтобы не сработало ограничение UNIQUE в БД на пустых строках
        pet.setChipNumber(form.getChipNumber() != null && !form.getChipNumber().isBlank()
                ? form.getChipNumber().trim()
                : null);
        pet.setNotes(form.getNotes() != null && !form.getNotes().isBlank()
                ? form.getNotes().trim()
                : null);

        // 4. Сохраняем в базу данных
        petRepository.save(pet);
    }

    /**
     * Переводит питомца в архив (паттерн Soft Delete — "мягкое удаление").
     * Запись остаётся в БД для истории визитов, но скрывается из основного списка (active = false).
     */
    @Transactional
    public void archivePet(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Питомец с ID " + id + " не найден"));
        pet.setActive(false);
        petRepository.save(pet);
    }

    /** Возвращает всех клиентов, отсортированных по ФИО, для выпадающего списка в форме. */
    @Transactional(readOnly = true)
    public List<Client> getAllOwnersForSelect() {
        return clientRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    /** Возвращает все активные виды животных для выпадающего списка в форме. */
    @Transactional(readOnly = true)
    public List<Species> getAllActiveSpecies() {
        return speciesRepository.findAllByActiveTrueOrderByNameAsc();
    }

    /** Возвращает активные породы для конкретного вида животного (для HTMX и редактирования). */
    @Transactional(readOnly = true)
    public List<Breed> getActiveBreedsBySpecies(Long speciesId) {
        if (speciesId == null) {
            return List.of();
        }
        return breedRepository.findAllBySpeciesIdAndActiveTrueOrderByNameAsc(speciesId);
    }
}
