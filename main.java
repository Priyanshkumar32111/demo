package com.example.taskmanager;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// --- Model ---
class Task {
    private Long id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private boolean completed;

    public Task() {}
    public Task(Long id, String title, String description, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.completed = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", dueDate=" + dueDate +
                ", completed=" + completed +
                '}';
    }
}

// --- Repository (in-memory) ---
interface TaskRepository {
    Task save(Task task);
    Optional<Task> findById(Long id);
    List<Task> findAll();
    void deleteById(Long id);
}

class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private long sequence = 0L;

    @Override
    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(++sequence);
        }
        tasks.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public void deleteById(Long id) {
        tasks.remove(id);
    }
}

// --- Service Layer ---
class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task createTask(String title, String description, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        Task task = new Task(null, title, description, dueDate);
        return repository.save(task);
    }

    public Task markCompleted(Long id) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found"));
        task.setCompleted(true);
        return repository.save(task);
    }

    public Task updateTask(Long id, String newTitle, String newDescription, LocalDate newDueDate) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found"));
        if (newTitle != null) task.setTitle(newTitle);
        if (newDescription != null) task.setDescription(newDescription);
        if (newDueDate != null) task.setDueDate(newDueDate);
        return repository.save(task);
    }

    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    public void deleteTask(Long id) {
        repository.deleteById(id);
    }
}

// --- Controller Simulation ---
public class TaskManagerApp {

    public static void main(String[] args) {
        TaskRepository repo = new InMemoryTaskRepository();
        TaskService service = new TaskService(repo);

        // Create tasks
        service.createTask("Write documentation", "Prepare project documentation", LocalDate.now().plusDays(5));
        service.createTask("Implement feature X", "Develop and test feature X", LocalDate.now().plusDays(10));
        service.createTask("Fix bug Y", "Resolve critical bug Y", LocalDate.now().plusDays(2));

        // Display tasks
        System.out.println("All tasks:");
        service.getAllTasks().forEach(System.out::println);

        // Update a task
        System.out.println("\nUpdating Task 2...");
        service.updateTask(2L, "Implement feature X v2", "Update scope", LocalDate.now().plusDays(15));
        System.out.println(service.getAllTasks());

        // Mark complete
        System.out.println("\nMarking Task 3 complete...");
        service.markCompleted(3L);
        System.out.println(service.getAllTasks());

        // Delete a task
        System.out.println("\nDeleting Task 1...");
        service.deleteTask(1L);
        System.out.println(service.getAllTasks());
    }
}
