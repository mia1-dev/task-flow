package controller;

import model.Task;
import model.User;
import exception.InvalidTaskException;
import exception.UserNotFoundException;
import database.DatabaseManager;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskController {
    private Map<String, List<Task>> userTasksMap;
    private User currentUser;
    private final DatabaseManager dbManager;
    
    public TaskController() {
        this.dbManager = DatabaseManager.getInstance();
        loadData();
    }
    
    private void loadData() {
        try {
            userTasksMap = dbManager.loadData();
            if (userTasksMap == null) {
                userTasksMap = new HashMap<>();
            }
        } catch (Exception e) {
            System.err.println(" خطا در بارگذاری داده: " + e.getMessage());
            userTasksMap = new HashMap<>();
        }
    }
    
    private void saveData() {
        try {
            dbManager.saveData(userTasksMap);
        } catch (Exception e) {
            System.err.println(" خطا در ذخیره داده: " + e.getMessage());
        }
    }
    
    public boolean login(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        String trimmedUsername = username.trim();
        
        if (!userTasksMap.containsKey(trimmedUsername)) {
            userTasksMap.put(trimmedUsername, new ArrayList<>());
            saveData();
        }
        
        currentUser = new User(trimmedUsername);
        return true;
    }
    
    public User getCurrentUser() {
        if (currentUser == null) {
            throw new UserNotFoundException("کاربر جاری وارد نشده است");
        }
        return currentUser;
    }
    
    public String getCurrentUsername() {
        return getCurrentUser().username();
    }
    
    public void addTask(String title, int priority, String deadline) throws InvalidTaskException {
        if (currentUser == null) {
            throw new UserNotFoundException("ابتدا باید وارد سیستم شوید");
        }
        
        Task task = new Task(title, priority, deadline);
        List<Task> userTasks = userTasksMap.get(getCurrentUsername());
        
        synchronized (userTasks) {
            userTasks.add(task);
            saveData();
        }
    }
    
    public List<Task> getAllTasks() {
        if (currentUser == null) {
            throw new UserNotFoundException("ابتدا باید وارد سیستم شوید");
        }
        
        List<Task> userTasks = userTasksMap.get(getCurrentUsername());
        synchronized (userTasks) {
            return List.copyOf(userTasks);
        }
    }

    public boolean updateTask(int index, String newTitle, Integer newPriority, String newDeadline) throws InvalidTaskException {
        if (currentUser == null) {
            throw new UserNotFoundException("ابتدا باید وارد سیستم شوید");
        }
        
        List<Task> userTasks = userTasksMap.get(getCurrentUsername());
        
        synchronized (userTasks) {
            if (index < 0 || index >= userTasks.size()) {
                return false;
            }
            
            Task task = userTasks.get(index);
            
            if (newTitle != null && !newTitle.trim().isEmpty()) {
                task.setTitle(newTitle);
            }
            
            if (newPriority != null) {
                task.setPriority(newPriority);
            }
            
            if (newDeadline != null && !newDeadline.trim().isEmpty()) {
                task.setDeadline(newDeadline);
            }
            
            saveData();
            return true;
        }
    }
    
    public boolean deleteTask(int index) {
        if (currentUser == null) {
            throw new UserNotFoundException("ابتدا باید وارد سیستم شوید");
        }
        
        List<Task> userTasks = userTasksMap.get(getCurrentUsername());
        
        synchronized (userTasks) {
            if (index < 0 || index >= userTasks.size()) {
                return false;
            }
            
            userTasks.remove(index);
            saveData();
            return true;
        }
    }
    
    public boolean toggleTaskCompletion(int index) {
        if (currentUser == null) {
            throw new UserNotFoundException("ابتدا باید وارد سیستم شوید");
        }
        
        List<Task> userTasks = userTasksMap.get(getCurrentUsername());
        
        synchronized (userTasks) {
            if (index < 0 || index >= userTasks.size()) {
                return false;
            }
            
            Task task = userTasks.get(index);
            task.setCompleted(!task.isCompleted());
            saveData();
            return true;
        }
    }
    
    public List<Task> getPrioritizedTasks() {
        List<Task> allTasks = getAllTasks();
        PriorityQueue<Task> priorityQueue = new PriorityQueue<>(allTasks);
        List<Task> prioritizedList = new ArrayList<>();
        
        while (!priorityQueue.isEmpty()) {
            prioritizedList.add(priorityQueue.poll());
        }
        
        return Collections.unmodifiableList(prioritizedList);
    }
    
    // ====== FASE 5: Stream API Methods ======
    
    public List<Task> getIncompletePastDeadlineTasks() {
        List<Task> allTasks = getAllTasks();
        LocalDate today = LocalDate.now();
        
        return allTasks.stream()
            .filter(task -> !task.isCompleted())
            .filter(task -> task.getDeadline().isBefore(today))
            .collect(Collectors.toList());
    }
    
    public Map<Boolean, List<Task>> groupTasksByStatus() {
        List<Task> allTasks = getAllTasks();
        
        return allTasks.stream()
            .collect(Collectors.groupingBy(Task::isCompleted));
    }
    
    public double getCompletionPercentage() {
        List<Task> allTasks = getAllTasks();
        
        if (allTasks.isEmpty()) {
            return 0.0;
        }
        
        long totalTasks = allTasks.size();
        long completedTasks = allTasks.stream()
            .filter(Task::isCompleted)
            .count();
        
        return (completedTasks * 100.0) / totalTasks;
    }

    public Map<String, Object> getStatistics() {
        List<Task> allTasks = getAllTasks();
        
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalTasks", allTasks.size());
        
        Map<Boolean, Long> statusCount = allTasks.stream()
            .collect(Collectors.groupingBy(Task::isCompleted, Collectors.counting()));
        stats.put("completed", statusCount.getOrDefault(true, 0L));
        stats.put("incomplete", statusCount.getOrDefault(false, 0L));
        
        stats.put("completionPercentage", getCompletionPercentage());
        
        OptionalDouble avgPriority = allTasks.stream()
            .mapToInt(Task::getPriority)
            .average();
        stats.put("averagePriority", avgPriority.orElse(0.0));
        
        Map<Integer, Long> tasksByPriority = allTasks.stream()
            .collect(Collectors.groupingBy(Task::getPriority, Collectors.counting()));
        stats.put("tasksByPriority", tasksByPriority);
        
        return stats;
    }
}