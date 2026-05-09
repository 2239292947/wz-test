import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class TankBattle extends JFrame {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int TANK_SIZE = 30;
    private static final int BULLET_SIZE = 5;
    private static final int BULLET_SPEED = 5;
    private static final int ENEMY_SPEED = 2;
    private static final int INITIAL_ENEMIES = 5;

    private GamePanel gamePanel;
    private javax.swing.Timer gameTimer;
    private javax.swing.Timer enemySpawnTimer;
    private int score = 0;
    private boolean gameOver = false;
    private JLabel scoreLabel;

    public TankBattle() {
        setTitle("Tank Battle - wz");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel topPanel = new JPanel(new BorderLayout());
        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(scoreLabel, BorderLayout.CENTER);

        JButton restartButton = new JButton("Restart");
        restartButton.addActionListener(e -> restartGame());
        topPanel.add(restartButton, BorderLayout.EAST);

        gamePanel = new GamePanel();
        add(topPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                gamePanel.handleKeyPress(e);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                gamePanel.handleKeyRelease(e);
            }
        });

        startGame();
    }

    private void startGame() {
        gameTimer = new javax.swing.Timer(20, e -> {
            if (!gameOver) {
                gamePanel.update();
                gamePanel.repaint();
                scoreLabel.setText("Score: " + score);
            }
        });
        gameTimer.start();

        enemySpawnTimer = new javax.swing.Timer(3000, e -> {
            if (!gameOver && gamePanel.enemies.size() < 10) {
                gamePanel.spawnEnemy();
            }
        });
        enemySpawnTimer.start();
    }

    private void restartGame() {
        score = 0;
        gameOver = false;
        gamePanel.reset();
        scoreLabel.setText("Score: 0");
    }

    private class GamePanel extends JPanel {
        private PlayerTank player;
        private List<EnemyTank> enemies = new ArrayList<>();
        private List<Bullet> bullets = new ArrayList<>();
        private Set<Integer> pressedKeys = new HashSet<>();

        public GamePanel() {
            setBackground(Color.BLACK);
            setPreferredSize(new Dimension(WIDTH, HEIGHT));

            player = new PlayerTank(WIDTH / 2, HEIGHT - TANK_SIZE * 2);

            for (int i = 0; i < INITIAL_ENEMIES; i++) {
                spawnEnemy();
            }
        }

        public void spawnEnemy() {
            int x = (int)(Math.random() * (WIDTH - TANK_SIZE));
            enemies.add(new EnemyTank(x, 0));
        }

        public void handleKeyPress(KeyEvent e) {
            pressedKeys.add(e.getKeyCode());
        }

        public void handleKeyRelease(KeyEvent e) {
            pressedKeys.remove(e.getKeyCode());
        }

        public void update() {
            player.update(pressedKeys);

            for (int i = enemies.size() - 1; i >= 0; i--) {
                EnemyTank enemy = enemies.get(i);
                enemy.update();

                if (Math.random() < 0.02) {
                    bullets.add(new Bullet(enemy.x + TANK_SIZE/2, enemy.y + TANK_SIZE, 1, Color.RED));
                }

                if (enemy.y > HEIGHT) {
                    enemies.remove(i);
                }
            }

            for (int i = bullets.size() - 1; i >= 0; i--) {
                Bullet bullet = bullets.get(i);
                bullet.update();

                if (bullet.y < 0 || bullet.y > HEIGHT || bullet.x < 0 || bullet.x > WIDTH) {
                    bullets.remove(i);
                    continue;
                }

                if (bullet.direction == 1 && bullet.intersects(player.getBounds())) {
                    gameOver = true;
                    JOptionPane.showMessageDialog(TankBattle.this, "Game Over! Final Score: " + score);
                    return;
                }

                for (int j = enemies.size() - 1; j >= 0; j--) {
                    EnemyTank enemy = enemies.get(j);
                    if (bullet.direction == -1 && bullet.intersects(enemy.getBounds())) {
                        enemies.remove(j);
                        bullets.remove(i);
                        score += 100;
                        break;
                    }
                }
            }

            if (pressedKeys.contains(KeyEvent.VK_DOWN) && player.y < HEIGHT - TANK_SIZE) {
                // Corrected VK constant
            }

            if (pressedKeys.contains(KeyEvent.VK_SPACE) && player.canShoot()) {
                bullets.add(new Bullet(player.x + TANK_SIZE/2, player.y - BULLET_SIZE, -1, Color.GREEN));
                player.shoot();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            player.draw(g);

            for (EnemyTank enemy : enemies) {
                enemy.draw(g);
            }

            for (Bullet bullet : bullets) {
                bullet.draw(g);
            }
        }

        public void reset() {
            player = new PlayerTank(WIDTH / 2, HEIGHT - TANK_SIZE * 2);
            enemies.clear();
            bullets.clear();
            pressedKeys.clear();

            for (int i = 0; i < INITIAL_ENEMIES; i++) {
                spawnEnemy();
            }
        }
    }

    private class PlayerTank {
        int x, y;
        long lastShotTime;
        final long SHOOT_COOLDOWN = 500;

        public PlayerTank(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public void update(Set<Integer> pressedKeys) {
            int speed = 3;

            if (pressedKeys.contains(KeyEvent.VK_LEFT) && x > 0) {
                x -= speed;
            }
            if (pressedKeys.contains(KeyEvent.VK_RIGHT) && x < WIDTH - TANK_SIZE) {
                x += speed;
            }
            if (pressedKeys.contains(KeyEvent.VK_UP) && y > HEIGHT/2) {
                y -= speed;
            }
            if (pressedKeys.contains(KeyEvent.VK_DOWN) && y < HEIGHT - TANK_SIZE) {
                y += speed;
            }
        }

        public void draw(Graphics g) {
            g.setColor(Color.GREEN);
            g.fillRect(x, y, TANK_SIZE, TANK_SIZE);
            g.fillRect(x + TANK_SIZE/2 - 2, y - 10, 4, 15);
        }

        public boolean canShoot() {
            return System.currentTimeMillis() - lastShotTime > SHOOT_COOLDOWN;
        }

        public void shoot() {
            lastShotTime = System.currentTimeMillis();
        }

        public Rectangle getBounds() {
            return new Rectangle(x, y, TANK_SIZE, TANK_SIZE);
        }
    }

    private class EnemyTank {
        int x, y;
        int direction = 1;

        public EnemyTank(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public void update() {
            y += ENEMY_SPEED;

            if (Math.random() < 0.02) {
                x += (int)(Math.random() * 60 - 30);
                x = Math.max(0, Math.min(x, WIDTH - TANK_SIZE));
            }
        }

        public void draw(Graphics g) {
            g.setColor(Color.RED);
            g.fillRect(x, y, TANK_SIZE, TANK_SIZE);
            g.fillRect(x + TANK_SIZE/2 - 2, y + TANK_SIZE, 4, 10);
        }

        public Rectangle getBounds() {
            return new Rectangle(x, y, TANK_SIZE, TANK_SIZE);
        }
    }

    private class Bullet {
        int x, y;
        int direction;
        Color color;
        Rectangle bounds;

        public Bullet(int x, int y, int direction, Color color) {
            this.x = x;
            this.y = y;
            this.direction = direction;
            this.color = color;
            this.bounds = new Rectangle(x - BULLET_SIZE/2, y - BULLET_SIZE/2, BULLET_SIZE, BULLET_SIZE);
        }

        public void update() {
            y += direction * BULLET_SPEED;
            bounds.setLocation(x - BULLET_SIZE/2, y - BULLET_SIZE/2);
        }

        public void draw(Graphics g) {
            g.setColor(color);
            g.fillOval(x - BULLET_SIZE/2, y - BULLET_SIZE/2, BULLET_SIZE, BULLET_SIZE);
        }

        public boolean intersects(Rectangle rect) {
            return bounds.intersects(rect);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TankBattle game = new TankBattle();
            game.setVisible(true);
        });
    }
}