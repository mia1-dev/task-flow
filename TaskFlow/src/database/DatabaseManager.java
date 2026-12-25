package database;

import model.Task;
import exception.InvalidTaskException;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DatabaseManager {
    private static class Holder {
        private static final DatabaseManager INSTANCE = new DatabaseManager();
    }

    public static DatabaseManager getInstance() {
        return Holder.INSTANCE;
    }

    private DatabaseManager() {}

    private static final String DATA_FILE = "data/tasks.txt";

    public void saveData(Map<String, List<Task>> userTasksMap) throws IOException {
        File dataDir = new File("data");

        if (!dataDir.exists()) {
            boolean created = dataDir.mkdirs();
            if (!created) {
                throw new IOException("خطا در ایجاد پوشه data");
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Map.Entry<String, List<Task>> entry : userTasksMap.entrySet()) {
                String username = entry.getKey();
                List<Task> tasks = entry.getValue();

                writer.write("USER:" + username);
                writer.newLine();

                for (Task task : tasks) {
                    writer.write("TASK:" + task.toFileString());
                    writer.newLine();
                }

                writer.write("END_USER");
                writer.newLine();
            }
        }
    }

    public Map<String, List<Task>> loadData() throws IOException {
        Map<String, List<Task>> userTasksMap = new ConcurrentHashMap<>();
        File file = new File(DATA_FILE);

        if (!file.exists()) {
            return userTasksMap;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            String currentUser = null;
            List<Task> currentTasks = null;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("USER:")) {
                    if (currentUser != null) {
                        userTasksMap.put(currentUser, currentTasks);
                    }

                    currentUser = line.substring(5);
                    currentTasks = new ArrayList<>();
                } else if (line.startsWith("TASK:") && currentTasks != null) {
                    try {
                        String taskData = line.substring(5);
                        Task task = Task.fromFileString(taskData);
                        currentTasks.add(task);
                    } catch (InvalidTaskException e) {
                        System.err.println("خطا در خواندن تسک: " + e.getMessage());
                    }
                } else if (line.equals("END_USER")) {
                    if (currentUser != null) {
                        userTasksMap.put(currentUser, currentTasks);
                        currentUser = null;
                        currentTasks = null;
                    }
                }
            }

            if (currentUser != null) {
                userTasksMap.put(currentUser, currentTasks);
            }
        }

        return userTasksMap;
    }
}