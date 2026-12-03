package studytrack;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * A simple desktop interface for adding and tracking study assignments and exams.
 *
 * <p>Items remain in memory while the program is open. File saving is planned
 * for a later project checkpoint.</p>
 */
public final class StudyTrackApp {
    private final List<StudyItem> items = new ArrayList<>();
    private final DefaultListModel<StudyItem> itemModel = new DefaultListModel<>();
    private final JList<StudyItem> itemList = new JList<>(itemModel);
    private final JComboBox<String> itemType =
            new JComboBox<>(new String[] {"Assignment", "Exam"});
    private final JTextField titleField = new JTextField();
    private final JTextField courseField = new JTextField();
    private final JTextField dueDateField = new JTextField(LocalDate.now().toString());
    private final JLabel detailLabel = new JLabel("Estimated hours:");
    private final JTextField detailField = new JTextField();

    /** Starts the StudyTrack window on Swing's event thread. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudyTrackApp().showWindow());
    }

    private void showWindow() {
        JFrame frame = new JFrame("StudyTrack");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(12, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Add a study item"));
        form.add(new JLabel("Type:"));
        form.add(itemType);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Course:"));
        form.add(courseField);
        form.add(new JLabel("Due date (YYYY-MM-DD):"));
        form.add(dueDateField);
        form.add(detailLabel);
        form.add(detailField);

        JButton addButton = new JButton("Add item");
        addButton.addActionListener(event -> addItem());

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        addRow.add(addButton);
        top.add(addRow, BorderLayout.SOUTH);

        itemList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        itemList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                StudyItem item = (StudyItem) value;
                String status = item.isComplete() ? "Complete" : "Not complete";
                setText(item.getTitle() + " — " + item.getCourse() + " — due "
                        + item.getDueDate() + " — " + status);
                return this;
            }
        });

        JButton completeButton = new JButton("Mark selected complete");
        completeButton.addActionListener(event -> markSelectedComplete());

        JPanel listPanel = new JPanel(new BorderLayout(8, 8));
        listPanel.setBorder(BorderFactory.createTitledBorder("Your study items"));
        listPanel.add(new JScrollPane(itemList), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(new JLabel("Select an item, then mark it complete."), BorderLayout.CENTER);
        bottom.add(completeButton, BorderLayout.EAST);
        listPanel.add(bottom, BorderLayout.SOUTH);

        frame.add(top, BorderLayout.NORTH);
        frame.add(listPanel, BorderLayout.CENTER);
        frame.setSize(760, 520);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        itemType.addActionListener(event -> updateDetailLabel());
    }

    private void updateDetailLabel() {
        boolean assignmentSelected = "Assignment".equals(itemType.getSelectedItem());
        detailLabel.setText(assignmentSelected ? "Estimated hours:" : "Study topics:");
        detailField.setToolTipText(assignmentSelected
                ? "Enter a number, such as 2.5"
                : "Enter topics separated by commas");
    }

    private void addItem() {
        try {
            String id = UUID.randomUUID().toString().substring(0, 8);
            String title = titleField.getText().trim();
            String course = courseField.getText().trim();
            LocalDate dueDate = LocalDate.parse(dueDateField.getText().trim());
            StudyItem item;

            if ("Assignment".equals(itemType.getSelectedItem())) {
                double hours = Double.parseDouble(detailField.getText().trim());
                item = new Assignment(id, title, course, dueDate, hours);
            } else {
                item = new Exam(id, title, course, dueDate, detailField.getText().trim());
            }

            items.add(item);
            itemModel.addElement(item);
            titleField.setText("");
            detailField.setText("");
        } catch (DateTimeParseException exception) {
            showInputError("Enter the due date as YYYY-MM-DD.");
        } catch (NumberFormatException exception) {
            showInputError("For an assignment, estimated hours must be a number.");
        } catch (IllegalArgumentException exception) {
            showInputError(exception.getMessage());
        }
    }

    private void markSelectedComplete() {
        StudyItem selected = itemList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(null, "Select a study item first.",
                    "No item selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        selected.markComplete();
        itemList.repaint();
    }

    private void showInputError(String message) {
        JOptionPane.showMessageDialog(null, message, "Check your entry",
                JOptionPane.ERROR_MESSAGE);
    }
}
