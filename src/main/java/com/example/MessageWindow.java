package com.example;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;

public class MessageWindow {

    private static void createAndShowGui() {
        JFrame frame = new JFrame("Demo App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        frame.setLocationRelativeTo(null); // center on screen

        JLabel label = new JLabel(App.greet("World"), SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 20));

        JButton button = new JButton("Click me");
        button.addActionListener(e ->
            JOptionPane.showMessageDialog(frame, "You clicked the button!"));

        JPanel bottom = new JPanel();
        bottom.add(button);

        frame.add(label, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // Swing UI must be created on the Event Dispatch Thread
        SwingUtilities.invokeLater(MessageWindow::createAndShowGui);
    }
}