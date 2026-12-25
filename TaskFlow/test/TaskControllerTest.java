package test;

import controller.TaskController;
import model.Task;
import exception.InvalidTaskException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class TaskControllerTest {

    private TaskController controller;

    @BeforeEach
    public void setUp() {
        controller = new TaskController();
        controller.login("testUser_" + System.currentTimeMillis());
    }

    @Test
    public void testAddTask() throws InvalidTaskException {
        controller.addTask("تست 1", 3, "2025-12-31");
        List<Task> tasks = controller.getAllTasks();
        assertEquals(1, tasks.size());
        assertEquals("تست 1", tasks.getFirst().getTitle());
    }

    @Test
    public void testAddTaskWithInvalidPriority() {
        assertThrows(InvalidTaskException.class, () -> controller.addTask("تست 2", 10, "2025-12-31"));
    }

    @Test
    public void testAddTaskWithEmptyTitle() {
        assertThrows(InvalidTaskException.class, () -> controller.addTask("", 3, "2025-12-31"));
    }

    @Test
    public void testToggleTaskCompletion() throws InvalidTaskException {
        controller.addTask("تست 4", 4, "2025-12-31");
        controller.toggleTaskCompletion(0);
        List<Task> tasks = controller.getAllTasks();
        assertTrue(tasks.getFirst().isCompleted());
    }

    @Test
    public void testGetPrioritizedTasks() throws InvalidTaskException {
        controller.addTask("اولويت كم", 1, "2025-12-31");
        controller.addTask("اولويت زياد", 5, "2025-12-31");
        controller.addTask("اولويت متوسط", 3, "2025-12-31");

        List<Task> prioritized = controller.getPrioritizedTasks();
        assertEquals(5, prioritized.getFirst().getPriority());
    }

    @Test
    public void testGetCompletionPercentage() throws InvalidTaskException {
        controller.addTask("وظيفه 1", 3, "2025-12-31");
        controller.addTask("وظيفه 2", 4, "2025-12-31");
        controller.toggleTaskCompletion(0);

        double percentage = controller.getCompletionPercentage();
        assertEquals(50.0, percentage, 0.01);
    }
}