package todolist;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TodoManager implements Serializable {
    private final List<TodoItem> items;

    public TodoManager() { items = new ArrayList<>(); }

    public void addItem(TodoItem item) { items.add(item); }

    public void removeItem(int index) {
        if(index >= 0 && index < items.size()) items.remove(index);
    }

    public void toggleCompleted(int index) {
        if(index >= 0 && index < items.size()) {
            TodoItem item = items.get(index);
            item.setCompleted(!item.isCompleted());
        }
    }

    public void editItem(int index, String title, String desc, int priority, LocalDate deadline) {
        if(index >= 0 && index < items.size()) {
            TodoItem item = items.get(index);
            item.setTitle(title);
            item.setDescription(desc);
            item.setPriority(priority);
            item.setDeadline(deadline);
        }
    }

    public List<TodoItem> getItems() { return items; }

    // Sort by Priority
    public void sortByPriority() { items.sort(Comparator.comparingInt(TodoItem::getPriority)); }

    // Sort by Deadline
    public void sortByDeadline() {
        items.sort((a,b) -> {
            if(a.getDeadline()==null) return 1;
            if(b.getDeadline()==null) return -1;
            return a.getDeadline().compareTo(b.getDeadline());
        });
    }

    // Save and Load
    public void saveToFile(String filename) throws IOException {
        try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(items);
        }
    }

    public void loadFromFile(String filename) throws IOException, ClassNotFoundException {
        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            List<TodoItem> loaded = (List<TodoItem>) in.readObject();
            items.clear();
            items.addAll(loaded);
        }
    }
}
