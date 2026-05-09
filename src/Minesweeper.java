import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class Minesweeper extends JFrame {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 500;
    private static final int GRID_SIZE = 10;
    private static final int MINES_COUNT = 15;

    private JButton[][] buttons;
    private boolean[][] mines;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private int minesLeft;
    private boolean gameOver;
    private int revealedCount;

    public Minesweeper() {
        setTitle("扫雷游戏 - wz");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initializeGame();
        createUI();
    }

    private void initializeGame() {
        buttons = new JButton[GRID_SIZE][GRID_SIZE];
        mines = new boolean[GRID_SIZE][GRID_SIZE];
        revealed = new boolean[GRID_SIZE][GRID_SIZE];
        flagged = new boolean[GRID_SIZE][GRID_SIZE];
        minesLeft = MINES_COUNT;
        gameOver = false;
        revealedCount = 0;

        // 放置地雷
        placeMines();

        // 计算每个格子周围的地雷数
        calculateNumbers();
    }

    private void placeMines() {
        Random random = new Random();
        int minesPlaced = 0;

        while (minesPlaced < MINES_COUNT) {
            int x = random.nextInt(GRID_SIZE);
            int y = random.nextInt(GRID_SIZE);

            if (!mines[x][y]) {
                mines[x][y] = true;
                minesPlaced++;
            }
        }
    }

    private void calculateNumbers() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (!mines[i][j]) {
                    int count = 0;
                    for (int di = -1; di <= 1; di++) {
                        for (int dj = -1; dj <= 1; dj++) {
                            int ni = i + di;
                            int nj = j + dj;
                            if (ni >= 0 && ni < GRID_SIZE && nj >= 0 && nj < GRID_SIZE && mines[ni][nj]) {
                                count++;
                            }
                        }
                    }
                    if (count > 0) {
                        buttons[i][j] = new JButton(String.valueOf(count));
                    }
                }
            }
        }
    }

    private void createUI() {
        // 顶部面板 - 显示剩余地雷数和重置按钮
        JPanel topPanel = new JPanel(new BorderLayout());
        minesLabel = new JLabel("剩余地雷: " + minesLeft);
        minesLabel.setFont(new Font("Arial", Font.BOLD, 16));
        resetButton = new JButton("重新开始");
        resetButton.addActionListener(e -> resetGame());

        topPanel.add(minesLabel, BorderLayout.WEST);
        topPanel.add(resetButton, BorderLayout.CENTER);

        // 游戏面板
        JPanel gamePanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE, 2, 2));
        gamePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(35, 35));
                button.setFont(new Font("Arial", Font.BOLD, 14));
                button.setBackground(Color.LIGHT_GRAY);
                button.addActionListener(new ButtonListener(i, j));
                button.addMouseListener(new RightClickListener(i, j));

                buttons[i][j] = button;
                gamePanel.add(button);
            }
        }

        // 添加面板到窗口
        add(topPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
    }

    private class ButtonListener implements ActionListener {
        private final int row;
        private final int col;

        public ButtonListener(int row, int col) {
            this.row = row;
            this.col = col;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (gameOver || revealed[row][col] || flagged[row][col]) {
                return;
            }

            revealCell(row, col);
        }
    }

    private class RightClickListener extends MouseAdapter {
        private final int row;
        private final int col;

        public RightClickListener(int row, int col) {
            this.row = row;
            this.col = col;
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            if (gameOver || revealed[row][col]) {
                return;
            }

            if (SwingUtilities.isRightMouseButton(e)) {
                toggleFlag(row, col);
            }
        }
    }

    private void revealCell(int row, int col) {
        if (revealed[row][col] || flagged[row][col]) {
            return;
        }

        revealed[row][col] = true;
        revealedCount++;

        if (mines[row][col]) {
            // 踩到地雷，游戏结束
            gameOver = true;
            revealAllMines();
            JOptionPane.showMessageDialog(this, "游戏结束！你踩到地雷了！");
        } else {
            // 显示格子
            if (buttons[row][col] != null) {
                buttons[row][col].setBackground(Color.WHITE);
                buttons[row][col].setOpaque(true);
            } else {
                // 空格子，自动展开周围的格子
                buttons[row][col] = new JButton();
                buttons[row][col].setBackground(Color.WHITE);
                buttons[row][col].setOpaque(true);
                expandEmptyArea(row, col);
            }

            // 检查是否获胜
            if (revealedCount == GRID_SIZE * GRID_SIZE - MINES_COUNT) {
                gameOver = true;
                JOptionPane.showMessageDialog(this, "恭喜你赢了！");
            }
        }
    }

    private void expandEmptyArea(int row, int col) {
        for (int di = -1; di <= 1; di++) {
            for (int dj = -1; dj <= 1; dj++) {
                int ni = row + di;
                int nj = col + dj;
                if (ni >= 0 && ni < GRID_SIZE && nj >= 0 && nj < GRID_SIZE && !revealed[ni][nj] && !flagged[ni][nj]) {
                    if (!mines[ni][nj]) {
                        revealCell(ni, nj);
                    }
                }
            }
        }
    }

    private void toggleFlag(int row, int col) {
        if (flagged[row][col]) {
            flagged[row][col] = false;
            buttons[row][col].setText("");
            minesLeft++;
        } else {
            flagged[row][col] = true;
            buttons[row][col].setText("🚩");
            minesLeft--;
        }

        minesLabel.setText("剩余地雷: " + minesLeft);
    }

    private void revealAllMines() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (mines[i][j]) {
                    buttons[i][j].setText("💣");
                    buttons[i][j].setBackground(Color.RED);
                }
            }
        }
    }

    private void resetGame() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                buttons[i][j].setText("");
                buttons[i][j].setBackground(Color.LIGHT_GRAY);
                revealed[i][j] = false;
                flagged[i][j] = false;
            }
        }

        minesLeft = MINES_COUNT;
        minesLabel.setText("剩余地雷: " + minesLeft);
        gameOver = false;
        revealedCount = 0;

        // 重新放置地雷
        placeMines();
        calculateNumbers();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Minesweeper game = new Minesweeper();
            game.setVisible(true);
        });
    }

    // 成员变量
    private JLabel minesLabel;
    private JButton resetButton;
}