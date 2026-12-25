package view;

import controller.TaskController;
import controller.ReminderThread;
import model.Task;
import exception.InvalidTaskException;
import exception.UserNotFoundException;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleView {
    private final TaskController controller;
    private final Scanner scanner;
    private ReminderThread reminderThread;
    private Thread reminderThreadInstance;
    private boolean isLoggedIn = false;

    public ConsoleView() {
        this.controller = new TaskController();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("سیستم مدیریت وظایف TaskFlow");
        System.out.println();

        while (true) {
            try {
                if (!isLoggedIn) {
                    showLoginMenu();
                } else {
                    showMainMenu();
                }
            } catch (Exception e) {
                System.err.println("خطا: " + e.getMessage());
            }
        }
    }

    private void showLoginMenu() {
        System.out.println("\nمنوي ورود:");
        System.out.println("1. ورود / ثبت نام");
        System.out.println("2. خروج");
        System.out.print("انتخاب: ");

        String choice = scanner.nextLine().trim();

        if (choice.equals("1")) {
            login();
        } else if (choice.equals("2")) {
            System.out.println("اتمام");
            if (reminderThread != null) {
                reminderThread.stop();
                try {
                    reminderThreadInstance.join(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            scanner.close();
            System.exit(0);
        } else {
            System.out.println("انتخاب نامعتبر");
        }
    }

    private void login() {
        System.out.print("نام کاربري: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("نام کاربري نمي تواند خالي باشد");
            return;
        }

        if (controller.login(username)) {
            isLoggedIn = true;
            System.out.println("خوش آمديد " + username);

            startReminderThread();
        } else {
            System.out.println("خطا در ورود");
        }
    }

    private void startReminderThread() {
        if (reminderThread != null) {
            reminderThread.stop();
        }

        reminderThread = new ReminderThread(controller);
        reminderThreadInstance = new Thread(reminderThread);
        reminderThreadInstance.setDaemon(true);
        reminderThreadInstance.start();
        System.out.println("نخ يادآوري پس زمينه فعال شد");
    }

    private void showMainMenu() {
        System.out.println("\nمنوي اصلي (کاربر: " + controller.getCurrentUsername() + "):");
        System.out.println("1. مشاهده همه وظایف");
        System.out.println("2. افزودن وظیفه جدید");
        System.out.println("3. ویرایش وظیفه");
        System.out.println("4. حذف وظیفه");
        System.out.println("5. تغییر وضعیت انجام وظیفه");
        System.out.println("6. مشاهده وظایف اولویت دار");
        System.out.println("7. نمایش آمار و گزارش ها");
        System.out.println("8. نمایش وظایف عقب افتاده");
        System.out.println("9. گروه بندی وظایف بر اساس وضعیت");
        System.out.println("10. خروج از حساب کاربری");
        System.out.println("11. خروج از برنامه");
        System.out.print("انتخاب: ");

        String choice = scanner.nextLine().trim();

        try {
            switch (choice) {
                case "1":
                    showAllTasks();
                    break;
                case "2":
                    addTask();
                    break;
                case "3":
                    updateTask();
                    break;
                case "4":
                    deleteTask();
                    break;
                case "5":
                    toggleTask();
                    break;
                case "6":
                    showPrioritizedTasks();
                    break;
                case "7":
                    showStatistics();
                    break;
                case "8":
                    showIncompletePastDeadlineTasks();
                    break;
                case "9":
                    showGroupedTasks();
                    break;
                case "10":
                    logout();
                    break;
                case "11":
                    System.out.println("اتمام");
                    if (reminderThread != null) {
                        reminderThread.stop();
                        try {
                            reminderThreadInstance.join(1000);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("انتخاب نامعتبر");
            }
        } catch (InvalidTaskException e) {
            System.err.println("خطاي اعتبارسنجي: " + e.getMessage());
        } catch (UserNotFoundException e) {
            System.err.println(e.getMessage());
        } catch (Exception e) {
            System.err.println("خطا: " + e.getMessage());
        }
    }

    private void showAllTasks() {
        List<Task> tasks = controller.getAllTasks();

        if (tasks.isEmpty()) {
            System.out.println("هيچ وظيفه اي وجود ندارد.");
        } else {
            System.out.println("\nليست وظایف:");
            for (int i = 0; i < tasks.size(); i++) {
                System.out.println((i + 1) + ". " + tasks.get(i));
            }
        }
    }

    private void addTask() throws InvalidTaskException {
        System.out.print("عنوان وظیفه: ");
        String title = scanner.nextLine().trim();

        System.out.print("اولویت (1 تا 5): ");
        String priorityStr = scanner.nextLine().trim();
        int priority;
        try {
            priority = Integer.parseInt(priorityStr);
        } catch (NumberFormatException e) {
            throw new InvalidTaskException("اولویت باید عدد باشد");
        }

        System.out.print("مهلت (yyyy-MM-dd): ");
        String deadline = scanner.nextLine().trim();

        controller.addTask(title, priority, deadline);
        System.out.println("وظیفه با موفقیت اضافه شد");
    }

    private void updateTask() throws InvalidTaskException {
        showAllTasks();
        List<Task> tasks = controller.getAllTasks();

        if (tasks.isEmpty()) {
            return;
        }

        System.out.print("شماره وظیفه برای ویرایش: ");
        String indexStr = scanner.nextLine().trim();
        int index;
        try {
            index = Integer.parseInt(indexStr) - 1;
        } catch (NumberFormatException e) {
            throw new InvalidTaskException("شماره باید عدد باشد");
        }

        System.out.print("عنوان جدید (Enter برای عدم تغییر): ");
        String newTitle = scanner.nextLine().trim();
        if (newTitle.isEmpty()) {
            newTitle = null;
        }

        System.out.print("اولویت جدید (1-5, Enter برای عدم تغییر): ");
        String newPriorityStr = scanner.nextLine().trim();
        Integer newPriority = null;
        if (!newPriorityStr.isEmpty()) {
            try {
                newPriority = Integer.parseInt(newPriorityStr);
            } catch (NumberFormatException e) {
                throw new InvalidTaskException("اولویت باید عدد باشد");
            }
        }

        System.out.print("مهلت جدید (yyyy-MM-dd, Enter برای عدم تغییر): ");
        String newDeadline = scanner.nextLine().trim();
        if (newDeadline.isEmpty()) {
            newDeadline = null;
        }

        if (controller.updateTask(index, newTitle, newPriority, newDeadline)) {
            System.out.println("وظیفه با موفقیت ویرایش شد");
        } else {
            System.out.println("شماره وظیفه نامعتبر");
        }
    }

    private void deleteTask() {
        showAllTasks();
        List<Task> tasks = controller.getAllTasks();

        if (tasks.isEmpty()) {
            return;
        }

        System.out.print("شماره وظیفه برای حذف: ");
        String indexStr = scanner.nextLine().trim();
        int index;
        try {
            index = Integer.parseInt(indexStr) - 1;
        } catch (NumberFormatException e) {
            System.out.println("شماره باید عدد باشد");
            return;
        }

        if (controller.deleteTask(index)) {
            System.out.println("وظیفه با موفقیت حذف شد");
        } else {
            System.out.println("شماره وظیفه نامعتبر");
        }
    }

    private void toggleTask() {
        showAllTasks();
        List<Task> tasks = controller.getAllTasks();

        if (tasks.isEmpty()) {
            return;
        }

        System.out.print("شماره وظیفه برای تغییر وضعیت: ");
        String indexStr = scanner.nextLine().trim();
        int index;
        try {
            index = Integer.parseInt(indexStr) - 1;
        } catch (NumberFormatException e) {
            System.out.println("شماره باید عدد باشد");
            return;
        }

        if (controller.toggleTaskCompletion(index)) {
            System.out.println("وضعیت وظیفه تغییر کرد");
        } else {
            System.out.println("شماره وظیفه نامعتبر");
        }
    }

    private void showPrioritizedTasks() {
        List<Task> tasks = controller.getPrioritizedTasks();

        if (tasks.isEmpty()) {
            System.out.println("هيچ وظيفه اي وجود ندارد.");
        } else {
            System.out.println("\nوظایف اولویت دار (بالاترین اولویت در بالا):");
            for (int i = 0; i < tasks.size(); i++) {
                System.out.println((i + 1) + ". " + tasks.get(i));
            }
        }
    }

    private void showStatistics() {
        Map<String, Object> stats = controller.getStatistics();

        System.out.println("\nآمار و گزارش ها:");
        System.out.println("تعداد کل وظایف: " + stats.get("totalTasks"));
        System.out.println("انجام شده: " + stats.get("completed"));
        System.out.println("انجام نشده: " + stats.get("incomplete"));

        Object completionObj = stats.get("completionPercentage");
        double completionPercentage = 0.0;
        if (completionObj instanceof Double) {
            completionPercentage = (Double) completionObj;
        } else if (completionObj instanceof Integer) {
            completionPercentage = ((Integer) completionObj).doubleValue();
        }
        System.out.println("درصد تکمیل: " + String.format("%.1f%%", completionPercentage));

        Object avgObj = stats.get("averagePriority");
        double avgPriority = 0.0;
        if (avgObj instanceof Double) {
            avgPriority = (Double) avgObj;
        } else if (avgObj instanceof Integer) {
            avgPriority = ((Integer) avgObj).doubleValue();
        }
        System.out.println("میانگین اولویت: " + String.format("%.2f", avgPriority));

        @SuppressWarnings("unchecked")
        Map<Integer, Long> tasksByPriority = (Map<Integer, Long>) stats.get("tasksByPriority");
        System.out.println("\nتوزیع اولویت ها:");
        for (int i = 1; i <= 5; i++) {
            long count = tasksByPriority.getOrDefault(i, 0L);
            System.out.println("   اولویت " + i + ": " + count + " وظیفه");
        }
    }

    private void showIncompletePastDeadlineTasks() {
        List<Task> tasks = controller.getIncompletePastDeadlineTasks();

        if (tasks.isEmpty()) {
            System.out.println("هيچ وظیفه عقب افتاده اي وجود ندارد");
        } else {
            System.out.println("\nوظایف عقب افتاده (انجام نشده با مهلت گذشته):");
            for (int i = 0; i < tasks.size(); i++) {
                System.out.println((i + 1) + ". " + tasks.get(i));
            }
        }
    }

    private void showGroupedTasks() {
        Map<Boolean, List<Task>> grouped = controller.groupTasksByStatus();

        System.out.println("\nگروه بندی وظایف بر اساس وضعیت:");

        System.out.println("\nانجام شده (" + grouped.getOrDefault(true, List.of()).size() + " وظیفه):");
        for (Task task : grouped.getOrDefault(true, List.of())) {
            System.out.println("   " + task.getTitle() + " | اولویت: " + task.getPriority());
        }

        System.out.println("\nانجام نشده (" + grouped.getOrDefault(false, List.of()).size() + " وظیفه):");
        for (Task task : grouped.getOrDefault(false, List.of())) {
            System.out.println("   " + task.getTitle() + " | اولویت: " + task.getPriority());
        }
    }

    private void logout() {
        if (reminderThread != null) {
            reminderThread.stop();
            try {
                reminderThreadInstance.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        isLoggedIn = false;
        System.out.println("از حساب کاربری خارج شدید");
    }
}