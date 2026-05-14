import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SmartStudyReminder extends JFrame {
   
    private static final String USER_EMAIL = "nathaniel.datas@hcdc.edu.ph";
    private static final String USER_PASSWORD = "Datas123";

    private List<String> tasks = new ArrayList<>();
    private List<String> schedule = new ArrayList<>();
    private List<String> reminders = new ArrayList<>();

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private JLabel welcomeLabel = new JLabel();
    private JLabel activityCountLabel = new JLabel();
    private JLabel notificationsCountLabel = new JLabel();
    private DefaultListModel<String> tasksModel = new DefaultListModel<>();
    private DefaultListModel<String> scheduleModel = new DefaultListModel<>();
    private DefaultListModel<String> remindersModel = new DefaultListModel<>();
    private JLabel pendingCountLabel = new JLabel();
    private JLabel manilaTimeLabel = new JLabel();

    public SmartStudyReminder() {
        setTitle("Smart Study Reminder System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
    setIconImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));

        
        mainPanel.add(createLoginPanel(), "login");
        mainPanel.add(createDashboardPanel(), "dashboard");

        add(mainPanel);

       
        startManilaClock();
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Smart Study Reminder System - Login");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        JTextField emailField = new JTextField(25);
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(25);
        panel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        JButton loginButton = new JButton("Login");
        panel.add(loginButton, gbc);

        JLabel statusLabel = new JLabel(" ");
        gbc.gridy++;
        panel.add(statusLabel, gbc);

        emailField.setText(USER_EMAIL);
        passwordField.setText(USER_PASSWORD);

        loginButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (USER_EMAIL.equals(email) && USER_PASSWORD.equals(password)) {
                
                populateSampleData();
                updateModels();
                welcomeLabel.setText("WELCOME BACK, NatNat!");
                cardLayout.show(mainPanel, "dashboard");
            } else {
                statusLabel.setText("Invalid credentials");
            }
        });

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(8, 8, 8, 8));

        manilaTimeLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        manilaTimeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(manilaTimeLabel);
        left.add(Box.createVerticalStrut(12));

        JButton btnTasks = new JButton("Tasks");
        JButton btnSchedule = new JButton("Schedule");
        JButton btnReminders = new JButton("Reminders");
        JButton btnUpcoming = new JButton("Upcoming");
        JButton btnLogout = new JButton("Logout");

        Dimension btnSize = new Dimension(110, 24);
        for (JButton b : new JButton[]{btnTasks, btnSchedule, btnReminders, btnUpcoming, btnLogout}) {
            b.setMaximumSize(btnSize);
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        left.add(btnTasks);
        left.add(Box.createVerticalStrut(6));
        left.add(btnSchedule);
        left.add(Box.createVerticalStrut(6));
        left.add(btnReminders);
        left.add(Box.createVerticalStrut(6));
        left.add(btnUpcoming);
        left.add(Box.createVerticalStrut(12));

        JPanel pendingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        pendingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pendingPanel.add(new JLabel("Pending:"));
        pendingPanel.add(pendingCountLabel);
        left.add(pendingPanel);

        left.add(Box.createVerticalGlue());
        left.add(btnLogout);

        panel.add(left, BorderLayout.WEST);

   
        JPanel right = new JPanel(new BorderLayout());
      
        JPanel top = new JPanel(new BorderLayout());
        welcomeLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        top.add(welcomeLabel, BorderLayout.WEST);

        JPanel overview = new JPanel();
        overview.setLayout(new GridLayout(1, 3, 8, 8));
        overview.setBorder(new EmptyBorder(8, 8, 8, 8));

    JPanel overviewActivities = smallBox("Activities", activityCountLabel);
    JPanel overviewPending = smallBox("Pending", pendingCountLabel);
    JPanel overviewNotifications = smallBox("Notifications", notificationsCountLabel);
        overview.add(overviewActivities);
        overview.add(overviewPending);
        overview.add(overviewNotifications);

        top.add(overview, BorderLayout.EAST);

    JLabel subLabel = new JLabel("Review your tasks, schedule, reminders and upcoming items.");
    subLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
    top.add(subLabel, BorderLayout.SOUTH);

        right.add(top, BorderLayout.NORTH);

    JPanel centerCards = new JPanel(new CardLayout());
    JPanel tasksPanel = listPanel("Tasks", tasksModel, (model, input) -> model.addElement(input));
    JPanel schedulePanel = schedulePanel();
        JPanel remindersPanel = listPanel("Reminders", remindersModel, (model, input) -> model.addElement(input));
        JPanel upcomingPanel = upcomingPanel();

        centerCards.add(tasksPanel, "tasks");
        centerCards.add(schedulePanel, "schedule");
        centerCards.add(remindersPanel, "reminders");
        centerCards.add(upcomingPanel, "upcoming");

        right.add(centerCards, BorderLayout.CENTER);

        panel.add(right, BorderLayout.CENTER);

        
        btnTasks.addActionListener(e -> switchCenter(centerCards, "tasks"));
        btnSchedule.addActionListener(e -> switchCenter(centerCards, "schedule"));
        btnReminders.addActionListener(e -> switchCenter(centerCards, "reminders"));
        btnUpcoming.addActionListener(e -> switchCenter(centerCards, "upcoming"));
        btnLogout.addActionListener(e -> {
    
            clearData();
            cardLayout.show(mainPanel, "login");
        });

        return panel;
    }

    private JPanel smallBox(String title, JLabel valueLabel) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        p.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(valueLabel, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(120, 50));
        return p;
    }

    private JPanel listPanel(String title, DefaultListModel<String> model, BiConsumerWithException<DefaultListModel<String>, String> onAdd) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        JLabel t = new JLabel(title);
        p.add(t, BorderLayout.NORTH);

        JList<String> list = new JList<>(model);
        JScrollPane scroller = new JScrollPane(list);
        scroller.setPreferredSize(new Dimension(400, 300));
        p.add(scroller, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        JTextField input = new JTextField(20);
        JButton addBtn = new JButton("Add");
        JButton removeBtn = new JButton("Remove Selected");
        controls.add(input);
        controls.add(addBtn);
        controls.add(removeBtn);
        p.add(controls, BorderLayout.SOUTH);

        if ("Schedule".equalsIgnoreCase(title)) {
            JLabel helper = new JLabel("Format: Mon 9:00 - Study session");
            helper.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            p.add(helper, BorderLayout.NORTH);
        }

        addBtn.addActionListener(e -> {
            String val = input.getText().trim();
            if (!val.isEmpty()) {
                onAdd.accept(model, val);
                input.setText("");
                updatePendingCount();
            }
        });

        removeBtn.addActionListener(e -> {
            int idx = list.getSelectedIndex();
            if (idx >= 0) {
                model.remove(idx);
                updatePendingCount();
            }
        });

        return p;
    }

    private JPanel schedulePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        JLabel titleLabel = new JLabel("Schedule");
        p.add(titleLabel, BorderLayout.NORTH);

        JList<String> scheduleList = new JList<>(scheduleModel);
        JScrollPane scroll = new JScrollPane(scheduleList);
        scroll.setPreferredSize(new Dimension(400, 300));
        p.add(scroll, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        row1.add(new JLabel("Day/Time:"));
        JTextField timeField = new JTextField(12);
        row1.add(timeField);
        controls.add(row1);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        row2.add(new JLabel("Description:"));
        JTextField descField = new JTextField(20);
        row2.add(descField);
        controls.add(row2);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        JButton addButton = new JButton("Add Schedule");
        JButton removeButton = new JButton("Remove Selected");
        row3.add(addButton);
        row3.add(removeButton);
        controls.add(row3);

        p.add(controls, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            String time = timeField.getText().trim();
            String desc = descField.getText().trim();
            if (!time.isEmpty() && !desc.isEmpty()) {
                String entry = time + " - " + desc;
                scheduleModel.addElement(entry);
                schedule.add(entry);
                timeField.setText("");
                descField.setText("");
                updateOverviewData();
            }
        });

        removeButton.addActionListener(e -> {
            int idx = scheduleList.getSelectedIndex();
            if (idx >= 0) {
                scheduleModel.remove(idx);
                schedule.remove(idx);
                updateOverviewData();
            }
        });

        return p;
    }

    private JPanel upcomingPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        JLabel t = new JLabel("Upcoming Reminders");
        p.add(t, BorderLayout.NORTH);

        DefaultListModel<String> upcomingModel = new DefaultListModel<>();
        JList<String> list = new JList<>(upcomingModel);
        JScrollPane scroller = new JScrollPane(list);
        p.add(scroller, BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh");
        p.add(refresh, BorderLayout.SOUTH);

        refresh.addActionListener(e -> {
            upcomingModel.clear();
            for (int i = 0; i < Math.min(5, remindersModel.getSize()); i++) {
                upcomingModel.addElement(remindersModel.get(i));
            }
        });

        return p;
    }

    private void switchCenter(JPanel centerCards, String name) {
        CardLayout cl = (CardLayout) centerCards.getLayout();
        cl.show(centerCards, name);
    }

    private void clearData() {
        tasks.clear();
        schedule.clear();
        reminders.clear();
        tasksModel.clear();
        scheduleModel.clear();
        remindersModel.clear();
    }

    private void populateSampleData() {
        if (tasks.isEmpty() && schedule.isEmpty() && reminders.isEmpty()) {
            tasks.add("Read chapter 4 - Biology");
            tasks.add("Practice math problems");
            schedule.add("Mon 9:00 - Math review");
            schedule.add("Tue 14:00 - Group study");
            reminders.add("Submit assignment - soon");
            reminders.add("Quiz on Friday - soon");
        }
    }

    private void updateModels() {
        tasksModel.clear();
        for (String s : tasks) tasksModel.addElement(s);
        scheduleModel.clear();
        for (String s : schedule) scheduleModel.addElement(s);
        remindersModel.clear();
        for (String s : reminders) remindersModel.addElement(s);

        updatePendingCount();
    }

    private void updatePendingCount() {
        int pending = tasksModel.getSize() + remindersModel.getSize();
        pendingCountLabel.setText(String.valueOf(pending));
        updateOverviewData();
    }

    private void updateOverviewData() {
        int activities = tasksModel.getSize() + scheduleModel.getSize() + remindersModel.getSize();
        activityCountLabel.setText(String.valueOf(activities));
        notificationsCountLabel.setText(String.valueOf(remindersModel.getSize()));
        pendingCountLabel.setText(String.valueOf(tasksModel.getSize() + remindersModel.getSize()));
    }

    private void startManilaClock() {
        Timer t = new Timer(true);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        t.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Manila"));
                manilaTimeLabel.setText("Manila: " + now.format(fmt));
            }
        }, 0, 1000);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartStudyReminder app = new SmartStudyReminder();
            app.setVisible(true);
        });
    }

    private interface BiConsumerWithException<T, U> {
        void accept(T t, U u);
    }
}