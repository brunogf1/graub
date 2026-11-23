package view;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class TelaLista extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaLista.class.getName());
    
private DefaultTableModel modelo;
private TableRowSorter<DefaultTableModel> sorter;

public TelaLista() {
    initComponents();
    setLocationRelativeTo(null);
    configurarTabela();
    carregarDadosFicticios();
    atualizarRodape();
    configurarEventos();
}

private void configurarEventos() {
    btnBuscar.addActionListener(e -> buscar());
    txtBusca.addActionListener(e -> buscar()); // Enter no campo também busca
    btnNovo.addActionListener(e -> novoChamado());
    btnAbrir.addActionListener(e -> abrirSelecionado());
    btnPainel.addActionListener(e -> {
        dispose();
        new TelaPainel().setVisible(true);
    });
    btnSair.addActionListener(e -> {
        dispose();
        new TelaLogin().setVisible(true);
    });
    tblChamados.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == 2) {
                abrirSelecionado(); // duplo clique abre
            }
        }
    });
}

private void configurarTabela() {
    modelo = new DefaultTableModel(
            new Object[]{"Nº", "Título", "Analista", "Etapa atual", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // tabela só de leitura
        }
    };
    tblChamados.setModel(modelo);
    sorter = new TableRowSorter<>(modelo);
    tblChamados.setRowSorter(sorter);
    tblChamados.setRowHeight(28);
    tblChamados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    tblChamados.getColumnModel().getColumn(0).setMaxWidth(90);
    tblChamados.getColumnModel().getColumn(4).setMaxWidth(110);
}

// Dados fictícios só para a demonstração; depois vêm do ChamadoDAO.
private void carregarDadosFicticios() {
    modelo.addRow(new Object[]{"10234", "Erro ao emitir relatório de estoque", "Maria Souza", "Teste", "Pendente"});
    modelo.addRow(new Object[]{"10231", "Lentidão na tela de pedidos", "Carlos Lima", "Análise", "Pendente"});
    modelo.addRow(new Object[]{"10227", "Ajuste de máscara de CPF no cadastro", "Maria Souza", "Validação", "Completo"});
    modelo.addRow(new Object[]{"10219", "Falha na importação de planilha", "João Pereira", "Correção", "Pendente"});
    modelo.addRow(new Object[]{"10212", "Permissão de acesso ao módulo fiscal", "Carlos Lima", "Encerrado", "Completo"});
}

private void atualizarRodape() {
    lblRodape.setText("Mostrando " + tblChamados.getRowCount() + " chamados (dados fictícios)");
}

private void buscar() {
    String termo = txtBusca.getText().trim();
    if (termo.isEmpty()) {
        sorter.setRowFilter(null);
    } else {
        sorter.setRowFilter(RowFilter.regexFilter(Pattern.quote(termo), 0)); // coluna 0 = número
    }
    atualizarRodape();
}

private void novoChamado() {
    TelaCadastro dlg = new TelaCadastro(this, true); // true = bloqueia a lista até fechar
    dlg.setVisible(true);
    if (dlg.isSalvo()) {
        modelo.addRow(new Object[]{dlg.getNumero(), dlg.getTitulo(),
                dlg.getAnalista(), "Identificação", "Pendente"});
        atualizarRodape();
    }
}

