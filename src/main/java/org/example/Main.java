package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main extends JFrame {
    private static final int EASY_SIZE = 3;
    private static final int MEDIUM_SIZE = 4;
    private static final int HARD_SIZE = 5;

    // UI组件
    private JButton easyButton;
    private JButton mediumButton;
    private JButton hardButton;
    private JLabel timerLabel;
    private JPanel gamePanel;
    private JButton newGameButton;
    private JButton startGameButton;

    // 游戏状态
    private int gridSize = EASY_SIZE;
    private List<Integer> numbers;
    private boolean gameStarted = false;
    private boolean gameFailed = false;
    private int nextNumberToClick = 1;
    private Timer timer;
    private long startTime;
    private long elapsedTime;

    public Main() {
        initializeComponents();
        setupLayout();
        setupEventListeners();
        resetGame();
        setTitle("注意力训练游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(500, 650);
        setLocationRelativeTo(null);
    }

    private void initializeComponents() {
        easyButton = new JButton("简单");
        mediumButton = new JButton("普通");
        hardButton = new JButton("困难");

        timerLabel = new JLabel("00:00:00");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timerLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        gamePanel = new JPanel();
        gamePanel.setPreferredSize(new Dimension(400, 400));
        gamePanel.setMinimumSize(new Dimension(400, 400));
        gamePanel.setBorder(BorderFactory.createTitledBorder("游戏区域"));

        newGameButton = new JButton("新游戏");
        startGameButton = new JButton("开始游戏");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // 顶部按钮面板
        JPanel topButtonPanel = new JPanel(new FlowLayout());
        topButtonPanel.add(easyButton);
        topButtonPanel.add(mediumButton);
        topButtonPanel.add(hardButton);
        topButtonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // 时间显示面板
        JPanel timerPanel = new JPanel(new FlowLayout());
        timerPanel.add(timerLabel);

        // 底部按钮面板
        JPanel bottomButtonPanel = new JPanel(new FlowLayout());
        bottomButtonPanel.add(newGameButton);
        bottomButtonPanel.add(startGameButton);
        bottomButtonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // 中间主面板
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(timerPanel);
        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(gamePanel);
        centerPanel.add(Box.createVerticalGlue());

        add(topButtonPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomButtonPanel, BorderLayout.SOUTH);
    }

    private void setupEventListeners() {
        easyButton.addActionListener(e -> setDifficulty(EASY_SIZE));
        mediumButton.addActionListener(e -> setDifficulty(MEDIUM_SIZE));
        hardButton.addActionListener(e -> setDifficulty(HARD_SIZE));

        newGameButton.addActionListener(e -> resetGame());
        startGameButton.addActionListener(e -> startGame());
    }

    private void setDifficulty(int size) {
        gridSize = size;
        resetGame();
    }

    private void resetGame() {
        // 重置游戏状态
        gameStarted = false;
        gameFailed = false;
        nextNumberToClick = 1;
        elapsedTime = 0;
        updateTimerLabel();

        // 停止计时器
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }

        // 生成随机数字序列
        generateNumbers();

        // 更新游戏面板
        updateGamePanel();

        // 强制刷新界面
        revalidate();
        repaint();
    }

    private void generateNumbers() {
        int totalNumbers = gridSize * gridSize;
        numbers = new ArrayList<>();

        for (int i = 1; i <= totalNumbers; i++) {
            numbers.add(i);
        }

        Collections.shuffle(numbers);
    }

    private void updateGamePanel() {
        gamePanel.removeAll();
        gamePanel.setLayout(new GridLayout(gridSize, gridSize, 5, 5)); // 添加网格间距

        int totalNumbers = gridSize * gridSize;
        for (int i = 0; i < totalNumbers; i++) {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(80, 80));
            button.setMinimumSize(new Dimension(80, 80));
            button.setMaximumSize(new Dimension(80, 80));
            button.setFont(new Font("Arial", Font.BOLD, gridSize == EASY_SIZE ? 24 : (gridSize == MEDIUM_SIZE ? 18 : 14)));
            button.setMargin(new Insets(5, 5, 5, 5));

            if (gameStarted && !gameFailed) {
                // 游戏开始但未失败，隐藏数字
                button.setText("");
            } else {
                // 显示数字
                button.setText(String.valueOf(numbers.get(i)));
            }

            final int number = numbers.get(i);
            button.addActionListener(e -> handleButtonClick(number, button));
            button.setFocusPainted(false);

            gamePanel.add(button);
        }

        gamePanel.revalidate();
        gamePanel.repaint();
    }

    private void handleButtonClick(int number, JButton button) {
        if (!gameStarted || gameFailed) {
            return;
        }

        if (number == nextNumberToClick) {
            // 点击正确
            button.setText(String.valueOf(number));
            nextNumberToClick++;

            int totalNumbers = gridSize * gridSize;
            if (nextNumberToClick > totalNumbers) {
                // 完成游戏
                timer.stop();
                JOptionPane.showMessageDialog(this, "挑战成功！", "恭喜", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            // 点击错误
            gameFailed = true;
            timer.stop();
            showAllNumbers();
            JOptionPane.showMessageDialog(this, "挑战失败！", "游戏结束", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAllNumbers() {
        Component[] components = gamePanel.getComponents();
        for (int i = 0; i < components.length; i++) {
            if (components[i] instanceof JButton) {
                JButton button = (JButton) components[i];
                button.setText(String.valueOf(numbers.get(i)));
            }
        }
    }

    private void startGame() {
        gameStarted = true;
        gameFailed = false;
        nextNumberToClick = 1;
        startTime = System.currentTimeMillis();

        updateGamePanel();

        // 启动计时器
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }

        timer = new Timer(10, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateTimer();
            }
        });
        timer.start();
    }

    private void updateTimer() {
        elapsedTime = System.currentTimeMillis() - startTime;
        updateTimerLabel();
    }

    private void updateTimerLabel() {
        long minutes = (elapsedTime / 1000) / 60;
        long seconds = (elapsedTime / 1000) % 60;
        long milliseconds = (elapsedTime % 1000) / 10;

        String timeString = String.format("%02d:%02d:%02d", minutes, seconds, milliseconds);
        timerLabel.setText(timeString);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new Main().setVisible(true);
        });
    }
}
