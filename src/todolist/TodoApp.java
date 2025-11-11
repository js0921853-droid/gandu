package todolist;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class TodoApp extends JFrame {

    private final TodoManager manager;
    private final JPanel tasksPanel;
    private final JScrollPane scrollPane;
    private final JTextField titleField, searchField;
    private final JTextArea descField;
    private final JComboBox<String> priorityBox, filterBox;
    private final JTextField deadlineField;
    private final JProgressBar progressBar;
    private final JLabel progressLabel;
    private TodoItem selectedTask = null;

    public TodoApp() {
        manager = new TodoManager();
        setTitle("📝 Professional ToDo Manager v4");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Load tasks
        try { manager.loadFromFile("tasks.dat"); } catch(Exception ignored) {}

        // ===== Top Panel =====
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBackground(new Color(230, 230, 250));
        filterBox = new JComboBox<>(new String[]{"All", "Completed", "Pending"});
        searchField = new JTextField(20);
        JButton sortPrioButton = new JButton("🔼 Priority");
        JButton sortDeadlineButton = new JButton("📅 Deadline");
        topPanel.add(new JLabel("Filter:")); topPanel.add(filterBox);
        topPanel.add(new JLabel("Search:")); topPanel.add(searchField);
        topPanel.add(sortPrioButton); topPanel.add(sortDeadlineButton);
        add(topPanel, BorderLayout.NORTH);

        // ===== Left Panel: Task Cards =====
        tasksPanel = new JPanel();
        tasksPanel.setLayout(new BoxLayout(tasksPanel, BoxLayout.Y_AXIS));
        scrollPane = new JScrollPane(tasksPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Tasks"));
        add(scrollPane, BorderLayout.CENTER);

        // ===== Right Panel: Task Form =====
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Task Details"));
        rightPanel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5); gbc.fill = GridBagConstraints.HORIZONTAL;

        titleField = new JTextField(15);
        descField = new JTextArea(4, 15); descField.setLineWrap(true); descField.setWrapStyleWord(true);
        priorityBox = new JComboBox<>(new String[]{"High","Medium","Low"});
        deadlineField = new JTextField(10);
        JButton addButton = new JButton("➕ Add Task"); addButton.setBackground(new Color(0,128,255)); addButton.setForeground(Color.WHITE);
        JButton updateButton = new JButton("✏️ Update Task"); updateButton.setBackground(new Color(255,140,0)); updateButton.setForeground(Color.WHITE);
        JButton saveButton = new JButton("💾 Save Tasks"); saveButton.setBackground(new Color(60,179,113)); saveButton.setForeground(Color.WHITE);
        JButton loadButton = new JButton("📂 Load Tasks"); loadButton.setBackground(new Color(138,43,226)); loadButton.setForeground(Color.WHITE);

        gbc.gridx=0; gbc.gridy=0; rightPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx=1; rightPanel.add(titleField, gbc);
        gbc.gridx=0; gbc.gridy=1; rightPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx=1; rightPanel.add(new JScrollPane(descField), gbc);
        gbc.gridx=0; gbc.gridy=2; rightPanel.add(new JLabel("Priority:"), gbc);
        gbc.gridx=1; rightPanel.add(priorityBox, gbc);
        gbc.gridx=0; gbc.gridy=3; rightPanel.add(new JLabel("Deadline YYYY-MM-DD:"), gbc);
        gbc.gridx=1; rightPanel.add(deadlineField, gbc);
        gbc.gridx=0; gbc.gridy=4; rightPanel.add(addButton, gbc);
        gbc.gridx=1; rightPanel.add(updateButton, gbc);
        gbc.gridx=0; gbc.gridy=5; rightPanel.add(saveButton, gbc);
        gbc.gridx=1; rightPanel.add(loadButton, gbc);

        add(rightPanel, BorderLayout.EAST);

        // ===== Bottom Panel: Progress =====
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        bottomPanel.setBackground(new Color(245,245,245));
        progressBar = new JProgressBar(0,100); progressBar.setStringPainted(true);
        progressLabel = new JLabel("Progress: 0/0 (0%)");
        bottomPanel.add(progressLabel); bottomPanel.add(progressBar);
        add(bottomPanel, BorderLayout.SOUTH);

        // ===== Button Actions =====
        addButton.addActionListener(e -> addTask());
        updateButton.addActionListener(e -> updateTask());
        saveButton.addActionListener(e -> saveTasks());
        loadButton.addActionListener(e -> loadTasks());
        sortPrioButton.addActionListener(e -> { manager.sortByPriority(); refreshTasks(); });
        sortDeadlineButton.addActionListener(e -> { manager.sortByDeadline(); refreshTasks(); });

        filterBox.addActionListener(e -> refreshTasks());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTasks(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTasks(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTasks(); }
        });

        refreshTasks();
    }

    // ===== Methods =====
    private void addTask() {
        String t = titleField.getText().trim(); String d = descField.getText().trim();
        if(t.isEmpty() || d.isEmpty()) { Utils.showError("Title/Description required"); return; }
        LocalDate dl = parseDate(deadlineField.getText().trim());
        TodoItem item = new TodoItem(t,d,Utils.parsePriority((String)priorityBox.getSelectedItem()),dl);
        manager.addItem(item); clearForm(); refreshTasks();
    }

    private void updateTask() {
        if(selectedTask==null) { Utils.showError("Select a task to update"); return; }
        String t = titleField.getText().trim(); String d = descField.getText().trim();
        if(t.isEmpty() || d.isEmpty()) { Utils.showError("Title/Description required"); return; }
        LocalDate dl = parseDate(deadlineField.getText().trim());
        manager.editItem(manager.getItems().indexOf(selectedTask), t,d,Utils.parsePriority((String)priorityBox.getSelectedItem()),dl);
        selectedTask=null; clearForm(); refreshTasks();
    }

    private void saveTasks() { try{ manager.saveToFile("tasks.dat"); Utils.showInfo("Tasks saved!"); } catch(Exception e){ Utils.showError("Save failed"); } }
    private void loadTasks() { try{ manager.loadFromFile("tasks.dat"); refreshTasks(); Utils.showInfo("Tasks loaded!"); } catch(Exception e){ Utils.showError("Load failed"); } }

    private LocalDate parseDate(String str) { if(str.isEmpty()) return null; try { return LocalDate.parse(str); } catch(Exception e){ Utils.showError("Invalid date"); return null; } }
    private void clearForm() { titleField.setText(""); descField.setText(""); deadlineField.setText(""); }

    private void refreshTasks() {
        tasksPanel.removeAll();
        String filter = (String) filterBox.getSelectedItem();
        String search = searchField.getText().trim().toLowerCase();
        List<TodoItem> filtered = manager.getItems().stream()
                .filter(t -> {
                    boolean f = filter.equals("All") || (filter.equals("Completed") && t.isCompleted()) || (filter.equals("Pending") && !t.isCompleted());
                    boolean s = t.getTitle().toLowerCase().contains(search) || t.getDescription().toLowerCase().contains(search);
                    return f && s;
                }).toList();

        for(TodoItem item : filtered) { tasksPanel.add(createTaskCard(item)); }
        tasksPanel.revalidate(); tasksPanel.repaint();
        refreshProgress();
    }

    private JPanel createTaskCard(TodoItem item) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY,2,true));
        card.setMaximumSize(new Dimension(400,120));

        Color bg = item.isCompleted() ? new Color(200,255,200) : switch(item.getPriority()){ case 1 -> new Color(255,200,200); case 2 -> new Color(255,230,180); default -> new Color(180,220,255); };
        card.setBackground(bg);

        JLabel titleLabel = new JLabel(item.getTitle()); titleLabel.setFont(new Font("Verdana",Font.BOLD,14));
        JTextArea descLabel = new JTextArea(item.getDescription()); descLabel.setLineWrap(true); descLabel.setWrapStyleWord(true); descLabel.setEditable(false); descLabel.setBackground(bg);
        String prio = switch(item.getPriority()){ case 1 -> "High"; case 2 -> "Medium"; default -> "Low"; };
        JLabel infoLabel = new JLabel("Priority: "+prio+" | Deadline: "+(item.getDeadline()!=null?item.getDeadline():"None"));

        JButton editBtn = new JButton("✏️"); editBtn.setToolTipText("Edit Task");
        JButton deleteBtn = new JButton("🗑"); deleteBtn.setToolTipText("Delete Task");
        JCheckBox completedBox = new JCheckBox("Completed", item.isCompleted());

        editBtn.addActionListener(e -> { selectedTask=item; titleField.setText(item.getTitle()); descField.setText(item.getDescription()); priorityBox.setSelectedItem(prio); deadlineField.setText(item.getDeadline()!=null?item.getDeadline().toString():""); });
        deleteBtn.addActionListener(e -> { manager.removeItem(manager.getItems().indexOf(item)); refreshTasks(); });
        completedBox.addActionListener(e -> { item.setCompleted(completedBox.isSelected()); refreshTasks(); });

        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        top.add(titleLabel, BorderLayout.WEST);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); btnPanel.setOpaque(false);
        btnPanel.add(editBtn); btnPanel.add(deleteBtn); btnPanel.add(completedBox);
        top.add(btnPanel, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH); card.add(descLabel, BorderLayout.CENTER); card.add(infoLabel, BorderLayout.SOUTH);

        return card;
    }

    private void refreshProgress() {
        long total = manager.getItems().size();
        long completed = manager.getItems().stream().filter(TodoItem::isCompleted).count();
        long percent = total==0?0:completed*100/total;
        progressLabel.setText("Progress: "+completed+"/"+total+" ("+percent+"%)");
        progressBar.setValue((int)percent);
    }
}
