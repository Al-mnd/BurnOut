package burnout.ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import burnout.features.User;

// User Profile screen: view and change the name, program, school and workplace.
public class ProfilePage extends Page {
    private final User user;
    private final JTextField nameField = Theme.field(26);
    private final JTextField programField = Theme.field(26);
    private final JTextField schoolField = Theme.field(26);
    private final JTextField workplaceField = Theme.field(26);
    private final JLabel messageLabel = Theme.label(" ", Font.PLAIN, 12, Theme.GREEN);

    public ProfilePage(AppContext app, User user) {
        super(app, "Profile", "Your personal information used across BurnOut.");
        this.user = user;

        Theme.Card card = new Theme.Card(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(24, 28, 22, 28));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        addField(form, 0, "Full name", nameField);
        addField(form, 1, "Program", programField);
        addField(form, 2, "School", schoolField);
        addField(form, 3, "Workplace", workplaceField);

        Theme.FlatButton save = Theme.primaryButton("Save Changes");
        Theme.FlatButton reset = Theme.secondaryButton("Discard");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(save);
        buttons.add(javax.swing.Box.createHorizontalStrut(8));
        buttons.add(reset);
        buttons.add(javax.swing.Box.createHorizontalStrut(14));
        buttons.add(messageLabel);

        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        // The profile card and the delete card are stacked and have the same width.
        JPanel column = new JPanel(new GridBagLayout());
        column.setOpaque(false);
        GridBagConstraints cc = new GridBagConstraints();
        cc.gridx = 0;
        cc.fill = GridBagConstraints.HORIZONTAL;
        cc.weightx = 1;
        cc.gridy = 0;
        column.add(card, cc);
        cc.gridy = 1;
        cc.insets = new Insets(18, 0, 0, 0);
        column.add(buildDeleteCard(), cc);

        // Keeps the cards at their normal width instead of stretching across the window.
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTHWEST;
        c.weightx = 1;
        c.weighty = 1;
        holder.add(column, c);
        content.add(holder, BorderLayout.CENTER);

        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveProfile();
            }
        });
        reset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refresh();
            }
        });

        refresh();
    }

    // The "Delete profile" card at the bottom of the screen.
    private JPanel buildDeleteCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(20, 0));
        card.setBorder(new EmptyBorder(18, 28, 18, 28));

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new javax.swing.BoxLayout(texts, javax.swing.BoxLayout.Y_AXIS));
        texts.add(Theme.label("Delete profile", Font.BOLD, 14, Theme.RED));
        texts.add(javax.swing.Box.createVerticalStrut(4));
        texts.add(Theme.label("<html>Permanently removes your profile and all of your schedules, tasks,<br>"
                + "income and expenses. This cannot be undone.</html>", Font.PLAIN, 12, Theme.MUTED));
        card.add(texts, BorderLayout.CENTER);

        Theme.FlatButton delete = Theme.dangerButton("Delete My Profile");
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(delete);
        card.add(right, BorderLayout.EAST);

        delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmDelete();
            }
        });
        return card;
    }

    // Asks the user to type DELETE before anything is deleted.
    private void confirmDelete() {
        final FormDialog dialog = new FormDialog(this, "Delete Profile",
                "This removes \"" + user.getName() + "\" and ALL saved records for good.",
                "Delete Everything");
        final JTextField confirm = Theme.field(20);
        dialog.addRow("Type DELETE", confirm);
        dialog.setValidator(new FormDialog.Validator() {
            @Override
            public String validate() {
                if (!confirm.getText().trim().equals("DELETE")) {
                    return "Type DELETE in capital letters to confirm.";
                }
                return null;
            }
        });
        if (dialog.showDialog()) {
            app.deleteProfile();
        }
    }

    private void addField(JPanel form, int row, String label, JTextField field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 14, 20);
        JLabel l = Theme.label(label, Font.BOLD, 12, Theme.TEXT);
        l.setPreferredSize(new Dimension(90, 32));
        form.add(l, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 14, 0);
        form.add(field, c);
    }

    // Puts the saved profile values back in the text boxes.
    @Override
    public void refresh() {
        nameField.setText(user.getName());
        programField.setText(user.getProgram());
        schoolField.setText(user.getSchool());
        workplaceField.setText(user.getWorkplace());
        messageLabel.setText(" ");
    }

    private void saveProfile() {
        String name = FormDialog.clean(nameField.getText());
        String program = FormDialog.clean(programField.getText());
        String school = FormDialog.clean(schoolField.getText());
        String workplace = FormDialog.clean(workplaceField.getText());

        if (name.isEmpty() || program.isEmpty() || school.isEmpty() || workplace.isEmpty()) {
            messageLabel.setForeground(Theme.RED);
            messageLabel.setText("Please fill in all fields.");
            return;
        }
        user.setName(name);
        user.setProgram(program);
        user.setSchool(school);
        user.setWorkplace(workplace);
        app.save();
        app.updateUserInfo();
        messageLabel.setForeground(Theme.GREEN);
        messageLabel.setText("Profile saved.");
    }
}
