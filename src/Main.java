import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// ==================== 1. Базовый класс Task ====================
class Task {
    private String title;
    private String description;
    private LocalDateTime createdAt;

    // Конструктор с 3 параметрами
    public Task(String title, String description, LocalDateTime createdAt) {
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        // Увеличиваем статический счётчик в TaskManager при создании любой задачи
        TaskManager.registerCreatedTask();
    }

    // Перегрузка конструктора + вызов другого конструктора через this()
    public Task(String title, String description) {
        this(title, description, LocalDateTime.now());
    }

    public Task(String title) {
        this(title, "");
    }

    // Геттеры и сеттеры (инкапсуляция)
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "Task{title='" + title + "', description='" + description +
                "', createdAt=" + createdAt.format(fmt) + "}";
    }
}

// ==================== 2. Наследник DeadlineTask ====================
class DeadlineTask extends Task {
    private LocalDateTime deadline;

    public DeadlineTask(String title, String description, LocalDateTime deadline) {
        super(title, description); // вызов конструктора базового класса
        this.deadline = deadline;
    }

    public DeadlineTask(String title, String description, LocalDateTime createdAt, LocalDateTime deadline) {
        super(title, description, createdAt);
        this.deadline = deadline;
    }

    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "DeadlineTask{title='" + getTitle() + "', description='" + getDescription() +
                "', createdAt=" + getCreatedAt().format(fmt) +
                ", deadline=" + deadline.format(fmt) + "}";
    }
}

// ==================== 3. Наследник RecurringTask ====================
class RecurringTask extends Task {
    private String interval;
    private LocalDateTime startDate;

    public RecurringTask(String title, String description, String interval, LocalDateTime startDate) {
        super(title, description);
        this.interval = interval;
        this.startDate = startDate;
    }

    public RecurringTask(String title, String description, LocalDateTime createdAt,
                         String interval, LocalDateTime startDate) {
        super(title, description, createdAt);
        this.interval = interval;
        this.startDate = startDate;
    }

    public String getInterval() { return interval; }
    public void setInterval(String interval) { this.interval = interval; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "RecurringTask{title='" + getTitle() + "', description='" + getDescription() +
                "', createdAt=" + getCreatedAt().format(fmt) +
                ", interval='" + interval + "', startDate=" + startDate.format(fmt) + "}";
    }
}

// ==================== 4. Класс TaskManager ====================
class TaskManager {
    // Статическое поле — количество созданных задач
    private static int createdTasksCount = 0;

    private final List<Task> tasks = new ArrayList<>();

    // Статический метод для получения количества созданных задач
    public static int getCreatedTasksCount() {
        return createdTasksCount;
    }

    // Внутренний статический метод для увеличения счётчика из конструктора Task
    static void registerCreatedTask() {
        createdTasksCount++;
    }

    // Добавление задачи любого типа (полиморфизм)
    public void addTask(Task task) {
        tasks.add(task);
    }

    // Перегруженные методы добавления задач разных типов
    public void addDeadlineTask(String title, String description, LocalDateTime deadline) {
        addTask(new DeadlineTask(title, description, deadline));
    }

    public void addRecurringTask(String title, String description, String interval, LocalDateTime startDate) {
        addTask(new RecurringTask(title, description, interval, startDate));
    }

    // Удаление задачи по названию
    public boolean removeTaskByTitle(String title) {
        return tasks.removeIf(t -> t.getTitle().equalsIgnoreCase(title));
    }

    // Просмотр всех задач, отсортированных по дате создания
    public List<Task> getAllTasksSortedByCreatedAt() {
        List<Task> copy = new ArrayList<>(tasks);
        copy.sort(Comparator.comparing(Task::getCreatedAt));
        return copy;
    }

    public void printAllTasks() {
        System.out.println("--- All tasks (sorted by creation date) ---");
        for (Task t : getAllTasksSortedByCreatedAt()) {
            System.out.println(t);
        }
    }

    public int getTasksCount() {
        return tasks.size();
    }
}

// ==================== 5. Главный класс Main ====================
public class Main {
    public static void main(String[] args) {
        TaskManager manager = new TaskManager();

        // Создаём задачи разных типов
        Task task1 = new Task("Buy groceries", "Milk, bread, eggs");
        DeadlineTask task2 = new DeadlineTask("Submit report",
                "Send quarterly report to boss",
                LocalDateTime.of(2026, 12, 30, 18, 0));
        RecurringTask task3 = new RecurringTask("Morning workout",
                "Push-ups and running",
                "daily",
                LocalDateTime.of(2026, 12, 22, 7, 0));

        // Добавляем в менеджер
        manager.addTask(task1);
        manager.addTask(task2);
        manager.addTask(task3);

        // Добавляем через перегруженные методы менеджера
        manager.addDeadlineTask("Pay bills", "Utilities payment",
                LocalDateTime.of(2026, 12, 25, 12, 0));
        manager.addRecurringTask("Team meeting", "Weekly sync", "weekly",
                LocalDateTime.of(2026, 12, 23, 10, 0));

        // Выводим все задачи, сортированные по дате создания
        manager.printAllTasks();

        // Демонстрируем геттеры и сеттеры
        System.out.println("\n--- Getters / Setters demo ---");
        System.out.println("Task1 title before: " + task1.getTitle());
        task1.setTitle("Buy groceries (updated)");
        task1.setDescription("Milk, bread, eggs, cheese");
        System.out.println("Task1 after: " + task1);

        System.out.println("DeadlineTask deadline: " + task2.getDeadline());
        task2.setDeadline(LocalDateTime.of(2027, 1, 5, 12, 0));
        System.out.println("DeadlineTask new deadline: " + task2.getDeadline());

        System.out.println("RecurringTask interval before: " + task3.getInterval());
        task3.setInterval("weekly");
        System.out.println("RecurringTask after: " + task3);

        // Демонстрируем удаление
        System.out.println("\n--- Remove demo ---");
        manager.removeTaskByTitle("Pay bills");
        manager.printAllTasks();

        // Статический счётчик созданных задач
        System.out.println("\nTotal created tasks (static counter): "
                + TaskManager.getCreatedTasksCount());
        System.out.println("Tasks currently in manager: " + manager.getTasksCount());
    }
}