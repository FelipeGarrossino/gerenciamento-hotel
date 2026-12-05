package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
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
import servico.HospedeServico;

public class PainelHospedes extends JPanel {
    private HospedeServico servico;
    private Hospede selecionado = null; // hóspede clicado na tabela (null = nenhum)

    private JTextField txtNome = new JTextField(15);
    private JTextField txtCpf = new JTextField(11);
    private JTextField txtTelefone = new JTextField(12);
    private JTextField txtBusca = new JTextField(12);

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    public PainelHospedes(HospedeServico servico) {
        this.servico = servico;
        setLayout(new BorderLayout(5, 5));

        // Formulário
        JPanel linhaForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaForm.add(new JLabel("Nome:"));
        linhaForm.add(txtNome);
        linhaForm.add(new JLabel("CPF:"));
        linhaForm.add(txtCpf);
        linhaForm.add(new JLabel("Telefone:"));
        linhaForm.add(txtTelefone);

        // Busca
        JPanel linhaBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnBuscar = new JButton("Buscar por nome");
        JButton btnTodos = new JButton("Mostrar todos");
        linhaBusca.add(txtBusca);
        linhaBusca.add(btnBuscar);
        linhaBusca.add(btnTodos);

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.add(linhaForm);
        topo.add(linhaBusca);
        add(topo, BorderLayout.NORTH);

        // Tabela (as células não podem ser editadas direto)
        modeloTabela = new DefaultTableModel(new String[] { "ID", "Nome", "CPF", "Telefone" }, 0) {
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
        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");
        linhaBotoes.add(btnSalvar);
        linhaBotoes.add(btnExcluir);
        linhaBotoes.add(btnLimpar);
        add(linhaBotoes, BorderLayout.SOUTH);

        // Ações dos botões
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limparCampos());
        btnBuscar.addActionListener(e -> buscar());
        btnTodos.addActionListener(e -> atualizar());

        atualizar();
    }

    // Recarrega a tabela com todos os hóspedes
    public void atualizar() {
        txtBusca.setText("");
        preencherTabela(servico.listar());
    }

    private void preencherTabela(List<Hospede> lista) {
        modeloTabela.setRowCount(0);
        for (Hospede h : lista) {
            modeloTabela.addRow(new Object[] { h.getId(), h.getNome(), h.getCpf(), h.getTelefone() });
        }
    }

    private void selecionarLinha() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            selecionado = null;
            return;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        selecionado = servico.buscarPorId(id);
        if (selecionado != null) {
            txtNome.setText(selecionado.getNome());
            txtCpf.setText(selecionado.getCpf());
            txtTelefone.setText(selecionado.getTelefone());
        }
    }

    // Se nenhum hóspede está selecionado, cadastra um novo; senão, altera o selecionado
    private void salvar() {
        try {
            if (selecionado == null) {
                servico.cadastrar(txtNome.getText(), txtCpf.getText(), txtTelefone.getText());
                Mensagens.sucesso(this, "Hóspede cadastrado com sucesso!");
            } else {
                servico.alterar(selecionado, txtNome.getText(), txtCpf.getText(), txtTelefone.getText());
                Mensagens.sucesso(this, "Hóspede alterado com sucesso!");
            }
            limparCampos();
            atualizar();
        } catch (DadosInvalidosException e) {
            Mensagens.aviso(this, e.getMessage());
        }
    }

    private void excluir() {
        if (selecionado == null) {
            Mensagens.aviso(this, "Selecione um hóspede na tabela.");
            return;
        }
        if (Mensagens.confirmar(this, "Deseja excluir o hóspede " + selecionado.getNome() + "?")) {
            try {
                servico.excluir(selecionado);
                limparCampos();
                atualizar();
            } catch (OperacaoInvalidaException e) {
                Mensagens.erro(this, e.getMessage());
            }
        }
    }

    private void buscar() {
        String trecho = txtBusca.getText().trim();
        if (trecho.isEmpty()) {
            atualizar();
        } else {
            preencherTabela(servico.buscarPorNome(trecho));
        }
    }

    private void limparCampos() {
        tabela.clearSelection();
        selecionado = null;
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
    }
}