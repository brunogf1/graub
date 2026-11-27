package com.uniftec.graub;
import app.Database;
import view.TelaLogin;
public class Main {
 public static void main(String[] args) {
  Database.inicializar();
  java.awt.EventQueue.invokeLater(() -> new TelaLogin().setVisible(true));
 }
}
