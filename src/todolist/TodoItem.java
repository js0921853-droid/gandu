package todolist;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TodoItem implements Serializable {
    private String title;
    private String description;
    private boolean completed;
    private int priority; // 1=High, 2=Medium, 3=Low
    private LocalDate deadline;

    public TodoItem(String title, String description, int priority, LocalDate deadline) {
        this.title = title;
        this.description = description;
        this.completed = false;
        this.priority = priority;
        this.deadline = deadline;
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    @Override
    public String toString() {
        String status = completed ? "[✓]" : "[ ]";
        String prio = switch(priority) {
            case 1 -> "High";
            case 2 -> "Medium";
            default -> "Low";
        };
        String deadlineStr = (deadline != null) ? deadline.format(DateTimeFormatter.ISO_DATE) : "No Deadline";
        return status + " " + title + " | Priority: " + prio + " | Deadline: " + deadlineStr;
    }
}
