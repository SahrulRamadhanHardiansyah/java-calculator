import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class Calculator {
    int boardWidth = 360, boardHeight = 540;

    Color customLightGray = new Color(212, 212, 210);
    Color customDarkGray = new Color(80, 80, 80);
    Color customBlack = new Color(28, 28, 28);
    Color customOrange = new Color(255, 149, 0);

    String[] buttonValues = {
        "AC", "+/-", "%", "÷",
        "7", "8", "9", "×",
        "4", "5", "6", "-",
        "1", "2", "3", "+",
        "0", ".", "√", "="
    };

    String[] rightSymbols = { "÷", "×", "-", "+", "=" };
    String[] topSymbols = { "AC", "+/-", "%" };

    JFrame frame = new JFrame("Calculator");
    JLabel displayLabel = new JLabel();
    JPanel displayPanel = new JPanel();
    JPanel buttonsPanel = new JPanel();

    String A = "0";           // angka pertama
    String operator = null;
    String B = "0";           // angka kedua
    
    Calculator() {
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        displayLabel.setBackground(customBlack);
        displayLabel.setForeground(Color.white);
        displayLabel.setFont(new Font("Arial", Font.PLAIN, 80)); 
        displayLabel.setHorizontalAlignment(JLabel.RIGHT);
        displayLabel.setOpaque(true);
        displayLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); 


        displayPanel.setLayout(new BorderLayout());
        displayPanel.add(displayLabel);
        // Beri tinggi preferensi untuk panel display
        displayPanel.setPreferredSize(new Dimension(boardWidth, (int)(boardHeight * 0.25))); 

        frame.add(displayPanel, BorderLayout.NORTH);

        buttonsPanel.setLayout(new GridLayout(5, 4));
        buttonsPanel.setBackground(customBlack);
        frame.add(buttonsPanel);

        for (int i = 0; i < buttonValues.length; i++) {
            JButton button = new JButton();
            String buttonValue = buttonValues[i];
            button.setFont(new Font("Arial", Font.PLAIN, 30));
            button.setText(buttonValue);
            button.setFocusable(false);
            button.setBorder(new LineBorder(customBlack));

            if (Arrays.asList(topSymbols).contains(buttonValue)) {
                button.setBackground(customLightGray);
                button.setForeground(customBlack);
            } else if (Arrays.asList(rightSymbols).contains(buttonValue)) {
                button.setBackground(customOrange);
                button.setForeground(Color.white);
            } else {
                button.setBackground(customDarkGray);
                button.setForeground(Color.white);
            }

            buttonsPanel.add(button);
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JButton button = (JButton) e.getSource();
                    String buttonValue = button.getText();
                    String currentText = displayLabel.getText();

                    if (Arrays.asList(rightSymbols).contains(buttonValue)) {
                        if (buttonValue.equals("=")) {
                            if (A != null && operator != null) {
                                B = currentText;
                                double numA = Double.parseDouble(A);
                                double numB = Double.parseDouble(B);
                                double result = 0;
                                
                                switch (operator) {
                                    case "+": result = numA + numB; break;
                                    case "-": result = numA - numB; break;
                                    case "×": result = numA * numB; break;
                                    case "÷": result = numA / numB; break;
                                }
                                updateDisplayText(removeZeroDecimal(result));
                                A = removeZeroDecimal(result); // Simpan hasil untuk operasi berantai
                                operator = null;
                            }
                        } else if ("+-×÷".contains(buttonValue)) {
                            if (operator == null) {
                                A = currentText;
                                operator = buttonValue;
                                updateDisplayText("0");
                                B = "0";
                            }
                        }
                    } else if (buttonValue.equals("√")) {
                        double value = Double.parseDouble(currentText);
                        value = Math.sqrt(value);
                        updateDisplayText(removeZeroDecimal(value));
                    } else if (Arrays.asList(topSymbols).contains(buttonValue)) {
                        if (buttonValue.equals("AC")) {
                            clearAll();
                            updateDisplayText("0");
                        } else if (buttonValue.equals("+/-")) {
                            if (!currentText.equals("0")) {
                                double value = Double.parseDouble(currentText);
                                value *= -1;
                                updateDisplayText(removeZeroDecimal(value));
                            }
                        } else if (buttonValue.equals("%")) {
                            double value = Double.parseDouble(currentText);
                            value /= 100;
                            updateDisplayText(removeZeroDecimal(value));
                        }
                    } else { // Angka atau titik
                        if (buttonValue.equals(".")) {
                            if (!currentText.contains(".")) {
                                updateDisplayText(currentText + ".");
                            }
                        } else { // Angka 0-9
                            if (currentText.equals("0")) {
                                updateDisplayText(buttonValue);
                            } else {
                                updateDisplayText(currentText + buttonValue);
                            }
                        }
                    }
                }
            });
        }
        
        frame.setVisible(true); // Pindahkan ke akhir agar semua komponen ter-render
        updateDisplayText("0");
    }

    void clearAll() {
        A = "0";
        operator = null;
        B = "0";
    }

    String removeZeroDecimal(double value) {
        if (value % 1 == 0) {
            return Integer.toString((int) value);
        }
        return Double.toString(value);
    }

    void updateDisplayText(String text) {
        // Ambil lebar panel display sebagai batas maksimal, beri sedikit padding
        int labelWidth = displayPanel.getWidth() - 20; 

        if (labelWidth <= 0) labelWidth = boardWidth - 20; // fallback jika getWidth() == 0
        
        // Ukuran font awal dan minimal
        int maxFontSize = 80;
        int minFontSize = 20;
        int currentSize = maxFontSize;

        Font newFont = new Font("Arial", Font.PLAIN, currentSize);
        FontMetrics fm = displayLabel.getFontMetrics(newFont);

        // Kecilkan font jika teks lebih lebar dari label
        while (fm.stringWidth(text) > labelWidth && currentSize > minFontSize) {
            currentSize -= 2; // Kurangi ukuran font
            newFont = new Font("Arial", Font.PLAIN, currentSize);
            fm = displayLabel.getFontMetrics(newFont);
        }

        displayLabel.setFont(newFont);
        displayLabel.setText(text);
    }

}