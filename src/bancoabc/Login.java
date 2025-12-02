package bancoabc;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class Login {

    private final Usuario[] usuarios = {
        new Usuario("Isaac", "1234", "Administrador"),
        new Usuario("Sergio", "2345", "Administrador"),
        new Usuario("Adrian", "7274", "Administrador"),
        new Usuario("Omar", "4567", "Administrador")
    };

    public Usuario iniciarSesion() {
        JPanel panel = new JPanel();
        JTextField userField = new JTextField(10);
        JPasswordField passField = new JPasswordField(10);
        panel.add(new JLabel("Usuario:"));
        panel.add(userField);
        panel.add(new JLabel("Contraseña:"));
        panel.add(passField);

        int opt = JOptionPane.showConfirmDialog(null, panel, "Inicio de sesión", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opt != JOptionPane.OK_OPTION) {
            return null;
        }

        String u = userField.getText();
        String p = new String(passField.getPassword());

        for (Usuario usr : usuarios) {
            if (usr.getUsername().equals(u) && usr.getPassword().equals(p)) {
                JOptionPane.showMessageDialog(null, "Bienvenido, " + usr.getNombre());
                return usr;
            }
        }
        JOptionPane.showMessageDialog(null, "Credenciales inválidas.");
        return null;
    }
}