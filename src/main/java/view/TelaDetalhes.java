package view;

import app.AppService;
import app.Chamado;
import app.Evidencia;
import app.Sessao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;


public class TelaDetalhes extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaDetalhes.class.getName());

 private static final String[] ETAPAS = {"Identificação", "Análise", "Correção", "Teste", "Validação do usuário"};
private static final String[] TIPO_OBRIGATORIO = {"Descrição", null, null, "Resultado de teste", "Aprovação"};
private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

private final String numero;
private DefaultTableModel modelo;
private TableRowSorter<DefaultTableModel> sorter;
private final DefaultListModel<String> modeloPend = new DefaultListModel<>();

public TelaDetalhes(String numero, String titulo, String analista) {
    initComponents();
    this.numero = numero;
    setLocationRelativeTo(null);

    lblTitulo.setText("Chamado #" + numero + " · " + titulo);
    lblInfo.setText("Analista: " + analista);

    configurarTabela();
    lstPendencias.setModel(modeloPend);
    lstPendencias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    barCompletude.setStringPainted(true);
    carregarEvidencias();
    atualizar();
    configurarEventos();
}

private void configurarEventos() {
    cmbFiltro.addActionListener(e -> filtrar());
    btnAdicionar.addActionListener(e -> adicionarEvidencia());
    btnEncerrar.addActionListener(e -> encerrar());
    btnVoltar.addActionListener(e -> voltar());
}

private void configurarTabela() {
    modelo = new DefaultTableModel(
            new Object[]{"Etapa", "Tipo", "Descrição", "Autor", "Data", "Arquivo"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    tblEvidencias.setModel(modelo);
    sorter = new TableRowSorter<>(modelo);
    tblEvidencias.setRowSorter(sorter);
    tblEvidencias.setRowHeight(28);
    tblEvidencias.getColumnModel().getColumn(0).setPreferredWidth(110);
    tblEvidencias.getColumnModel().getColumn(1).setPreferredWidth(120);
    tblEvidencias.getColumnModel().getColumn(2).setPreferredWidth(220);
    tblEvidencias.getColumnModel().getColumn(3).setPreferredWidth(100);
    tblEvidencias.getColumnModel().getColumn(4).setPreferredWidth(100);
    tblEvidencias.getColumnModel().getColumn(5).setMinWidth(0);
    tblEvidencias.getColumnModel().getColumn(5).setMaxWidth(0);
    tblEvidencias.getColumnModel().getColumn(5).setWidth(0);
    tblEvidencias.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override public void mouseClicked(java.awt.event.MouseEvent e) { if(e.getClickCount()==2) abrirAnexoSelecionado(); }
    });
}

private void carregarEvidencias() {
    modelo.setRowCount(0);
    Chamado chamado=AppService.porNumero(numero);
    if(chamado==null)return;
    for(Evidencia e:AppService.evidencias(chamado.id())) modelo.addRow(new Object[]{e.etapa(),e.tipo(),e.descricao(),e.autor(),e.data().format(FMT),e.caminhoArquivo()==null?"":e.caminhoArquivo()});
}
private void abrirAnexoSelecionado() {
    int linha=tblEvidencias.getSelectedRow(); if(linha<0)return;
    int modeloLinha=tblEvidencias.convertRowIndexToModel(linha);
    String caminho=String.valueOf(modelo.getValueAt(modeloLinha,5)); if(caminho.isBlank())return;
    try { if(java.awt.Desktop.isDesktopSupported()) java.awt.Desktop.getDesktop().open(java.nio.file.Path.of(caminho).toFile()); }
    catch(java.io.IOException ex) { JOptionPane.showMessageDialog(this,"Não foi possível abrir o anexo: "+ex.getMessage(),"Anexo",JOptionPane.ERROR_MESSAGE); }
}
private boolean existe(String etapa,String tipo) {
    for(int i=0;i<modelo.getRowCount();i++)
        if(modelo.getValueAt(i,0).equals(etapa)&&modelo.getValueAt(i,1).equals(tipo))return true;
    return false;
}
private void atualizar() {
    JLabel[] faixa={lblEtapa1,lblEtapa2,lblEtapa3,lblEtapa4,lblEtapa5};
    modeloPend.clear(); int regras=0,cumpridas=0;
    for(int i=0;i<ETAPAS.length;i++) {
        String exigido=TIPO_OBRIGATORIO[i]; String status;
        if(exigido==null) status="Sem regra";
        else {
            regras++;
            if(existe(ETAPAS[i],exigido)){cumpridas++;status="Completo";}
            else {status="Pendente";modeloPend.addElement(ETAPAS[i]+": falta "+exigido.toLowerCase());}
        }
        faixa[i].setText("<html><center><b>"+(i+1)+". "+ETAPAS[i]+"</b><br>"+status+"</center></html>");
    }
    int pct=regras==0?100:cumpridas*100/regras;
    barCompletude.setValue(pct);
    lblCompletude.setText("Completude: "+cumpridas+" de "+regras+" regras ("+pct+"%)");
    lblPendTitulo.setText("Pendências ("+modeloPend.size()+")");
    Chamado chamado=AppService.porNumero(numero);
    boolean concluido=chamado!=null && "Concluído".equals(chamado.status());
    boolean pronto=modeloPend.isEmpty(); btnEncerrar.setEnabled(pronto && !concluido);
    lblBloqueio.setText(concluido?"Chamado concluído":(pronto?"Pronto para encerrar":"Bloqueado: "+modeloPend.size()+" pendência(s)"));
}
private void filtrar() {
    if (cmbFiltro.getSelectedIndex() <= 0) {
        sorter.setRowFilter(null); // "Todas as etapas"
    } else {
        String etapa = cmbFiltro.getSelectedItem().toString();
        if("Validação".equals(etapa))etapa="Validação do usuário";
        sorter.setRowFilter(RowFilter.regexFilter("^" + Pattern.quote(etapa) + "$", 0));
    }
}

