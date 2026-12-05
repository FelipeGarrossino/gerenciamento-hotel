package gui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

import servico.HospedeServico;
import servico.QuartoServico;
import servico.ReservaServico;

public class JanelaPrincipal extends JFrame {

    public JanelaPrincipal() {
        super("Gerenciamento de Hotel");

        // Os serviços são criados uma única vez e compartilhados entre as telas
        ReservaServico reservaServico = new ReservaServico();
        HospedeServico hospedeServico = new HospedeServico(reservaServico);
        QuartoServico quartoServico = new QuartoServico(reservaServico);

        PainelHospedes painelHospedes = new PainelHospedes(hospedeServico);
        PainelQuartos painelQuartos = new PainelQuartos(quartoServico);
        PainelReservas painelReservas = new PainelReservas(reservaServico, hospedeServico, quartoServico);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Hóspedes", painelHospedes);
        abas.addTab("Quartos", painelQuartos);
        abas.addTab("Reservas", painelReservas);

        // Ao trocar de aba, todas as telas recarregam os dados
        abas.addChangeListener(e -> {
            painelHospedes.atualizar();
            painelQuartos.atualizar();
            painelReservas.atualizar();
        });

        add(abas);
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
}