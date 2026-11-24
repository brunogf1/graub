package view;

import app.AppService;
import app.Chamado;

import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

public class TelaPainel extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaPainel.class.getName());

private DefaultTableModel modelo;
private TableRowSorter<DefaultTableModel> sorter;

public TelaPainel() {
    initComponents();
    setLocationRelativeTo(null);
    configurarTabela();
    carregarDadosChamados();
    aplicarFiltro();

    if (app.Sessao.usuario()!=null) lblAnalista.setText("Analista: " + app.Sessao.usuario().nome());
    configurarEventos();
}

private void configurarEventos() {
    cmbAnalista.addActionListener(e -> aplicarFiltro());
    chkSomentePend.addActionListener(e -> aplicarFiltro());
    btnAbrir.addActionListener(e -> abrirSelecionado());
    btnChamados.addActionListener(e -> {
        dispose();
        new TelaLista().setVisible(true);
    });
    btnSair.addActionListener(e -> {
        app.Sessao.encerrar();
        dispose();
        new TelaLogin().setVisible(true);
    });
}

private void configurarTabela() {
    modelo = new DefaultTableModel(
            new Object[]{"Chamado", "Título", "Analista", "Pendências", "Completude", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
        @Override
        public Class<?> getColumnClass(int column) {
            return column == 4 ? Integer.class : String.class; // ordena a completude como número
        }
    };
    tblPainel.setModel(modelo);
    sorter = new TableRowSorter<>(modelo);
    tblPainel.setRowSorter(sorter);
    tblPainel.setRowHeight(32);
    tblPainel.getColumnModel().getColumn(0).setPreferredWidth(90);
    tblPainel.getColumnModel().getColumn(1).setPreferredWidth(300);
    tblPainel.getColumnModel().getColumn(2).setPreferredWidth(120);
    tblPainel.getColumnModel().getColumn(3).setPreferredWidth(250);
    tblPainel.getColumnModel().getColumn(4).setPreferredWidth(200);
    tblPainel.getColumnModel().getColumn(4).setCellRenderer(new BarraRenderer());
    tblPainel.getColumnModel().getColumn(5).setMinWidth(0);
    tblPainel.getColumnModel().getColumn(5).setMaxWidth(0);
    tblPainel.getColumnModel().getColumn(5).setWidth(0);
}

private void carregarDadosChamados() {
    modelo.setRowCount(0);
    cmbAnalista.setModel(new javax.swing.DefaultComboBoxModel<>(java.util.stream.Stream.concat(java.util.stream.Stream.of("Todos"),AppService.responsaveis().stream()).toArray(String[]::new)));
    for(Chamado c:AppService.listar("")) modelo.addRow(new Object[]{c.numero(),c.titulo(),c.responsavel(),c.pendencias().isBlank()?"-":c.pendencias(),c.completude(),c.status()});
}
// Desenha a barra de progresso dentro da célula
private static class BarraRenderer extends JProgressBar implements TableCellRenderer {
    BarraRenderer() {
        super(0, 100);
        setStringPainted(true);
    }
    @Override
    public java.awt.Component getTableCellRendererComponent(JTable t, Object valor,
            boolean selecionado, boolean foco, int linha, int coluna) {
        setValue((Integer) valor);
        return this;
    }
}

private void aplicarFiltro() {
    final String analista = cmbAnalista.getSelectedItem().toString();
    final boolean soPend = chkSomentePend.isSelected();

    sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
        @Override
        public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
            boolean okAnalista = analista.equals("Todos") || e.getStringValue(2).equals(analista);
            String status=String.valueOf(e.getValue(5));
            boolean okPend = !soPend || (!encerrado(status) && (Integer)e.getValue(4)<100);
            return okAnalista && okPend;
        }
    });
    atualizarKpis();
}

// Indicadores calculados sobre todas as linhas do modelo
private boolean encerrado(String status) {
    return "Concluído".equalsIgnoreCase(status)||"Encerrado".equalsIgnoreCase(status);
}

