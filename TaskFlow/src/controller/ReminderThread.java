package controller;

import model.Task;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class ReminderThread implements Runnable {
    private final TaskController controller;
    private volatile boolean running = true;
    private final Set<String> remindedTasks = new HashSet<>();

    public ReminderThread(TaskController controller) {
        this.controller = controller;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                // استفاده از TimeUnit برای خواناتر شدن کد
                TimeUnit.SECONDS.sleep(10);

                checkReminders();

            } catch (InterruptedException e) {
                // نخ متوقف شد
                Thread.currentThread().interrupt();
                running = false;
                break;
            } catch (Exception e) {
                // خطاهای دیگه رو نادیده بگیر
                // ولی برای جلوگیری از Busy-Waiting، یه کم صبر کن
                try {
                    TimeUnit.MILLISECONDS.sleep(100);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private void checkReminders() {
        try {
            List<Task> tasks = controller.getAllTasks();

            if (tasks == null || tasks.isEmpty()) {
                return;
            }

            synchronized (tasks) {
                // پاک کردن وظایفی که دیگه اولویت بالا ندارن یا انجام شدن
                remindedTasks.removeIf(taskKey -> {
                    String title = taskKey.split("\\|")[0];
                    for (Task task : tasks) {
                        if (task.getTitle().equals(title) &&
                                (task.isCompleted() || task.getPriority() < 4)) {
                            return true;
                        }
                    }
                    return false;
                });

                boolean hasNewReminder = false;

                for (Task task : tasks) {
                    if (!task.isCompleted() && task.getPriority() >= 4) {
                        String taskKey = task.getTitle() + "|" + task.getPriority();

                        if (!remindedTasks.contains(taskKey)) {
                            if (!hasNewReminder) {
                                System.out.println("\nيادآوري وظايف اولويت بالا");
                                hasNewReminder = true;
                            }

                            System.out.println("   " + task.getTitle() +
                                    " | اولويت: " + task.getPriority() +
                                    " | مهلت: " + task.getDeadline());

                            remindedTasks.add(taskKey);
                        }
                    }
                }
            }

        } catch (Exception e) {
            // خطا رو نادیده بگیر
        }
    }
}