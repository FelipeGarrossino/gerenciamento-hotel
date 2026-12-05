package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import excecao.DadosInvalidosException;
import excecao.OperacaoInvalidaException;
import modelo.Hospede;
import modelo.Quarto;
import modelo.Reserva;
import servico.HospedeServico;
import servico.QuartoServico;
import servico.ReservaServico;

public class PainelReservas extends JPanel {
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private ReservaServico reservaServico;
    private HospedeServico hospedeServico;
    private QuartoServico quartoServico;

    private JComboBox<Hospede> cmbHospede = new JComboBox<>();
    private JComboBox<Quarto> cmbQuarto = new JComboBox<>();
    private JTextField txtEntrada = new JTextField(8);
    private JTextField txtSaida = new JTextField(8);

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    public PainelReservas(ReservaServico reservaServico, HospedeServico hospedeServico,
            QuartoServico quartoServico) {
        this.reservaServico = reservaServico;
        this.hospedeServico = hospedeServico;
        this.quartoServico = quartoServico;
        setLayout(new BorderLayout(5, 5));

        // Formulário (duas linhas)
        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha1.add(new JLabel("Hóspede:"));
        linha1.add(cmbHospede);
        linha1.add(new JLabel("Quarto:"));
        linha1.add(cmbQuarto);

        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha2.add(new JLabel("Entrada (dd/mm/aaaa):"));
        linha2.add(txtEntrada);
        linha2.add(new JLabel("Saída (dd/mm/aaaa):"));
        linha2.add(txtSaida);

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.add(linha1);
        topo.add(linha2);
        add(topo, BorderLayout.NORTH);

        // Tabela
        modeloTabela = new DefaultTableModel(
                new String[] { "ID", "Hóspede", "Quarto", "Entrada", "Saída", "Dias", "Total", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherDatasDaSelecao();
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Botões
        JPanel linhaBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnReservar = new JButton("Reservar");
        JButton btnAlterar = new JButton("Alterar datas");
        JButton btnCheckIn = new JButton("Check-in");
        JButton btnCheckOut = new JButton("Check-out");
        JButton btnCancelar = new JButton("Cancelar reserva");
        JButton btnExcluir = new JButton("Excluir");
        linhaBotoes.add(btnReservar);
        linhaBotoes.add(btnAlterar);
        linhaBotoes.add(btnCheckIn);
        linhaBotoes.add(btnCheckOut);
        linhaBotoes.add(btnCancelar);
        linhaBotoes.add(btnExcluir);
        add(linhaBotoes, BorderLayout.SOUTH);

        btnReservar.addActionListener(e -> reservar());
        btnAlterar.addActionListener(e -> alterarDatas());
        btnCheckIn.addActionListener(e -> checkIn());
        btnCheckOut.addActionListener(e -> checkOut());
        btnCancelar.addActionListener(e -> cancelar());
        btnExcluir.addActionListener(e -> excluir());

        atualizar();
    }

    // Recarrega os combos (hóspedes e quartos) e a tabela
    public void atualizar() {
        cmbHospede.removeAllItems();
        for (Hospede h : hospedeServico.listar()) {
            cmbHospede.addItem(h);
        }
        cmbQuarto.removeAllItems();
        for (Quarto q : quartoServico.listar()) {
            cmbQuarto.addItem(q);
        }

        modeloTabela.setRowCount(0);
        for (Reserva r : reservaServico.listar()) {
            modeloTabela.addRow(new Object[] {
                    r.getId(),
                    r.getHospede().getNome(),
                    r.getQuarto().getNumero(),
                    r.getDataEntrada().format(FORMATO),
                    r.getDataSaida().format(FORMATO),
                    r.calcularDias(),
                    "R$ " + String.format("%.2f", r.calcularTotal()),
                    r.getStatus() });
        }
    }

    private Reserva reservaSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Selecione uma reserva na tabela.");
            return null;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        return reservaServico.buscarPorId(id);
    }

    private void preencherDatasDaSelecao() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            txtEntrada.setText((String) modeloTabela.getValueAt(linha, 3));
            txtSaida.setText((String) modeloTabela.getValueAt(linha, 4));
        }
    }

    private LocalDate lerData(String texto) throws DadosInvalidosException {
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            throw new DadosInvalidosException("Data inválida. Use o formato dd/mm/aaaa (ex.: 25/12/2026).");
        }
    }

    private void reservar() {
        try {
            Hospede hospede = (Hospede) cmbHospede.getSelectedItem();
            Quarto quarto = (Quarto) cmbQuarto.getSelectedItem();
            LocalDate entrada = lerData(txtEntrada.getText());
            LocalDate saida = lerData(txtSaida.getText());
            reservaServico.criar(hospede, quarto, entrada, saida);
            Mensagens.sucesso(this, "Reserva criada com sucesso!");
            txtEntrada.setText("");
            txtSaida.setText("");
            atualizar();
        } catch (DadosInvalidosException | OperacaoInvalidaException e) {
            Mensagens.aviso(this, e.getMessage());
        }
    }

    private void alterarDatas() {
        Reserva r = reservaSelecionada();
        if (r == null) {
            return;
        }
        try {
            reservaServico.alterarDatas(r, lerData(txtEntrada.getText()), lerData(txtSaida.getText()));
            Mensagens.sucesso(this, "Datas alteradas com sucesso!");
            atualizar();
        } catch (DadosInvalidosException | OperacaoInvalidaException e) {
            Mensagens.aviso(this, e.getMessage());
        }
    }

    private void checkIn() {
        Reserva r = reservaSelecionada();
        if (r == null) {
            return;
        }
        try {
            reservaServico.fazerCheckIn(r);
            Mensagens.sucesso(this, "Check-in realizado!");
            atualizar();
        } catch (OperacaoInvalidaException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }

    private void checkOut() {
        Reserva r = reservaSelecionada();
        if (r == null) {
            return;
        }
        try {
            double total = reservaServico.fazerCheckOut(r);
            Mensagens.sucesso(this, "Check-out realizado!\nHóspede: " + r.getHospede().getNome()
                    + "\nDias: " + r.calcularDias()
                    + "\nTotal a pagar: R$ " + String.format("%.2f", total));
            atualizar();
        } catch (OperacaoInvalidaException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }

    private void cancelar() {
        Reserva r = reservaSelecionada();
        if (r == null) {
            return;
        }
        if (Mensagens.confirmar(this, "Deseja cancelar a reserva " + r.getId() + "?")) {
            try {
                reservaServico.cancelar(r);
                atualizar();
            } catch (OperacaoInvalidaException e) {
                Mensagens.erro(this, e.getMessage());
            }
        }
    }

    private void excluir() {
        Reserva r = reservaSelecionada();
        if (r == null) {
            return;
        }
        if (Mensagens.confirmar(this, "Deseja excluir a reserva " + r.getId() + "?")) {
            try {
                reservaServico.excluir(r);
                atualizar();
            } catch (OperacaoInvalidaException e) {
                Mensagens.erro(this, e.getMessage());
            }
        }
    }
}