private void adicionarEvidencia() {
    TelaEvidencia dlg=new TelaEvidencia(this,true);
    String sugerida=cmbFiltro.getSelectedIndex()>0?cmbFiltro.getSelectedItem().toString():"Identificação";
    if("Validação".equals(sugerida))sugerida="Validação do usuário";
    dlg.preparar(numero,sugerida); dlg.setVisible(true);
    if(dlg.isSalvo()) try {
        Chamado chamado=AppService.porNumero(numero);
        AppService.adicionarEvidencia(chamado.id(),dlg.getEtapa(),dlg.getTipo(),dlg.getTexto(),dlg.getAnexo()==null?null:dlg.getAnexo().toPath(),Sessao.usuario().id());
        carregarEvidencias(); atualizar();
    } catch(RuntimeException ex) { JOptionPane.showMessageDialog(this,ex.getMessage(),"Erro",JOptionPane.ERROR_MESSAGE); }
}
private void encerrar() {
    int r=JOptionPane.showConfirmDialog(this,"Concluir o chamado "+numero+"?","Confirmação",JOptionPane.YES_NO_OPTION);
    if(r==JOptionPane.YES_OPTION) try {
        Chamado chamado=AppService.porNumero(numero); AppService.concluir(chamado.id());
        JOptionPane.showMessageDialog(this,"Chamado "+numero+" concluído."); dispose(); new TelaLista().setVisible(true);
    } catch(RuntimeException ex) { JOptionPane.showMessageDialog(this,ex.getMessage(),"Não foi possível concluir",JOptionPane.WARNING_MESSAGE); }
}private void voltar() {
    dispose();
    new TelaLista().setVisible(true);
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnVoltar = new javax.swing.JButton();
        lblTitulo = new javax.swing.JLabel();
        lblInfo = new javax.swing.JLabel();
        btnEncerrar = new javax.swing.JButton();
        lblBloqueio = new javax.swing.JLabel();
        lblEvidencias = new javax.swing.JLabel();
        cmbFiltro = new javax.swing.JComboBox<>();
        btnAdicionar = new javax.swing.JButton();
        pnlPendencias = new javax.swing.JPanel();
        lblPendTitulo = new javax.swing.JLabel();
        scrollPend = new javax.swing.JScrollPane();
        lstPendencias = new javax.swing.JList<>();
        lblCompletude = new javax.swing.JLabel();
        barCompletude = new javax.swing.JProgressBar();
        lblRegras = new javax.swing.JLabel();
        scrollEvidencias = new javax.swing.JScrollPane();
        tblEvidencias = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        lblEtapa1 = new javax.swing.JLabel();
        lblEtapa2 = new javax.swing.JLabel();
        lblEtapa3 = new javax.swing.JLabel();
        lblEtapa4 = new javax.swing.JLabel();
        lblEtapa5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1024, 720));
        setResizable(false);
        getContentPane().setLayout(null);

        btnVoltar.setText("<-- Voltar");
        btnVoltar.setPreferredSize(new java.awt.Dimension(150, 32));
        getContentPane().add(btnVoltar);
        btnVoltar.setBounds(32, 16, 150, 32);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setText("Título");
        lblTitulo.setPreferredSize(new java.awt.Dimension(720, 30));
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(32, 60, 720, 30);

        lblInfo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblInfo.setText("Info");
        getContentPane().add(lblInfo);
        lblInfo.setBounds(32, 94, 37, 18);

        btnEncerrar.setBackground(new java.awt.Color(31, 31, 31));
        btnEncerrar.setForeground(new java.awt.Color(255, 255, 255));
        btnEncerrar.setText("Encerrar Chamado");
        btnEncerrar.setPreferredSize(new java.awt.Dimension(170, 40));
        getContentPane().add(btnEncerrar);
        btnEncerrar.setBounds(822, 56, 170, 40);

        lblBloqueio.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBloqueio.setText("Bloqueado");
        lblBloqueio.setPreferredSize(new java.awt.Dimension(170, 20));
        getContentPane().add(lblBloqueio);
        lblBloqueio.setBounds(822, 100, 165, 20);

        lblEvidencias.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblEvidencias.setText("Evidências");
        lblEvidencias.setPreferredSize(new java.awt.Dimension(400, 24));
        getContentPane().add(lblEvidencias);
        lblEvidencias.setBounds(32, 224, 147, 24);

        cmbFiltro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todas as Etapas", "Identificação", "Análise", "Correção", "Teste", "Validação" }));
        cmbFiltro.setPreferredSize(new java.awt.Dimension(220, 32));
        getContentPane().add(cmbFiltro);
        cmbFiltro.setBounds(32, 252, 220, 32);

        btnAdicionar.setText("+ Adicionar Evidência");
        btnAdicionar.setPreferredSize(new java.awt.Dimension(190, 32));
        getContentPane().add(btnAdicionar);
        btnAdicionar.setBounds(482, 252, 190, 32);

        pnlPendencias.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        pnlPendencias.setPreferredSize(new java.awt.Dimension(292, 398));
        pnlPendencias.setLayout(null);

        lblPendTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblPendTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPendTitulo.setText("Pendências");
        lblPendTitulo.setPreferredSize(new java.awt.Dimension(260, 24));
        pnlPendencias.add(lblPendTitulo);
        lblPendTitulo.setBounds(16, 16, 260, 24);

        scrollPend.setPreferredSize(new java.awt.Dimension(260, 200));
        scrollPend.setRequestFocusEnabled(false);

        lstPendencias.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        scrollPend.setViewportView(lstPendencias);

        pnlPendencias.add(scrollPend);
        scrollPend.setBounds(16, 48, 260, 200);

        lblCompletude.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCompletude.setText("Completude");
        lblCompletude.setPreferredSize(new java.awt.Dimension(260, 20));
        pnlPendencias.add(lblCompletude);
        lblCompletude.setBounds(16, 268, 260, 20);

        barCompletude.setPreferredSize(new java.awt.Dimension(260, 14));
        barCompletude.setStringPainted(true);
        pnlPendencias.add(barCompletude);
        barCompletude.setBounds(16, 296, 260, 14);

        lblRegras.setText("<html>Regras: Identificação exige descrição; Teste exige resultado de teste; Validação exige aprovação.</html>");
        lblRegras.setPreferredSize(new java.awt.Dimension(260, 20));
        pnlPendencias.add(lblRegras);
        lblRegras.setBounds(16, 332, 260, 53);

        getContentPane().add(pnlPendencias);
        pnlPendencias.setBounds(700, 224, 292, 398);

        tblEvidencias.setModel(new javax.swing.table.DefaultTableModel(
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
        scrollEvidencias.setViewportView(tblEvidencias);

        getContentPane().add(scrollEvidencias);
        scrollEvidencias.setBounds(32, 292, 640, 330);

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        jPanel2.setLayout(null);

        lblEtapa1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEtapa1.setText("Etapa 1");
        jPanel2.add(lblEtapa1);
        lblEtapa1.setBounds(8, 8, 180, 48);

        lblEtapa2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEtapa2.setText("Etapa 2");
        jPanel2.add(lblEtapa2);
        lblEtapa2.setBounds(198, 8, 180, 48);

        lblEtapa3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEtapa3.setText("Etapa 3");
        jPanel2.add(lblEtapa3);
        lblEtapa3.setBounds(388, 8, 180, 48);

        lblEtapa4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEtapa4.setText("Etapa 4");
        jPanel2.add(lblEtapa4);
        lblEtapa4.setBounds(578, 8, 180, 48);

        lblEtapa5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEtapa5.setText("Etapa 5");
        jPanel2.add(lblEtapa5);
        lblEtapa5.setBounds(768, 10, 180, 48);

        getContentPane().add(jPanel2);
        jPanel2.setBounds(32, 140, 960, 64);

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JProgressBar barCompletude;
    private javax.swing.JButton btnAdicionar;
    private javax.swing.JButton btnEncerrar;
    private javax.swing.JButton btnVoltar;
    private javax.swing.JComboBox<String> cmbFiltro;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lblBloqueio;
    private javax.swing.JLabel lblCompletude;
    private javax.swing.JLabel lblEtapa1;
    private javax.swing.JLabel lblEtapa2;
    private javax.swing.JLabel lblEtapa3;
    private javax.swing.JLabel lblEtapa4;
    private javax.swing.JLabel lblEtapa5;
    private javax.swing.JLabel lblEvidencias;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblPendTitulo;
    private javax.swing.JLabel lblRegras;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JList<String> lstPendencias;
    private javax.swing.JPanel pnlPendencias;
    private javax.swing.JScrollPane scrollEvidencias;
    private javax.swing.JScrollPane scrollPend;
    private javax.swing.JTable tblEvidencias;
    // End of variables declaration//GEN-END:variables
}











