package gui;

import java.awt.Component;
import javax.swing.JOptionPane;

public class Mensagens {

    public static void sucesso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // Pergunta Sim/Não: devolve true se o usuário clicar em Sim
    public static boolean confirmar(Component pai, String texto) {
        int resposta = JOptionPane.showConfirmDialog(pai, texto, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resposta == JOptionPane.YES_OPTION;
    }
}