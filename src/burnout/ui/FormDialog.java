package burnout.ui;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// A pop-up form with labeled rows and OK / Cancel buttons.
// If the validator returns a message, it is shown inside the form and the form stays open.
public class FormDialog {

    public interface Validator {
        // Returns an error message, or null if everything is fine.
        String validate();
    }

    private final String title;
    private final Component parent;
    private final JPanel root = new JPanel(new BorderLayout(0, 16));
    private final JPanel form = new JPanel(new GridBagLayout());
    private final JLabel errorLabel = new JLabel(" ");
    private final Theme.FlatButton okButton;
    private JDialog dialog;          // only created when the form is shown
    private JComponent firstField;
    private Validator validator;
    private boolean confirmed = false;
    private int row = 0;

    public FormDialog(Component parent, String title, String subtitle, String okText) {
        this.parent = parent;
        this.title = title;

        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(24, 28, 18, 28));

        // Title and subtitle
        JPanel head = new JPanel(new BorderLayout(0, 4));
        head.setOpaque(false);
        head.add(Theme.label(title, Font.BOLD, 18, Theme.TEXT), BorderLayout.NORTH);
        head.add(Theme.label(subtitle, Font.PLAIN, 12, Theme.MUTED), BorderLayout.CENTER);
        root.add(head, BorderLayout.NORTH);

        form.setOpaque(false);
        root.add(form, BorderLayout.CENTER);

        // Error message and buttons
        errorLabel.setFont(Theme.font(Font.PLAIN, 12));
        errorLabel.setForeground(Theme.RED);
        errorLabel.setVerticalAlignment(JLabel.TOP);
        errorLabel.setPreferredSize(new Dimension(10, 34));

        Theme.FlatButton cancel = Theme.secondaryButton("Cancel");
        okButton = Theme.primaryButton(okText);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(okButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(errorLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        cancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                close();
            }
        });
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submit();
            }
        });
    }

    // Removes the "|" character (the data file uses it as a separator) and extra spaces.
    // It does the same cleaning as InputHelper.readText in the console version.
    public static String clean(String text) {
        return text.trim().replace("|", "/");
    }

    public void addRow(String labelText, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 12, 18);
        JLabel label = Theme.label(labelText, Font.BOLD, 12, Theme.TEXT);
        label.setPreferredSize(new Dimension(92, 32));
        form.add(label, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 12, 0);
        form.add(field, c);

        if (firstField == null) {
            firstField = field;
        }
    }

    public void setValidator(Validator validator) {
        this.validator = validator;
    }

    // The window used as the parent of the message boxes opened from the form.
    public Component getWindow() {
        return dialog != null ? dialog : root;
    }

    // The panel that contains the whole form.
    public JComponent getContent() {
        return root;
    }

    private void close() {
        if (dialog != null) {
            dialog.dispose();
        }
    }

    private void submit() {
        if (validator != null) {
            String message = validator.validate();
            if (message != null) {
                errorLabel.setText("<html>" + Theme.escapeHtml(message) + "</html>");
                return;
            }
        }
        confirmed = true;
        close();
    }

    // Shows the form and returns true if the user clicked OK.
    public boolean showDialog() {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.getRootPane().registerKeyboardAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                close();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                if (firstField != null) {
                    firstField.requestFocusInWindow();
                }
            }
        });
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return confirmed;
    }
}
