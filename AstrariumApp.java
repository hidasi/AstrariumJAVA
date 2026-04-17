import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class AstrariumApp {

    // ---------- SCORE & ACHIEVEMENTS ----------
    public static int totalScore = 0;
    public static int arcadeStagesCompleted = 0;
    public static int storyCompleted = 0;

    public static final String SCORE_FILE = "score.dat";
    public static final String STATS_FILE = "stats.dat";
    public static final String ACH_FILE = "achievements.dat";

    public static Set<String> achievements = new HashSet<>();

    public static void loadScore() {
        try {
            File f = new File(SCORE_FILE);
            if (!f.exists()) return;
            Scanner sc = new Scanner(f);
            totalScore = sc.nextInt();
            sc.close();
        } catch (Exception e) {
            totalScore = 0;
        }
    }

    public static void saveScore() {
        try {
            PrintWriter pw = new PrintWriter(SCORE_FILE);
            pw.println(totalScore);
            pw.close();
        } catch (Exception e) {}
    }

    public static void loadStats() {
        try {
            File f = new File(STATS_FILE);
            if (!f.exists()) return;
            Scanner sc = new Scanner(f);
            arcadeStagesCompleted = sc.nextInt();
            storyCompleted = sc.nextInt();
            sc.close();
        } catch (Exception e) {}
    }

    public static void saveStats() {
        try {
            PrintWriter pw = new PrintWriter(STATS_FILE);
            pw.println(arcadeStagesCompleted);
            pw.println(storyCompleted);
            pw.close();
        } catch (Exception e) {}
    }

    public static void loadAchievements() {
        try {
            File f = new File(ACH_FILE);
            if (!f.exists()) return;
            Scanner sc = new Scanner(f);
            while (sc.hasNextLine()) achievements.add(sc.nextLine());
            sc.close();
        } catch (Exception e) {}
    }

    public static void saveAchievements() {
        try {
            PrintWriter pw = new PrintWriter(ACH_FILE);
            for (String a : achievements) pw.println(a);
            pw.close();
        } catch (Exception e) {}
    }

    public static void unlockAchievement(String name) {
        if (!achievements.contains(name)) {
            achievements.add(name);
            saveAchievements();
            JOptionPane.showMessageDialog(null,
                    "Achievement unlocked!\n" + name,
                    "Achievement", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {
        loadScore();
        loadStats();
        loadAchievements();

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Astrarium");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 800);
            frame.setLocationRelativeTo(null);

            CardLayout cardLayout = new CardLayout();
            JPanel root = new JPanel(cardLayout);

            MainMenuPanel menu = new MainMenuPanel(cardLayout, root, frame);
            root.add(menu, "menu");

            frame.setContentPane(root);
            cardLayout.show(root, "menu");
            frame.setVisible(true);
        });
    }

    // ---------- MAIN MENU ----------
    static class MainMenuPanel extends JPanel implements ActionListener {

        private java.util.List<MenuStar> stars = new ArrayList<>();
        private java.util.List<ShootingStar> shootingStars = new ArrayList<>();
        private javax.swing.Timer animTimer;
        private Random rand = new Random();

        private JLabel scoreLabel;

        public MainMenuPanel(CardLayout cardLayout, JPanel root, JFrame frame) {

            setLayout(new GridBagLayout());
            setBackground(new Color(10, 10, 30));

            // background stars
            for (int i = 0; i < 60; i++) {
                stars.add(new MenuStar(rand));
            }

            animTimer = new javax.swing.Timer(40, this);
            animTimer.start();

            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(10, 10, 10, 10);
            c.gridx = 0;
            c.fill = GridBagConstraints.HORIZONTAL;

            JLabel title = new JLabel("ASTRARIUM", SwingConstants.CENTER);
            title.setFont(new Font("Serif", Font.BOLD, 48));
            title.setForeground(Color.WHITE);

            JLabel subtitle = new JLabel("Connect the stars and reveal the constellation", SwingConstants.CENTER);
            subtitle.setForeground(Color.LIGHT_GRAY);

            JLabel credits = new JLabel("Developed by Jose Hidasi-Neto and his friend Copilot.", SwingConstants.CENTER);
            credits.setForeground(new Color(180, 180, 255));
            credits.setFont(new Font("SansSerif", Font.ITALIC, 14));

            JLabel basedOn = new JLabel("Based on a minigame from Dragon Age: Inquisition.", SwingConstants.CENTER);
            basedOn.setForeground(new Color(160, 160, 220));
            basedOn.setFont(new Font("SansSerif", Font.ITALIC, 13));

            scoreLabel = new JLabel("Total Score: " + AstrariumApp.totalScore, SwingConstants.CENTER);
            scoreLabel.setForeground(new Color(255, 230, 150));
            scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

            JButton statsButton = new JButton("Statistics");

            statsButton.addActionListener(e -> {
                JOptionPane.showMessageDialog(frame,
                        "STATISTICS\n\n" +
                                "Arcade stages completed: " + arcadeStagesCompleted + "\n" +
                                "Story completed: " + storyCompleted + " times\n" +
                                "Total Score: " + totalScore + "\n\n" +
                                "Achievements:\n" +
                                String.join("\n", achievements),
                        "Statistics", JOptionPane.INFORMATION_MESSAGE);
            });

            String[] difficulties = {"Easy", "Medium", "Hard"};
            JComboBox<String> difficultyBox = new JComboBox<>(difficulties);

            JCheckBox showNumbers = new JCheckBox("Show star numbers");
            showNumbers.setForeground(Color.WHITE);
            showNumbers.setOpaque(false);

            JCheckBox blinkStars = new JCheckBox("Blinking stars");
            blinkStars.setForeground(Color.WHITE);
            blinkStars.setOpaque(false);
            blinkStars.setSelected(true);

            JButton storyMode = new JButton("Story Mode");
            JButton arcadeMode = new JButton("Arcade Mode");
            JButton exitButton = new JButton("Exit");

            // STORY MODE
            storyMode.addActionListener(e -> {
                storyCompleted++;
                saveStats();
                unlockAchievement("Story Explorer");
                cardLayout.show(root, "menu");
            });

            // ARCADE MODE — handled in Part 2
            // ARCADE MODE
            arcadeMode.addActionListener(e -> {
                int diff = difficultyBox.getSelectedIndex();
                boolean showNums = showNumbers.isSelected();
                boolean blink = blinkStars.isSelected();

                int[] starsLevelsArcade;
                int[] linksLevelsArcade;

                if (diff == 0) {
                    starsLevelsArcade = new int[]{10, 12, 14};
                    linksLevelsArcade = new int[]{7, 9, 11};
                } else if (diff == 1) {
                    starsLevelsArcade = new int[]{14, 18, 22};
                    linksLevelsArcade = new int[]{10, 13, 16};
                } else {
                    starsLevelsArcade = new int[]{18, 24, 30};
                    linksLevelsArcade = new int[]{13, 17, 21};
                }

                JPanel gameContainer = new JPanel(new BorderLayout());
                int[] currentArcadeLevel = {0};
                AstrariumGame[] gameHolder = new AstrariumGame[1];

                JButton nextPhaseButton = new JButton("Next Phase");
                nextPhaseButton.setEnabled(false);

                // SCORE ANIMATION
                Runnable animateScore = () -> {
                    new Thread(() -> {
                        try {
                            for (int i = 0; i < 6; i++) {
                                scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
                                Thread.sleep(120);
                                scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
                                Thread.sleep(120);
                            }
                        } catch (Exception ex) {}
                    }).start();
                };

                // ON CORRECT PHASE
                Runnable onCorrectArcade = () -> {
                    nextPhaseButton.setEnabled(true);

                    int difficulty = difficultyBox.getSelectedIndex();
                    int points = 0;

                    if (difficulty == 0) points = 50;
                    else if (difficulty == 1) points = 120;
                    else points = 250;

                    AstrariumApp.totalScore += points;
                    AstrariumApp.arcadeStagesCompleted++;

                    AstrariumApp.saveScore();
                    AstrariumApp.saveStats();

                    // ACHIEVEMENTS
                    if (AstrariumApp.arcadeStagesCompleted >= 1)
                        AstrariumApp.unlockAchievement("First Steps");

                    if (AstrariumApp.arcadeStagesCompleted >= 10)
                        AstrariumApp.unlockAchievement("Arcade Runner");

                    if (AstrariumApp.totalScore >= 5000)
                        AstrariumApp.unlockAchievement("Star Master");

                    if (AstrariumApp.totalScore >= 20000)
                        AstrariumApp.unlockAchievement("Legend of the Sky");

                    JOptionPane.showMessageDialog(frame,
                            "Phase completed!\nYou earned " + points + " points!\nTotal Score: " + AstrariumApp.totalScore);

                    scoreLabel.setText("Total Score: " + AstrariumApp.totalScore);
                    animateScore.run();
                };

                int s0 = starsLevelsArcade[currentArcadeLevel[0]];
                int l0 = linksLevelsArcade[currentArcadeLevel[0]];
                AstrariumGame game = new AstrariumGame(s0, l0, currentArcadeLevel[0] + 1, onCorrectArcade, showNums, blink);
                gameHolder[0] = game;

                JButton toggleNumbers = new JButton("Show/Hide Numbers");
                toggleNumbers.addActionListener(ev -> {
                    game.showNumbers = !game.showNumbers;
                    game.repaint();
                });

                JButton retryButton = new JButton("Try Again");
                retryButton.addActionListener(ev -> {
                    game.resetForRetry();
                    nextPhaseButton.setEnabled(false);
                });

                JButton backButton = new JButton("Back to Menu");
                backButton.addActionListener(ev -> cardLayout.show(root, "menu"));

                nextPhaseButton.addActionListener(ev -> {
                    currentArcadeLevel[0]++;

                    // FINISHED ALL PHASES
                    if (currentArcadeLevel[0] >= starsLevelsArcade.length) {

                        int difficulty = difficultyBox.getSelectedIndex();
                        int bonus = 0;

                        if (difficulty == 0) bonus = 200;
                        else if (difficulty == 1) bonus = 500;
                        else bonus = 1000;

                        AstrariumApp.totalScore += bonus;
                        AstrariumApp.saveScore();

                        JOptionPane.showMessageDialog(frame,
                                "You completed all Arcade phases!\nBonus: " + bonus + " points!\nTotal Score: " + AstrariumApp.totalScore);

                        scoreLabel.setText("Total Score: " + AstrariumApp.totalScore);
                        animateScore.run();

                        nextPhaseButton.setEnabled(false);
                        return;
                    }

                    int s = starsLevelsArcade[currentArcadeLevel[0]];
                    int l = linksLevelsArcade[currentArcadeLevel[0]];
                    gameHolder[0].resetForNextLevel(s, l, currentArcadeLevel[0] + 1);
                    nextPhaseButton.setEnabled(false);
                });

                JPanel bottomPanel = new JPanel();
                bottomPanel.add(toggleNumbers);
                bottomPanel.add(retryButton);
                bottomPanel.add(nextPhaseButton);
                bottomPanel.add(backButton);

                gameContainer.add(game, BorderLayout.CENTER);
                gameContainer.add(bottomPanel, BorderLayout.SOUTH);

                root.add(gameContainer, "game");
                cardLayout.show(root, "game");
            });

            exitButton.addActionListener(e -> System.exit(0));

            // ADD COMPONENTS TO MENU
            c.gridy = 0;  add(title, c);
            c.gridy = 1;  add(subtitle, c);
            c.gridy = 2;  add(new JLabel(" "), c);
            c.gridy = 3;  add(new JLabel("Difficulty:", SwingConstants.CENTER) {{
                setForeground(Color.WHITE);
            }}, c);
            c.gridy = 4;  add(difficultyBox, c);
            c.gridy = 5;  add(showNumbers, c);
            c.gridy = 6;  add(blinkStars, c);
            c.gridy = 7;  add(storyMode, c);
            c.gridy = 8;  add(arcadeMode, c);
            c.gridy = 9;  add(statsButton, c);
            c.gridy = 10; add(exitButton, c);
            c.gridy = 11; add(credits, c);
            c.gridy = 12; add(basedOn, c);
            c.gridy = 13; add(scoreLabel, c);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            int w = getWidth();
            int h = getHeight();

            for (MenuStar s : stars) s.update(w, h);

            // shooting stars
            if (shootingStars.size() < 2 && rand.nextFloat() < 0.02f) {
                shootingStars.add(new ShootingStar(rand, w, h));
            }
            Iterator<ShootingStar> it2 = shootingStars.iterator();
            while (it2.hasNext()) {
                ShootingStar s = it2.next();
                s.update();
                if (s.isDead()) it2.remove();
            }

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (MenuStar s : stars) s.draw(g2);
            for (ShootingStar s : shootingStars) s.draw(g2);
        }

        // ---------- Animated background elements ----------

        private static class MenuStar {
            float x, y;
            float baseSize;
            float phase;
            float speedX, speedY;

            MenuStar(Random rand) {
                x = rand.nextInt(1400) - 100;
                y = rand.nextInt(900) - 100;
                baseSize = 1.5f + rand.nextFloat() * 2.5f;
                phase = rand.nextFloat() * (float)(2 * Math.PI);
                speedX = (rand.nextFloat() - 0.5f) * 0.2f;
                speedY = (rand.nextFloat() - 0.5f) * 0.2f;
            }

            void update(int w, int h) {
                phase += 0.05f;
                x += speedX;
                y += speedY;
                if (x < -50) x = w + 50;
                if (x > w + 50) x = -50;
                if (y < -50) y = h + 50;
                if (y > h + 50) y = -50;
            }

            void draw(Graphics2D g2) {
                float alpha = 0.4f + 0.6f * (0.5f + 0.5f * (float)Math.sin(phase));
                int a = (int)(alpha * 255);
                g2.setColor(new Color(255, 255, 255, a));
                int s = (int)baseSize;
                g2.fillOval((int)x, (int)y, s, s);
            }
        }

        private static class ShootingStar {
            float x, y;
            float vx, vy;
            float life = 1f;
            Color color;

            ShootingStar(Random rand, int w, int h) {
                if (rand.nextBoolean()) {
                    x = rand.nextInt(w / 2);
                    y = rand.nextInt(h / 3);
                } else {
                    x = w - rand.nextInt(w / 2);
                    y = rand.nextInt(h / 3);
                }
                float speed = 10f + rand.nextFloat() * 6f;
                double angle = Math.toRadians(20 + rand.nextInt(40));
                if (rand.nextBoolean()) angle = Math.PI - angle;
                vx = (float)(Math.cos(angle) * speed);
                vy = (float)(Math.sin(angle) * speed);
                color = new Color(255, 255, 200);
            }

            void update() {
                x += vx;
                y += vy;
                life -= 0.03f;
            }

            boolean isDead() {
                return life <= 0f;
            }

            void draw(Graphics2D g2) {
                int a = (int)(Math.max(life, 0f) * 255);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine((int)x, (int)y, (int)(x - vx * 2), (int)(y - vy * 2));
                g2.fillOval((int)x - 2, (int)y - 2, 4, 4);
            }
        }
    }
    // ---------- GAME PANEL ----------
    static class AstrariumGame extends JPanel implements MouseListener, MouseMotionListener {

        private int stars;
        private int links;

        private int[] x, y;
        private java.util.List<Integer> solution;
        private java.util.List<Integer> userSeq = new ArrayList<>();

        private java.util.List<AnimatedEdge> animatedEdges = new ArrayList<>();

        private boolean blinkState = true;
        public boolean showNumbers = false;
        private boolean blinkStars = true;

        private Random rand = new Random();

        private int level = 1;
        private final Runnable onCorrectCallback;

        private javax.swing.Timer blinkTimer;
        private javax.swing.Timer lineTimer;

        private int mouseX = -1, mouseY = -1;
        private int lastStarIndex = -1;

        public AstrariumGame(int stars, int links, int level,
                             Runnable onCorrectCallback,
                             boolean showNumbers, boolean blinkStars) {

            this.stars = stars;
            this.links = links;
            this.level = level;
            this.onCorrectCallback = onCorrectCallback;
            this.showNumbers = showNumbers;
            this.blinkStars = blinkStars;

            this.x = new int[stars];
            this.y = new int[stars];

            generateStars();
            generateSolutionPath();

            setBackground(Color.BLACK);
            addMouseListener(this);
            addMouseMotionListener(this);

            blinkTimer = new javax.swing.Timer(600, e -> {
                if (this.blinkStars) {
                    blinkState = !blinkState;
                    repaint();
                }
            });
            blinkTimer.start();

            lineTimer = new javax.swing.Timer(40, e -> {
                boolean anyActive = false;
                for (AnimatedEdge edge : animatedEdges) {
                    if (edge.progress < 1.0f) {
                        edge.progress += 0.08f;
                        if (edge.progress > 1.0f) edge.progress = 1.0f;
                        anyActive = true;
                        break;
                    }
                }
                if (anyActive) repaint();
            });
            lineTimer.start();
        }

        private boolean edgeAlreadyExists(int a, int b) {
            int min = Math.min(a, b);
            int max = Math.max(a, b);
            String key = min + "-" + max;

            for (AnimatedEdge e : animatedEdges) {
                int emin = Math.min(e.a, e.b);
                int emax = Math.max(e.a, e.b);
                if ((emin + "-" + emax).equals(key)) {
                    return true;
                }
            }
            return false;
        }

        private Color randomColor() {
            float hue = rand.nextFloat();
            float sat = 0.5f + rand.nextFloat() * 0.4f;
            float bri = 0.7f + rand.nextFloat() * 0.3f;
            return Color.getHSBColor(hue, sat, bri);
        }

        private void generateStars() {
            int minDist = 18;

            for (int i = 0; i < stars; i++) {
                boolean ok;
                int px, py;

                do {
                    ok = true;
                    px = rand.nextInt(100);
                    py = rand.nextInt(100);

                    for (int j = 0; j < i; j++) {
                        int dx = px - x[j];
                        int dy = py - y[j];
                        if (dx * dx + dy * dy < minDist * minDist) {
                            ok = false;
                            break;
                        }
                    }
                } while (!ok);

                x[i] = px;
                y[i] = py;
            }
        }

        private void generateSolutionPath() {
            solution = new ArrayList<>();

            java.util.List<Integer> pool = new ArrayList<>();
            for (int i = 1; i <= stars; i++) pool.add(i);

            Collections.shuffle(pool, rand);

            for (int i = 0; i < links; i++) {
                solution.add(pool.get(i));
            }

            solution.add(solution.get(0));

            System.out.println("Closed cycle solution (stage " + level + "): " + solution);
        }

        private java.util.List<String> buildEdges(java.util.List<Integer> seq) {
            java.util.List<String> edges = new ArrayList<>();
            for (int i = 1; i < seq.size(); i++) {
                int a = seq.get(i - 1);
                int b = seq.get(i);
                int min = Math.min(a, b);
                int max = Math.max(a, b);
                edges.add(min + "-" + max);
            }
            return edges;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int w = getWidth();
            int h = getHeight();
            int margin = 50;

            int panelWidth = (int)(w * 0.60);
            int sideWidth = w - panelWidth;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(25, 25, 25));
            g2.fillRect(panelWidth, 0, sideWidth, h);

            g2.setColor(Color.WHITE);
            g2.drawString("Correct constellation (stage " + level + "):", panelWidth + 20, 30);

            for (int i = 1; i < solution.size(); i++) {
                int a = solution.get(i - 1) - 1;
                int b = solution.get(i) - 1;

                int x1 = panelWidth + 20 + x[a] * (sideWidth - 40) / 100;
                int y1 = 40 + y[a] * (h - 80) / 100;
                int x2 = panelWidth + 20 + x[b] * (sideWidth - 40) / 100;
                int y2 = 40 + y[b] * (h - 80) / 100;

                Color c = randomColor();

                g2.setStroke(new BasicStroke(4f));
                g2.setColor(new Color(255,255,255,180));
                g2.drawLine(x1, y1, x2, y2);

                g2.setStroke(new BasicStroke(2f));
                g2.setColor(c);
                g2.drawLine(x1, y1, x2, y2);

                drawStarGlow(g2, x1, y1, Color.WHITE);
                drawStarGlow(g2, x2, y2, Color.WHITE);

                if (showNumbers) {
                    g2.setColor(Color.WHITE);
                    g2.drawString(String.valueOf(a + 1), x1 + 6, y1 - 6);
                    g2.drawString(String.valueOf(b + 1), x2 + 6, y2 - 6);
                }
            }

            for (int i = 0; i < stars; i++) {
                int sx = margin + x[i] * (panelWidth - 2 * margin) / 100;
                int sy = margin + y[i] * (h - 2 * margin) / 100;

                Color base = (blinkStars && blinkState) ? Color.WHITE : Color.GRAY;
                drawStarGlow(g2, sx, sy, base);

                if (showNumbers) {
                    g2.setColor(Color.WHITE);
                    g2.drawString(String.valueOf(i + 1), sx + 8, sy - 8);
                }
            }

            for (AnimatedEdge edge : animatedEdges) {
                int a = edge.a - 1;
                int b = edge.b - 1;

                int x1 = margin + x[a] * (panelWidth - 2 * margin) / 100;
                int y1 = margin + y[a] * (h - 2 * margin) / 100;
                int x2 = margin + x[b] * (panelWidth - 2 * margin) / 100;
                int y2 = margin + y[b] * (h - 2 * margin) / 100;

                int dx = x2 - x1;
                int dy = y2 - y1;

                int ex = x1 + (int)(dx * edge.progress);
                int ey = y1 + (int)(dy * edge.progress);

                g2.setStroke(new BasicStroke(4f));
                g2.setColor(new Color(255,255,255,180));
                g2.drawLine(x1, y1, ex, ey);

                g2.setStroke(new BasicStroke(2f));
                g2.setColor(edge.color);
                g2.drawLine(x1, y1, ex, ey);
            }

            if (lastStarIndex != -1 && mouseX >= 0 && mouseY >= 0) {
                int a = lastStarIndex;
                int sx = margin + x[a] * (panelWidth - 2 * margin) / 100;
                int sy = margin + y[a] * (h - 2 * margin) / 100;

                g2.setColor(new Color(0, 200, 255, 150));
                float[] dash = {10f, 10f};
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f));
                g2.drawLine(sx, sy, mouseX, mouseY);
            }

            g2.setColor(Color.GREEN);
            g2.drawString("Click the stars to reproduce the constellation!", 20, 20);
        }

        private void drawStarGlow(Graphics2D g2, int cx, int cy, Color base) {
            RadialGradientPaint paint = new RadialGradientPaint(
                    new Point(cx, cy),
                    12,
                    new float[]{0f, 1f},
                    new Color[]{base, new Color(0, 0, 0, 0)}
            );
            Paint old = g2.getPaint();
            g2.setPaint(paint);
            g2.fillOval(cx - 12, cy - 12, 24, 24);
            g2.setPaint(old);

            g2.setColor(base);
            g2.fillOval(cx - 4, cy - 4, 8, 8);
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            int w = getWidth();
            int h = getHeight();
            int margin = 50;

            int panelWidth = (int)(w * 0.60);

            if (e.getX() > panelWidth) return;

            int mx = e.getX();
            int my = e.getY();

            int closestIndex = -1;
            double closestDist2 = Double.MAX_VALUE;
            double threshold = 35 * 35;

            for (int i = 0; i < stars; i++) {
                int sx = margin + x[i] * (panelWidth - 2 * margin) / 100;
                int sy = margin + y[i] * (h - 2 * margin) / 100;

                double dx = mx - sx;
                double dy = my - sy;
                double d2 = dx * dx + dy * dy;

                if (d2 < threshold && d2 < closestDist2) {
                    closestDist2 = d2;
                    closestIndex = i;
                }
            }

            if (closestIndex != -1) {
                int starId = closestIndex + 1;

                boolean isClosingMove =
                        userSeq.size() == solution.size() - 1 &&
                        !userSeq.isEmpty() &&
                        starId == userSeq.get(0);

                if (userSeq.contains(starId) && !isClosingMove) {
                    Toolkit.getDefaultToolkit().beep();
                    return;
                }

                if (!userSeq.isEmpty()) {
                    int prev = userSeq.get(userSeq.size() - 1);

                    if (edgeAlreadyExists(prev, starId)) {
                        Toolkit.getDefaultToolkit().beep();
                        return;
                    }

                    animatedEdges.add(new AnimatedEdge(prev, starId, randomColor()));
                }

                userSeq.add(starId);
                lastStarIndex = closestIndex;
                repaint();

                if (userSeq.size() == solution.size()) {
                    checkAnswer();
                }
            }
        }

        private void checkAnswer() {
            java.util.List<String> solEdges = buildEdges(solution);
            java.util.List<String> userEdges = buildEdges(userSeq);

            Map<String, Integer> solCount = new HashMap<>();
            Map<String, Integer> userCount = new HashMap<>();

            for (String e : solEdges) solCount.put(e, solCount.getOrDefault(e, 0) + 1);
            for (String e : userEdges) userCount.put(e, userCount.getOrDefault(e, 0) + 1);

            boolean ok = solCount.equals(userCount);

            animatedEdges.clear();
            Map<String, Integer> used = new HashMap<>();

            for (int i = 1; i < userSeq.size(); i++) {
                int a = userSeq.get(i - 1);
                int b = userSeq.get(i);
                int min = Math.min(a, b);
                int max = Math.max(a, b);
                String key = min + "-" + max;

                int usedSoFar = used.getOrDefault(key, 0);
                int allowed = solCount.getOrDefault(key, 0);

                Color c = (usedSoFar < allowed) ? Color.GREEN : Color.RED;
                used.put(key, usedSoFar + 1);

                animatedEdges.add(new AnimatedEdge(a, b, c));
            }

            repaint();

            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "CORRECT! Stage " + level + " completed!");
                if (onCorrectCallback != null) onCorrectCallback.run();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Wrong! The correct constellation was: " + solution);
            }
        }

        public void resetForRetry() {
            userSeq.clear();
            animatedEdges.clear();
            lastStarIndex = -1;
            repaint();
        }

        public void resetForNextLevel(int stars, int links, int level) {
            this.stars = stars;
            this.links = links;
            this.level = level;
            this.x = new int[stars];
            this.y = new int[stars];
            userSeq.clear();
            animatedEdges.clear();
            lastStarIndex = -1;
            generateStars();
            generateSolutionPath();
            repaint();
        }

        @Override public void mousePressed(MouseEvent e) {}
        @Override public void mouseReleased(MouseEvent e) {}
        @Override public void mouseEntered(MouseEvent e) {}
        @Override public void mouseExited(MouseEvent e) {}

        @Override
        public void mouseMoved(MouseEvent e) {
            mouseX = e.getX();
            mouseY = e.getY();
            repaint();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            mouseMoved(e);
        }

        private static class AnimatedEdge {
            int a, b;
            float progress = 0f;
            Color color;

            AnimatedEdge(int a, int b, Color color) {
                this.a = a;
                this.b = b;
                this.color = color;
            }
        }
    }
}