private void abrirSelecionado() {
    int linha = tblChamados.getSelectedRow();
    if (linha < 0) {
        JOptionPane.showMessageDialog(this, "Selecione um chamado na tabela.");
        return;
    }
    String numero = tblChamados.getValueAt(linha, 0).toString();
    String titulo = tblChamados.getValueAt(linha, 1).toString();
    String analista = tblChamados.getValueAt(linha, 2).toString();
    dispose();
    new TelaDetalhes(numero, titulo, analista).setVisible(true);
}
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        btnNovo = new javax.swing.JButton();
        txtBusca = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnAbrir = new javax.swing.JButton();
        scrollChamados = new javax.swing.JScrollPane();
        tblChamados = new javax.swing.JTable();
        lblRodape = new javax.swing.JLabel();
        pnlTopo = new javax.swing.JPanel();
        lblSistema = new javax.swing.JLabel();
        btnChamados = new javax.swing.JButton();
        btnPainel = new javax.swing.JButton();
        lblAnalista = new javax.swing.JLabel();
        btnSair = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1024, 720));
        setResizable(false);
        getContentPane().setLayout(null);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblTitulo.setText("Chamados");
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(32, 80, 400, 34);

        btnNovo.setBackground(new java.awt.Color(0, 0, 0));
        btnNovo.setForeground(new java.awt.Color(255, 255, 255));
        btnNovo.setText("+ Novo chamado");
        btnNovo.setOpaque(true);
        getContentPane().add(btnNovo);
        btnNovo.setBounds(822, 76, 170, 40);
        getContentPane().add(txtBusca);
        txtBusca.setBounds(32, 132, 320, 40);

        btnBuscar.setText("Buscar");
        getContentPane().add(btnBuscar);
        btnBuscar.setBounds(364, 132, 140, 40);

        btnAbrir.setText("Abrir chamado");
        getContentPane().add(btnAbrir);
        btnAbrir.setBounds(516, 132, 140, 40);

        tblChamados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        scrollChamados.setViewportView(tblChamados);

        getContentPane().add(scrollChamados);
        scrollChamados.setBounds(32, 196, 960, 480);

        lblRodape.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        getContentPane().add(lblRodape);
        lblRodape.setBounds(32, 684, 960, 20);

        pnlTopo.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, new java.awt.Color(0, 0, 0)));
        pnlTopo.setForeground(new java.awt.Color(255, 255, 255));
        pnlTopo.setPreferredSize(new java.awt.Dimension(1024, 56));

        lblSistema.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblSistema.setText("Evidências de Chamados");

        btnChamados.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnChamados.setText("Chamados");
        btnChamados.setBorderPainted(false);
        btnChamados.setDefaultCapable(false);
        btnChamados.addActionListener(this::btnChamadosActionPerformed);

        btnPainel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPainel.setText("Painel");
        btnPainel.setBorderPainted(false);
        btnPainel.setDefaultCapable(false);

        lblAnalista.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblAnalista.setText("Analista: Bruno");
        lblAnalista.setToolTipText("");

        btnSair.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSair.setText("Sair");
        btnSair.setBorderPainted(false);
        btnSair.setDefaultCapable(false);

        javax.swing.GroupLayout pnlTopoLayout = new javax.swing.GroupLayout(pnlTopo);
        pnlTopo.setLayout(pnlTopoLayout);
        pnlTopoLayout.setHorizontalGroup(
            pnlTopoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopoLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(lblSistema)
                .addGap(61, 61, 61)
                .addComponent(btnChamados, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(52, 52, 52)
                .addComponent(btnPainel, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 170, Short.MAX_VALUE)
                .addComponent(lblAnalista)
                .addGap(48, 48, 48)
                .addComponent(btnSair)
                .addGap(37, 37, 37))
        );
        pnlTopoLayout.setVerticalGroup(
            pnlTopoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopoLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlTopoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSistema)
                    .addComponent(btnChamados)
                    .addComponent(btnPainel)
                    .addComponent(lblAnalista)
                    .addComponent(btnSair))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        getContentPane().add(pnlTopo);
        pnlTopo.setBounds(0, 0, 1024, 56);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnChamadosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChamadosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnChamadosActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TelaLista().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbrir;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnChamados;
    private javax.swing.JButton btnNovo;
    private javax.swing.JButton btnPainel;
    private javax.swing.JButton btnSair;
    private javax.swing.JLabel lblAnalista;
    private javax.swing.JLabel lblRodape;
    private javax.swing.JLabel lblSistema;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlTopo;
    private javax.swing.JScrollPane scrollChamados;
    private javax.swing.JTable tblChamados;
    private javax.swing.JTextField txtBusca;
    // End of variables declaration//GEN-END:variables
}
