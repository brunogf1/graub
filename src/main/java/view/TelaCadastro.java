package view;

import app.Chamado;
import app.AppService;

import javax.swing.JOptionPane;

public class TelaCadastro extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCadastro.class.getName());

    private boolean salvo = false;
    private Long chamadoId;
    private String numero, titulo, analista, descricao;
    
    public TelaCadastro(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        cmbAnalista.setModel(new javax.swing.DefaultComboBoxModel<>(AppService.responsaveis().toArray(String[]::new)));
        setLocationRelativeTo(parent);
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
    }

    public void prepararEdicao(Chamado chamado) {
        chamadoId = chamado.id();
        txtNumero.setText(chamado.numero());
        txtNumero.setEditable(false);
        txtTitulo.setText(chamado.titulo());
        descricao=chamado.descricao();
        cmbAnalista.setSelectedItem(chamado.responsavel());
        setTitle("Editar Chamado");
        lblTitulo.setText("Editar Chamado");
    }
    public Long getChamadoId() { return chamadoId; }
    public boolean isSalvo() {return salvo;}
    public String getNumero() {return numero;}
    public String getTitulo() {return titulo;}
    public String getDescricao() {return descricao;}
    public String getAnalista() {return analista;}
    
    private void salvar(){
        String n = txtNumero.getText().trim();
        String t = txtTitulo.getText().trim();
        
        if (n.isEmpty() || t.isEmpty()){
            JOptionPane.showMessageDialog(this, "Informe o número e o título.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!n.matches("\\d+")){
            JOptionPane.showMessageDialog(this, "O número do chamado deve conter apenas dígitos", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        javax.swing.JTextArea campoDescricao=new javax.swing.JTextArea(6,34);
        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);
        campoDescricao.setText(descricao==null?"":descricao);
        int confirmacao=JOptionPane.showConfirmDialog(this,
                new Object[]{"Descrição do chamado:",new javax.swing.JScrollPane(campoDescricao)},
                "Descrição",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(confirmacao!=JOptionPane.OK_OPTION)return;
        if(campoDescricao.getText().isBlank()){
            JOptionPane.showMessageDialog(this,"Informe a descrição do chamado.","Atenção",JOptionPane.WARNING_MESSAGE);
            return;
        }
        numero = n;
        titulo = t;
        descricao = campoDescricao.getText().trim();
        analista = cmbAnalista.getSelectedItem().toString();
        salvo = true;
        dispose();
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblNumero = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        lblTituloCampo = new javax.swing.JLabel();
        txtTitulo = new javax.swing.JTextField();
        lblAnalista = new javax.swing.JLabel();
        cmbAnalista = new javax.swing.JComboBox<>();
        btnCancelar = new javax.swing.JButton();
        btnSalvar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Novo Chamado");
        setPreferredSize(new java.awt.Dimension(520, 480));
        setResizable(false);
        getContentPane().setLayout(null);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setText("Novo Chamado");
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(32, 24, 456, 30);

        lblNumero.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNumero.setText("Número do chamado");
        getContentPane().add(lblNumero);
        lblNumero.setBounds(32, 72, 456, 20);
        getContentPane().add(txtNumero);
        txtNumero.setBounds(32, 96, 456, 36);

        lblTituloCampo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTituloCampo.setText("Título");
        getContentPane().add(lblTituloCampo);
        lblTituloCampo.setBounds(32, 148, 456, 20);
        getContentPane().add(txtTitulo);
        txtTitulo.setBounds(32, 172, 456, 36);

        lblAnalista.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblAnalista.setText("Analista Responsável");
        getContentPane().add(lblAnalista);
        lblAnalista.setBounds(32, 224, 456, 20);

        getContentPane().add(cmbAnalista);
        cmbAnalista.setBounds(32, 248, 456, 36);

        btnCancelar.setText("Cancelar");
        getContentPane().add(btnCancelar);
        btnCancelar.setBounds(218, 308, 110, 40);

        btnSalvar.setBackground(new java.awt.Color(0, 0, 0));
        btnSalvar.setForeground(new java.awt.Color(255, 255, 255));
        btnSalvar.setText("Salvar Chamado");
        btnSalvar.setOpaque(true);
        getContentPane().add(btnSalvar);
        btnSalvar.setBounds(338, 308, 150, 40);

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

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                TelaCadastro dialog = new TelaCadastro(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnSalvar;
    private javax.swing.JComboBox<String> cmbAnalista;
    private javax.swing.JLabel lblAnalista;
    private javax.swing.JLabel lblNumero;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTituloCampo;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtTitulo;
    // End of variables declaration//GEN-END:variables
}







