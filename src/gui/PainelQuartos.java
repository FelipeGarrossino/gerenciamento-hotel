package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import modelo.Quarto;
import modelo.QuartoLuxo;
import servico.QuartoServico;

public class PainelQuartos extends JPanel {
    private QuartoServico servico;
    private Quarto selecionado = null;

    private JTextField txtNumero = new JTextField(5);
    private JTextField txtValor = new JTextField(7);
    private JComboBox<String> cmbTipo = new JComboBox<>(new String[] { "Simples", "Luxo" });
    private JCheckBox chkVaranda = new JCheckBox("Tem varanda");

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    public PainelQuartos(QuartoServico servico) {
        this.servico = servico;
        setLayout(new BorderLayout(5, 5));

        // Formulário
        JPanel linhaForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaForm.add(new JLabel("Número:"));
        linhaForm.add(txtNumero);
        linhaForm.add(new JLabel("Valor base (R$):"));
        linhaForm.add(txtValor);
        linhaForm.add(new JLabel("Tipo:"));
        linhaForm.add(cmbTipo);
        linhaForm.add(chkVaranda);
        chkVaranda.setEnabled(false); // só faz sentido para quarto de luxo
        cmbTipo.addActionListener(e -> chkVaranda.setEnabled("Luxo".equals(cmbTipo.getSelectedItem())));
        add(linhaForm, BorderLayout.NORTH);

        // Tabela
        modeloTabela = new DefaultTableModel(new String[] { "Número", "Tipo", "Diária (R$)", "Situação" }, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selecionarLinha();
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Botões
        JPanel linhaBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnCadastrar = new JButton("Cadastrar novo");
        JButton btnAlterar = new JButton("Alterar valor");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");
        linhaBotoes.add(btnCadastrar);
        linhaBotoes.add(btnAlterar);
        linhaBotoes.add(btnExcluir);
        linhaBotoes.add(btnLimpar);
        add(linhaBotoes, BorderLayout.SOUTH);

        btnCadastrar.addActionListener(e -> cadastrar());
        btnAlterar.addActionListener(e -> alterarValor());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limparCampos());

        atualizar();
    }

    public void atualizar() {
        modeloTabela.setRowCount(0);
        List<Quarto> lista = servico.listar();
        for (Quarto q : lista) {
            String situacao = q.isOcupado() ? "Ocupado" : "Livre";
            modeloTabela.addRow(new Object[] { q.getNumero(), q.getTipo(),
                    String.format("%.2f", q.calcularDiaria()), situacao });
        }
    }

    private void selecionarLinha() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            selecionado = null;
            return;
        }
        int numero = (int) modeloTabela.getValueAt(linha, 0);
        selecionado = servico.buscarPorNumero(numero);
        if (selecionado != null) {
            txtNumero.setText(String.valueOf(selecionado.getNumero()));
            txtNumero.setEditable(false); // o número do quarto não muda
            txtValor.setText(String.format("%.2f", selecionado.getValorBase()));
            cmbTipo.setSelectedItem(selecionado.getTipo());
            if (selecionado instanceof QuartoLuxo) {
                chkVaranda.setSelected(((QuartoLuxo) selecionado).isTemVaranda());
            } else {
                chkVaranda.setSelected(false);
            }
        }
    }

    // Aceita "150" ou "150,50" ou "150.50"
    private double lerValor() {
        return Double.parseDouble(txtValor.getText().trim().replace(",", "."));
    }

    private void cadastrar() {
        if (selecionado != null) {
            Mensagens.aviso(this, "Clique em Limpar antes de cadastrar um novo quarto.");
            return;
        }
        try {
            int numero = Integer.parseInt(txtNumero.getText().trim());
            double valor = lerValor();
            if ("Luxo".equals(cmbTipo.getSelectedItem())) {
                servico.cadastrarLuxo(numero, valor, chkVaranda.isSelected());
            } else {
                servico.cadastrarSimples(numero, valor);
            }
            Mensagens.sucesso(this, "Quarto cadastrado com sucesso!");
            limparCampos();
            atualizar();
        } catch (NumberFormatException e) {
            Mensagens.aviso(this, "Digite apenas números no número do quarto e no valor.");
        } catch (DadosInvalidosException e) {
            Mensagens.aviso(this, e.getMessage());
        }
    }

    private void alterarValor() {
        if (selecionado == null) {
            Mensagens.aviso(this, "Selecione um quarto na tabela.");
            return;
        }
        try {
            servico.alterarValor(selecionado, lerValor());
            Mensagens.sucesso(this, "Valor alterado com sucesso!");
            limparCampos();
            atualizar();
        } catch (NumberFormatException e) {
            Mensagens.aviso(this, "Digite um valor válido.");
        } catch (DadosInvalidosException e) {
            Mensagens.aviso(this, e.getMessage());
        }
    }

    private void excluir() {
        if (selecionado == null) {
            Mensagens.aviso(this, "Selecione um quarto na tabela.");
            return;
        }
        if (Mensagens.confirmar(this, "Deseja excluir o quarto " + selecionado.getNumero() + "?")) {
            try {
                servico.excluir(selecionado);
                limparCampos();
                atualizar();
            } catch (OperacaoInvalidaException e) {
                Mensagens.erro(this, e.getMessage());
            }
        }
    }

    private void limparCampos() {
        tabela.clearSelection();
        selecionado = null;
        txtNumero.setText("");
        txtNumero.setEditable(true);
        txtValor.setText("");
        cmbTipo.setSelectedIndex(0);
        chkVaranda.setSelected(false);
    }
}