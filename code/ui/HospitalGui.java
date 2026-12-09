package ui;

import doctor.Doctor;
import exception.InvalidVitalsException;
import exception.NoDoctorAvailableException;
import exception.PatientNotFoundException;
import hospital.DemoData;
import hospital.EmergencyRoom;
import hospital.PatientFileManager;
import patient.Patient;
import patient.PatientStatus;
import patient.Symptom;
import patient.Vitals;
import triage.Severity;
import triage.SymptomOnlyTriage;
import triage.VitalsAndSymptomsTriage;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class HospitalGui extends JFrame {

    private static final String DATA_FILE = "patients.csv";
    private static final int QUEUE_SEVERITY_COLUMN = 4;
    private static final int ALL_SEVERITY_COLUMN = 3;
    private static final int DOCTOR_STATUS_COLUMN = 4;

    private static final Color NEUTRAL_PREVIEW = new Color(240, 240, 240);
    private static final Color ERROR_PREVIEW = new Color(255, 215, 215);
    private static final Color ERROR_TEXT = new Color(170, 0, 0);

    private final EmergencyRoom er;

    private final JTextField nameField = new JTextField(14);
    private final JTextField ageField = new JTextField(5);
    private final JCheckBox[] symptomBoxes;
    private final JTextField heartRateField = new JTextField(5);
    private final JTextField oxygenField = new JTextField(5);
    private final JTextField bpField = new JTextField(5);
    private final JTextField temperatureField = new JTextField(5);
    private final JTextField painField = new JTextField(5);
    private final JLabel previewLabel = new JLabel();
    private final JTextField dischargeIdField = new JTextField(6);
    private final JTextField searchField = new JTextField(8);

    private final JButton admitButton = new JButton("Admit patient");
    private final JButton clearButton = new JButton("Clear form");
    private final JButton assignButton = new JButton("Assign next patient to a doctor");
    private final JButton dischargeButton = new JButton("Discharge");
    private final JButton reportButton = new JButton("End-of-day report");
    private final JButton demoButton = new JButton("Load demo data");
    private final JButton saveButton = new JButton("Save to file");
    private final JButton loadButton = new JButton("Load from file");
    private final JButton findButton = new JButton("Show details");
    private final JComboBox<String> strategyBox =
            new JComboBox<>(new String[] {"Vitals + Symptoms", "Symptoms only"});

    private final StatCard waitingCard = new StatCard("Waiting", new Color(50, 90, 170));
    private final StatCard criticalCard = new StatCard("Critical waiting", new Color(200, 30, 30));
    private final StatCard treatmentCard = new StatCard("In treatment", new Color(215, 115, 0));
    private final StatCard dischargedCard = new StatCard("Discharged", new Color(30, 135, 60));
    private final StatCard doctorsFreeCard = new StatCard("Doctors free", new Color(90, 90, 90));

    private final DefaultTableModel queueModel;
    private final DefaultTableModel doctorModel;
    private final DefaultTableModel allModel;
    private final JTable queueTable;
    private final JTable doctorTable;
    private final JTable allTable;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextArea logArea = new JTextArea(4, 40);

    public HospitalGui(EmergencyRoom er) {
        super("Hospital Emergency Room Triage System");
        this.er = er;

        Symptom[] allSymptoms = Symptom.values();
        symptomBoxes = new JCheckBox[allSymptoms.length];
        for (int i = 0; i < allSymptoms.length; i++) {
            symptomBoxes[i] = new JCheckBox(allSymptoms[i].getLabel());
        }

        queueModel = createTableModel(new String[] {"Pos", "ID", "Name", "Age", "Severity", "Score", "Needs", "Symptoms"});
        doctorModel = createTableModel(new String[] {"ID", "Name", "Role", "Specialty", "Status", "Current patient", "Treated"});
        allModel = createTableModel(new String[] {"ID", "Name", "Age", "Severity", "Score", "Status", "Doctor", "Symptoms"});
        queueTable = new JTable(queueModel);
        doctorTable = new JTable(doctorModel);
        allTable = new JTable(allModel);
        setUpTables();

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.add(createHeaderPanel(), BorderLayout.NORTH);
        top.add(createStatsPanel(), BorderLayout.CENTER);

        JScrollPane admitScroll = new JScrollPane(createAdmitPanel());
        admitScroll.setBorder(null);
        admitScroll.getVerticalScrollBar().setUnitIncrement(16);

        tabs.addTab("Emergency room", createEmergencyRoomTab());
        tabs.addTab("All patients today", createAllPatientsTab());

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(new EmptyBorder(8, 8, 8, 8));
        content.add(top, BorderLayout.NORTH);
        content.add(admitScroll, BorderLayout.WEST);
        content.add(tabs, BorderLayout.CENTER);
        content.add(createActionPanel(), BorderLayout.SOUTH);
        setContentPane(content);

        setUpTooltips();
        connectActions();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1300, screen.width), Math.min(840, screen.height));
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        refresh();
        updatePreview();
        log("Ready. " + er.getDoctors().size() + " doctors on duty. Load the demo data or admit a patient.");
    }

    private DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void setUpTables() {
        styleTable(queueTable, new int[] {40, 45, 110, 45, 95, 55, 135, 230});
        queueTable.setDefaultRenderer(Object.class, new SeverityCellRenderer(QUEUE_SEVERITY_COLUMN));

        styleTable(doctorTable, new int[] {40, 100, 140, 135, 80, 140, 60});
        doctorTable.setDefaultRenderer(Object.class, new DoctorStatusRenderer(DOCTOR_STATUS_COLUMN));

        styleTable(allTable, new int[] {45, 110, 45, 95, 55, 100, 110, 230});
        allTable.setDefaultRenderer(Object.class, new SeverityCellRenderer(ALL_SEVERITY_COLUMN));
    }

    private void styleTable(JTable table, int[] widths) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Hospital Emergency Room Triage");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(170, 20, 20));
        header.add(title, BorderLayout.WEST);

        strategyBox.setFocusable(false);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.add(new JLabel("Triage strategy:"));
        controls.add(strategyBox);
        controls.add(demoButton);
        controls.add(saveButton);
        controls.add(loadButton);
        header.add(controls, BorderLayout.EAST);

        return header;
    }

    private JPanel createStatsPanel() {
        JPanel stats = new JPanel(new GridLayout(1, 5, 10, 0));
        stats.add(waitingCard);
        stats.add(criticalCard);
        stats.add(treatmentCard);
        stats.add(dischargedCard);
        stats.add(doctorsFreeCard);
        return stats;
    }

    private JPanel createAdmitPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Admit new patient"), new EmptyBorder(2, 4, 4, 4)));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addFormRow(panel, c, row, "Name", nameField, "");
        row++;
        addFormRow(panel, c, row, "Age", ageField, "0-120");
        row++;

        JPanel symptomPanel = new JPanel(new GridLayout(0, 2, 4, 0));
        symptomPanel.setBorder(BorderFactory.createTitledBorder("Symptoms (tick all that apply)"));
        for (JCheckBox box : symptomBoxes) {
            symptomPanel.add(box);
        }
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 3;
        panel.add(symptomPanel, c);
        c.gridwidth = 1;
        row++;

        addFormRow(panel, c, row, "Heart rate (bpm)", heartRateField,
                Vitals.MIN_HEART_RATE + "-" + Vitals.MAX_HEART_RATE);
        row++;
        addFormRow(panel, c, row, "Oxygen level (%)", oxygenField,
                Vitals.MIN_OXYGEN + "-" + Vitals.MAX_OXYGEN);
        row++;
        addFormRow(panel, c, row, "Systolic BP (mmHg)", bpField,
                Vitals.MIN_SYSTOLIC_BP + "-" + Vitals.MAX_SYSTOLIC_BP);
        row++;
        addFormRow(panel, c, row, "Temperature (C)", temperatureField,
                Vitals.MIN_TEMPERATURE + "-" + Vitals.MAX_TEMPERATURE);
        row++;
        addFormRow(panel, c, row, "Pain level", painField, Vitals.MIN_PAIN + "-" + Vitals.MAX_PAIN);
        row++;

        previewLabel.setOpaque(true);
        previewLabel.setFont(previewLabel.getFont().deriveFont(13f));
        previewLabel.setBorder(new EmptyBorder(6, 8, 6, 8));
        previewLabel.setPreferredSize(new Dimension(270, 70));
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBorder(BorderFactory.createTitledBorder("Live triage preview"));
        previewPanel.add(previewLabel, BorderLayout.CENTER);
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 3;
        panel.add(previewPanel, c);
        row++;

        admitButton.setFont(admitButton.getFont().deriveFont(Font.BOLD, 14f));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(admitButton);
        buttons.add(clearButton);
        c.gridy = row;
        panel.add(buttons, c);
        row++;

        c.gridy = row;
        c.weighty = 1;
        panel.add(new JLabel(), c);

        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints c, int row, String label, JComponent field, String hint) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
        c.gridx = 2;
        c.weightx = 0;
        JLabel hintLabel = new JLabel(hint);
        hintLabel.setForeground(Color.GRAY);
        panel.add(hintLabel, c);
    }

    private JSplitPane createEmergencyRoomTab() {
        JScrollPane queueScroll = new JScrollPane(queueTable);
        JPanel queuePanel = new JPanel(new BorderLayout());
        queuePanel.setBorder(BorderFactory.createTitledBorder(
                "Waiting queue  (most critical first, then earliest arrival - double-click a patient for details)"));
        queuePanel.add(queueScroll, BorderLayout.CENTER);
        queuePanel.add(createLegendPanel(), BorderLayout.SOUTH);

        JScrollPane doctorScroll = new JScrollPane(doctorTable);
        doctorScroll.setBorder(BorderFactory.createTitledBorder(
                "Doctors  (click a busy doctor to fill in the discharge ID)"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, queuePanel, doctorScroll);
        split.setResizeWeight(0.6);
        split.setBorder(null);
        return split;
    }

    private JPanel createLegendPanel() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        legend.add(new JLabel("Score ranges:"));
        Severity[] levels = Severity.values();
        for (int i = 0; i < levels.length; i++) {
            String range;
            if (i == 0) {
                range = levels[i].getMinScore() + "+";
            } else {
                range = levels[i].getMinScore() + "-" + (levels[i - 1].getMinScore() - 1);
            }
            JLabel chip = new JLabel(" " + levels[i] + "  " + range + " ");
            chip.setOpaque(true);
            chip.setBackground(SeverityCellRenderer.colorFor(levels[i]));
            chip.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            legend.add(chip);
        }
        return legend;
    }

    private JPanel createAllPatientsTab() {
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        search.add(new JLabel("Find patient by ID:"));
        search.add(searchField);
        search.add(findButton);
        JLabel hint = new JLabel("   or double-click any row to see full details");
        hint.setForeground(Color.GRAY);
        search.add(hint);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(search, BorderLayout.NORTH);
        panel.add(new JScrollPane(allTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createActionPanel() {
        assignButton.setFont(assignButton.getFont().deriveFont(Font.BOLD, 14f));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(assignButton);
        buttons.add(new JLabel("     Patient ID:"));
        buttons.add(dischargeIdField);
        buttons.add(dischargeButton);
        buttons.add(new JLabel("     "));
        buttons.add(reportButton);

        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Activity log"));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(logScroll, BorderLayout.CENTER);
        return panel;
    }

    private void setUpTooltips() {
        admitButton.setToolTipText("Score the patient with the current triage strategy and add them to the queue");
        assignButton.setToolTipText("Give the most critical waiting patient to a free doctor with the right specialty");
        dischargeButton.setToolTipText("Discharge the patient whose ID is in the box (they must be in treatment)");
        reportButton.setToolTipText("Show today's summary: totals, severities, doctor workload");
        demoButton.setToolTipText("Add 5 sample minor/moderate patients to the queue");
        saveButton.setToolTipText("Save all of today's patients to " + DATA_FILE);
        loadButton.setToolTipText("Load patients from " + DATA_FILE + " (only on a fresh start)");
        strategyBox.setToolTipText("Strategy pattern: choose how new patients are scored");
        heartRateField.setToolTipText("Allowed: " + Vitals.MIN_HEART_RATE + "-" + Vitals.MAX_HEART_RATE + " bpm");
        oxygenField.setToolTipText("Allowed: " + Vitals.MIN_OXYGEN + "-" + Vitals.MAX_OXYGEN + " %");
        bpField.setToolTipText("Allowed: " + Vitals.MIN_SYSTOLIC_BP + "-" + Vitals.MAX_SYSTOLIC_BP + " mmHg");
        temperatureField.setToolTipText("Allowed: " + Vitals.MIN_TEMPERATURE + "-" + Vitals.MAX_TEMPERATURE + " C");
        painField.setToolTipText("Allowed: " + Vitals.MIN_PAIN + "-" + Vitals.MAX_PAIN);
    }

    private void connectActions() {
        admitButton.addActionListener(e -> admitPatient());
        clearButton.addActionListener(e -> clearForm());
        nameField.addActionListener(e -> ageField.requestFocusInWindow());
        ageField.addActionListener(e -> heartRateField.requestFocusInWindow());
        heartRateField.addActionListener(e -> oxygenField.requestFocusInWindow());
        oxygenField.addActionListener(e -> bpField.requestFocusInWindow());
        bpField.addActionListener(e -> temperatureField.requestFocusInWindow());
        temperatureField.addActionListener(e -> painField.requestFocusInWindow());
        painField.addActionListener(e -> admitPatient());
        assignButton.addActionListener(e -> assignNextPatient());
        dischargeButton.addActionListener(e -> dischargePatient());
        dischargeIdField.addActionListener(e -> dischargePatient());
        reportButton.addActionListener(e -> showReport());
        demoButton.addActionListener(e -> loadDemoData());
        saveButton.addActionListener(e -> saveToFile());
        loadButton.addActionListener(e -> loadFromFile());
        findButton.addActionListener(e -> findPatient());
        searchField.addActionListener(e -> findPatient());
        strategyBox.addActionListener(e -> changeTriageStrategy());
        doctorTable.getSelectionModel().addListSelectionListener(e -> fillDischargeIdFromSelectedDoctor());

        DocumentListener previewUpdater = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePreview();
            }
        };
        heartRateField.getDocument().addDocumentListener(previewUpdater);
        oxygenField.getDocument().addDocumentListener(previewUpdater);
        bpField.getDocument().addDocumentListener(previewUpdater);
        temperatureField.getDocument().addDocumentListener(previewUpdater);
        painField.getDocument().addDocumentListener(previewUpdater);
        for (JCheckBox box : symptomBoxes) {
            box.addItemListener(e -> updatePreview());
        }

        addDoubleClickDetails(queueTable, 1);
        addDoubleClickDetails(allTable, 0);
    }

    private void addDoubleClickDetails(JTable table, int idColumn) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        showPatientDetails((String) table.getValueAt(row, idColumn));
                    }
                }
            }
        });
    }

    private List<Symptom> getSelectedSymptoms() {
        List<Symptom> symptoms = new ArrayList<>();
        Symptom[] allSymptoms = Symptom.values();
        for (int i = 0; i < symptomBoxes.length; i++) {
            if (symptomBoxes[i].isSelected()) {
                symptoms.add(allSymptoms[i]);
            }
        }
        return symptoms;
    }

    private Vitals readVitals() throws InvalidVitalsException {
        int heartRate = readInt(heartRateField, "Heart rate");
        int oxygen = readInt(oxygenField, "Oxygen level");
        int systolicBP = readInt(bpField, "Systolic BP");
        double temperature = readDouble(temperatureField, "Temperature");
        int pain = readInt(painField, "Pain level");
        return new Vitals(heartRate, oxygen, systolicBP, temperature, pain);
    }

    private int readInt(JTextField field, String fieldName) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number");
        }
    }

    private double readDouble(JTextField field, String fieldName) {
        try {
            return Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number (e.g. 37.5)");
        }
    }

    private void updatePreview() {
        List<Symptom> symptoms = getSelectedSymptoms();
        if (symptoms.isEmpty()) {
            showPreview("Tick a symptom and enter all five vitals to see the score.",
                    NEUTRAL_PREVIEW, Color.DARK_GRAY);
            return;
        }
        try {
            Patient preview = er.createTriagePreview(readVitals(), symptoms);
            Severity severity = preview.getSeverity();
            showPreview("Score <b>" + preview.getTriageScore() + "</b> &rarr; <b>" + severity + "</b><br>"
                    + severity.getLabel() + "<br>Needs " + preview.getRequiredSpecialty().getDisplayName(),
                    SeverityCellRenderer.colorFor(severity), Color.BLACK);
        } catch (InvalidVitalsException e) {
            showPreview("<b>Invalid:</b> " + e.getMessage(), ERROR_PREVIEW, ERROR_TEXT);
        } catch (IllegalArgumentException e) {
            showPreview("Enter all five vitals to see the score.", NEUTRAL_PREVIEW, Color.DARK_GRAY);
        }
    }

    private void showPreview(String text, Color background, Color foreground) {
        previewLabel.setText("<html><body style='width:210px'>" + text + "</body></html>");
        previewLabel.setBackground(background);
        previewLabel.setForeground(foreground);
    }

    private void admitPatient() {
        try {
            int age = readInt(ageField, "Age");
            Vitals vitals = readVitals();
            Patient patient = er.admitPatient(nameField.getText().trim(), age, vitals, getSelectedSymptoms());

            refresh();
            clearForm();
            highlightInQueue(patient);
            log("Admitted " + patient.getId() + " " + patient.getName() + " - " + patient.getSeverity()
                    + " (score " + patient.getTriageScore() + "), needs "
                    + patient.getRequiredSpecialty().getDisplayName() + ", queue position "
                    + er.getQueuePosition(patient) + " of " + er.getWaitingCount());

            if (patient.getSeverity() == Severity.CRITICAL) {
                JOptionPane.showMessageDialog(this,
                        patient.getId() + " " + patient.getName() + " is CRITICAL (score " + patient.getTriageScore()
                                + ").\n" + patient.getSeverity().getLabel() + ".\n\nAssign a doctor now.",
                        "Critical patient", JOptionPane.WARNING_MESSAGE);
            }
        } catch (InvalidVitalsException e) {
            showError("Invalid vitals", e.getMessage() + "\n\nPatient was NOT admitted. Please re-check the readings.");
        } catch (IllegalArgumentException e) {
            showError("Cannot admit patient", e.getMessage() + "\n\nPatient was NOT admitted.");
        }
    }

    private void highlightInQueue(Patient patient) {
        tabs.setSelectedIndex(0);
        for (int row = 0; row < queueModel.getRowCount(); row++) {
            if (patient.getId().equals(queueModel.getValueAt(row, 1))) {
                queueTable.setRowSelectionInterval(row, row);
                queueTable.scrollRectToVisible(queueTable.getCellRect(row, 0, true));
                return;
            }
        }
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        heartRateField.setText("");
        oxygenField.setText("");
        bpField.setText("");
        temperatureField.setText("");
        painField.setText("");
        for (JCheckBox box : symptomBoxes) {
            box.setSelected(false);
        }
        nameField.requestFocusInWindow();
    }

    private void assignNextPatient() {
        if (er.getWaitingCount() == 0) {
            JOptionPane.showMessageDialog(this, "No patients waiting.", "Assign", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Patient patient = er.assignNextPatient();
            Doctor doctor = patient.getAssignedDoctor();
            refresh();
            log("Assigned " + patient.getId() + " " + patient.getName() + " (" + patient.getSeverity() + ") to "
                    + doctor.getName() + " [" + doctor.getRole() + "]. " + doctor.getTreatmentMessage(patient));
            JOptionPane.showMessageDialog(this,
                    "Assigned " + patient.getId() + " " + patient.getName() + " (" + patient.getSeverity() + ")\n"
                            + "to " + doctor.getName() + " [" + doctor.getRole() + "]\n\n"
                            + doctor.getTreatmentMessage(patient) + "\n"
                            + "Expected treatment time: about " + doctor.getAverageTreatmentMinutes() + " minutes",
                    "Doctor assigned", JOptionPane.INFORMATION_MESSAGE);
        } catch (NoDoctorAvailableException e) {
            showError("No doctor available", e.getMessage());
        }
    }

    private void dischargePatient() {
        String id = dischargeIdField.getText().trim();
        if (id.isEmpty()) {
            showError("Discharge", "Type a patient ID (e.g. P3), or click a busy doctor in the Doctors table.");
            return;
        }
        try {
            Patient patient = er.dischargePatient(id);
            dischargeIdField.setText("");
            refresh();
            log("Discharged " + patient.getId() + " " + patient.getName() + ". "
                    + patient.getAssignedDoctor().getName() + " is now available.");
        } catch (PatientNotFoundException e) {
            showError("Patient not found", e.getMessage());
        } catch (IllegalStateException e) {
            showError("Cannot discharge", e.getMessage());
        }
    }

    private void fillDischargeIdFromSelectedDoctor() {
        int row = doctorTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        Doctor doctor = er.getDoctors().get(row);
        if (!doctor.isAvailable()) {
            dischargeIdField.setText(doctor.getCurrentPatient().getId());
            dischargeIdField.requestFocusInWindow();
            doctorTable.clearSelection();
        }
    }

    public void focusNameField() {
        nameField.requestFocusInWindow();
    }

    private void findPatient() {
        String id = searchField.getText().trim();
        if (id.isEmpty()) {
            showError("Find patient", "Type a patient ID, e.g. P3.");
            return;
        }
        showPatientDetails(id);
    }

    private void showPatientDetails(String id) {
        try {
            Patient patient = er.findPatient(id);
            JTextArea details = new JTextArea(buildPatientDetails(patient));
            details.setEditable(false);
            details.setFont(new Font("Monospaced", Font.PLAIN, 14));
            details.setBackground(SeverityCellRenderer.colorFor(patient.getSeverity()));
            details.setBorder(new EmptyBorder(10, 12, 10, 12));
            JOptionPane.showMessageDialog(this, details, "Patient " + patient.getId(), JOptionPane.PLAIN_MESSAGE);
        } catch (PatientNotFoundException e) {
            showError("Patient not found", e.getMessage());
        }
    }

    private String buildPatientDetails(Patient patient) {
        String doctorText = "-";
        if (patient.getAssignedDoctor() != null) {
            doctorText = patient.getAssignedDoctor().getName() + " (" + patient.getAssignedDoctor().getRole() + ")";
        }
        return "Patient  : " + patient.getId() + " " + patient.getName() + ", age " + patient.getAge() + "\n"
                + "Status   : " + patient.getStatus().getLabel() + "\n"
                + "Severity : " + patient.getSeverity() + " - " + patient.getSeverity().getLabel() + "\n"
                + "Score    : " + patient.getTriageScore() + "\n"
                + "Symptoms : " + patient.getSymptomsText() + "\n"
                + "Needs    : " + patient.getRequiredSpecialty().getDisplayName() + "\n"
                + "Vitals   : " + patient.getVitals() + "\n"
                + "Doctor   : " + doctorText + "\n"
                + "Arrival  : #" + patient.getArrivalOrder() + " of the day";
    }

    private void showReport() {
        JTextArea reportArea = new JTextArea(er.buildEndOfDayReport());
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(reportArea);
        scroll.setPreferredSize(new Dimension(640, 520));
        JOptionPane.showMessageDialog(this, scroll, "End-of-day report", JOptionPane.PLAIN_MESSAGE);
    }

    private void loadDemoData() {
        try {
            int count = DemoData.loadPatients(er);
            demoButton.setEnabled(false);
            refresh();
            log("Loaded " + count + " demo patients into the waiting queue.");
        } catch (InvalidVitalsException e) {
            showError("Demo data", "Demo data has invalid vitals: " + e.getMessage());
        }
    }

    private void saveToFile() {
        if (er.getTotalPatients() == 0) {
            showError("Save", "No patients to save yet.");
            return;
        }
        try {
            int count = PatientFileManager.save(er, DATA_FILE);
            log("Saved " + count + " patients to " + DATA_FILE);
        } catch (IOException e) {
            showError("Save failed", "Could not save file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        if (er.getTotalPatients() > 0) {
            showError("Load", "Load only works on a fresh start (no patients admitted yet).");
            return;
        }
        try {
            int count = PatientFileManager.load(er, DATA_FILE);
            refresh();
            log("Loaded " + count + " patients from " + DATA_FILE + ". " + er.getWaitingCount()
                    + " are waiting in the queue.");
        } catch (IOException e) {
            showError("Load failed", "Could not load file: " + e.getMessage());
        } catch (InvalidVitalsException e) {
            showError("Load failed", "File contains invalid vitals: " + e.getMessage());
        }
    }

    private void changeTriageStrategy() {
        if (strategyBox.getSelectedIndex() == 0) {
            er.setTriageStrategy(new VitalsAndSymptomsTriage());
        } else {
            er.setTriageStrategy(new SymptomOnlyTriage());
        }
        updatePreview();
        log("Triage strategy changed to: " + er.getTriageStrategy().getName() + ". New admissions will use it.");
    }

    private void refresh() {
        queueModel.setRowCount(0);
        int position = 1;
        for (Patient patient : er.getWaitingQueueInOrder()) {
            queueModel.addRow(new Object[] {
                position,
                patient.getId(),
                patient.getName(),
                patient.getAge(),
                patient.getSeverity(),
                patient.getTriageScore(),
                patient.getRequiredSpecialty().getDisplayName(),
                patient.getSymptomsText()
            });
            position++;
        }

        doctorModel.setRowCount(0);
        int doctorsFree = 0;
        for (Doctor doctor : er.getDoctors()) {
            String status;
            String currentPatient;
            if (doctor.isAvailable()) {
                status = DoctorStatusRenderer.AVAILABLE;
                currentPatient = "-";
                doctorsFree++;
            } else {
                status = DoctorStatusRenderer.BUSY;
                currentPatient = doctor.getCurrentPatient().getId() + " " + doctor.getCurrentPatient().getName();
            }
            doctorModel.addRow(new Object[] {
                doctor.getId(),
                doctor.getName(),
                doctor.getRole(),
                doctor.getSpecialty().getDisplayName(),
                status,
                currentPatient,
                doctor.getPatientsTreated()
            });
        }

        allModel.setRowCount(0);
        int inTreatment = 0;
        int discharged = 0;
        int criticalWaiting = 0;
        for (Patient patient : er.getAllPatients()) {
            String doctorName = "-";
            if (patient.getAssignedDoctor() != null) {
                doctorName = patient.getAssignedDoctor().getName();
            }
            allModel.addRow(new Object[] {
                patient.getId(),
                patient.getName(),
                patient.getAge(),
                patient.getSeverity(),
                patient.getTriageScore(),
                patient.getStatus().getLabel(),
                doctorName,
                patient.getSymptomsText()
            });

            if (patient.getStatus() == PatientStatus.IN_TREATMENT) {
                inTreatment++;
            } else if (patient.getStatus() == PatientStatus.DISCHARGED) {
                discharged++;
            } else if (patient.getSeverity() == Severity.CRITICAL) {
                criticalWaiting++;
            }
        }

        waitingCard.setValue(er.getWaitingCount());
        criticalCard.setValue(criticalWaiting);
        treatmentCard.setValue(inTreatment);
        dischargedCard.setValue(discharged);
        doctorsFreeCard.setValue(doctorsFree);
        tabs.setTitleAt(1, "All patients today (" + er.getTotalPatients() + ")");
    }

    private void log(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
