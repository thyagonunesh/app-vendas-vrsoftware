package com.vrsoftware.vendas;

import com.vrsoftware.vendas.entity.Pedido;
import com.vrsoftware.vendas.service.PedidoService;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class MainApp extends JFrame {

    private JFrame frame;
    private JTextField produtoField;
    private JTextField quantidadeField;
    private JTextArea statusArea;
    private final List<Pedido> pedidos = new ArrayList<>();
    private final PedidoService pedidoService = new PedidoService();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().initialize());
    }

    private void initialize() {
        frame = new JFrame("Pedido App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        produtoField = new JTextField();
        quantidadeField = new JTextField();
        JButton enviarButton = new JButton("Enviar Pedido");

        inputPanel.add(new JLabel("Produto:"));
        inputPanel.add(produtoField);
        inputPanel.add(new JLabel("Quantidade:"));
        inputPanel.add(quantidadeField);
        inputPanel.add(new JLabel());
        inputPanel.add(enviarButton);

        statusArea = new JTextArea();
        statusArea.setEditable(false);

        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(statusArea), BorderLayout.CENTER);

        enviarButton.addActionListener(this::enviarPedido);

        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
    }

    private void enviarPedido(ActionEvent e) {
        String produto = produtoField.getText().trim();
        String qtdText = quantidadeField.getText().trim();

        if (produto.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Informe o produto", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int quantidade;
        try {
            quantidade = Integer.parseInt(qtdText);
            if (quantidade <= 0) throw new NumberFormatException("<=0");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Quantidade inválida", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pedido pedido = new Pedido(produto, quantidade);
        pedidos.add(pedido);
        statusArea.append("Enviando pedido " + pedido.getId() + "...\n");

        // Executa envio em background para não travar a UI
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    pedidoService.enviarPedido(pedido);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    statusArea.append("Pedido " + pedido.getId() + " enviado com sucesso.\n");
                    produtoField.setText("");
                    quantidadeField.setText("");
                } catch (Exception ex) {
                    statusArea.append("Falha ao enviar pedido: " + ex.getMessage() + "\n");
                }
            }
        }.execute();
    }

}