import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import gui.JanelaPrincipal;

public class App {
    public static void main(String[] args) {
        try {
            // Deixa a janela com a aparência do seu sistema (Windows)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // se não conseguir, usa a aparência padrão do Java
        }
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}