private void atualizarKpis() {
    int total=modelo.getRowCount();
    int abertos=0,comPendencias=0,prontosParaEncerrar=0,soma=0;
    for(int i=0;i<total;i++) {
        int percentual=(Integer)modelo.getValueAt(i,4);
        String status=String.valueOf(modelo.getValueAt(i,5));
        boolean encerrado=encerrado(status);
        soma+=percentual;
        if(!encerrado) {
            abertos++;
            if(percentual==100)prontosParaEncerrar++;
            else comPendencias++;
        }
    }
    lblKpi1Valor.setText(String.valueOf(abertos));
    lblKpi2Valor.setText(String.valueOf(comPendencias));
    lblKpi3Valor.setText(String.valueOf(prontosParaEncerrar));
    lblKpi4Valor.setText((total==0?0:soma/total)+"%");
    lblRodape.setText("Mostrando "+tblPainel.getRowCount()+" de "+total
            +" chamados. Completude calculada sobre as evidências obrigatórias.");
}
private void abrirSelecionado() {
    int linha = tblPainel.getSelectedRow();
    if (linha < 0) {
        JOptionPane.showMessageDialog(this, "Selecione um chamado na tabela.");
        return;
    }
    String numero = tblPainel.getValueAt(linha, 0).toString();
    String titulo = tblPainel.getValueAt(linha, 1).toString();
    String analista = tblPainel.getValueAt(linha, 2).toString();
    dispose();
    new TelaDetalhes(numero, titulo, analista).setVisible(true);
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTopo = new javax.swing.JPanel();
        lblSistema = new javax.swing.JLabel();
        btnChamados = new javax.swing.JButton();
        btnPainel = new javax.swing.JButton();
        lblAnalista = new javax.swing.JLabel();
        btnSair = new javax.swing.JButton();
        lblTitulo = new javax.swing.JLabel();
        pnlKpi1 = new javax.swing.JPanel();
        lblKpi1Titulo = new javax.swing.JLabel();
        lblKpi1Valor = new javax.swing.JLabel();
        pnlKpi2 = new javax.swing.JPanel();
        lblKpi2Titulo = new javax.swing.JLabel();
        lblKpi2Valor = new javax.swing.JLabel();
        pnlKpi3 = new javax.swing.JPanel();
        lblKpi3Titulo = new javax.swing.JLabel();
        lblKpi3Valor = new javax.swing.JLabel();
        pnlKpi4 = new javax.swing.JPanel();
        lblKpi4Titulo = new javax.swing.JLabel();
        lblKpi4Valor = new javax.swing.JLabel();
        lblAnalista2 = new javax.swing.JLabel();
        cmbAnalista = new javax.swing.JComboBox<>();
        chkSomentePend = new javax.swing.JCheckBox();
        btnAbrir = new javax.swing.JButton();
        scrollPainel = new javax.swing.JScrollPane();
        tblPainel = new javax.swing.JTable();
        lblRodape = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Evidências de Chamados");
        setPreferredSize(new java.awt.Dimension(1024, 720));
        setResizable(false);
        getContentPane().setLayout(null);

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

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblTitulo.setText("Painel de Evidências");
        lblTitulo.setPreferredSize(new java.awt.Dimension(500, 34));
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(32, 80, 500, 34);

        pnlKpi1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        pnlKpi1.setLayout(null);

        lblKpi1Titulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKpi1Titulo.setText("Chamados em aberto");
        pnlKpi1.add(lblKpi1Titulo);
        lblKpi1Titulo.setBounds(16, 12, 196, 20);

        lblKpi1Valor.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblKpi1Valor.setText("0");
        pnlKpi1.add(lblKpi1Valor);
        lblKpi1Valor.setBounds(16, 34, 196, 40);

        getContentPane().add(pnlKpi1);
        pnlKpi1.setBounds(32, 128, 228, 84);

        pnlKpi2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        pnlKpi2.setLayout(null);

        lblKpi2Titulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKpi2Titulo.setText("Com Pendências");
        pnlKpi2.add(lblKpi2Titulo);
        lblKpi2Titulo.setBounds(16, 12, 196, 20);

        lblKpi2Valor.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblKpi2Valor.setText("0");
        pnlKpi2.add(lblKpi2Valor);
        lblKpi2Valor.setBounds(16, 34, 196, 40);

        getContentPane().add(pnlKpi2);
        pnlKpi2.setBounds(276, 128, 228, 84);

        pnlKpi3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        pnlKpi3.setLayout(null);

        lblKpi3Titulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKpi3Titulo.setText("Prontos para Encerrar");
        pnlKpi3.add(lblKpi3Titulo);
        lblKpi3Titulo.setBounds(16, 12, 196, 20);

        lblKpi3Valor.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblKpi3Valor.setText("0");
        pnlKpi3.add(lblKpi3Valor);
        lblKpi3Valor.setBounds(16, 34, 196, 40);

        getContentPane().add(pnlKpi3);
        pnlKpi3.setBounds(520, 128, 228, 84);

        pnlKpi4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        pnlKpi4.setLayout(null);

        lblKpi4Titulo.setText("Completude Média");
        pnlKpi4.add(lblKpi4Titulo);
        lblKpi4Titulo.setBounds(16, 12, 196, 20);

        lblKpi4Valor.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblKpi4Valor.setText("0");
        pnlKpi4.add(lblKpi4Valor);
        lblKpi4Valor.setBounds(16, 34, 196, 40);

        getContentPane().add(pnlKpi4);
        pnlKpi4.setBounds(764, 128, 228, 84);

        lblAnalista2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblAnalista2.setText("Analista");
        getContentPane().add(lblAnalista2);
        lblAnalista2.setBounds(32, 232, 70, 32);

        cmbAnalista.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", " " }));
        getContentPane().add(cmbAnalista);
        cmbAnalista.setBounds(106, 232, 200, 32);

        chkSomentePend.setSelected(true);
        chkSomentePend.setText("Somente com Pendências");
        chkSomentePend.addActionListener(this::chkSomentePendActionPerformed);
        getContentPane().add(chkSomentePend);
        chkSomentePend.setBounds(330, 232, 220, 32);

        btnAbrir.setText("Abrir Chamado");
        getContentPane().add(btnAbrir);
        btnAbrir.setBounds(842, 232, 150, 32);

        tblPainel.setModel(new javax.swing.table.DefaultTableModel(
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
        scrollPainel.setViewportView(tblPainel);

        getContentPane().add(scrollPainel);
        scrollPainel.setBounds(32, 284, 960, 380);

        lblRodape.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblRodape.setText("Completude = regras obrigatórias cumpridas + regras obrigatórias do chamado.");
        getContentPane().add(lblRodape);
        lblRodape.setBounds(32, 676, 960, 20);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnChamadosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChamadosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnChamadosActionPerformed

    private void chkSomentePendActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSomentePendActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkSomentePendActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new TelaPainel().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbrir;
    private javax.swing.JButton btnChamados;
    private javax.swing.JButton btnPainel;
    private javax.swing.JButton btnSair;
    private javax.swing.JCheckBox chkSomentePend;
    private javax.swing.JComboBox<String> cmbAnalista;
    private javax.swing.JLabel lblAnalista;
    private javax.swing.JLabel lblAnalista2;
    private javax.swing.JLabel lblKpi1Titulo;
    private javax.swing.JLabel lblKpi1Valor;
    private javax.swing.JLabel lblKpi2Titulo;
    private javax.swing.JLabel lblKpi2Valor;
    private javax.swing.JLabel lblKpi3Titulo;
    private javax.swing.JLabel lblKpi3Valor;
    private javax.swing.JLabel lblKpi4Titulo;
    private javax.swing.JLabel lblKpi4Valor;
    private javax.swing.JLabel lblRodape;
    private javax.swing.JLabel lblSistema;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlKpi1;
    private javax.swing.JPanel pnlKpi2;
    private javax.swing.JPanel pnlKpi3;
    private javax.swing.JPanel pnlKpi4;
    private javax.swing.JPanel pnlTopo;
    private javax.swing.JScrollPane scrollPainel;
    private javax.swing.JTable tblPainel;
    // End of variables declaration//GEN-END:variables
}






