import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BollardGame3DTutorial extends JPanel implements MouseListener, ComponentListener {

    private final Color[] colors = {
        Color.RED, Color.BLUE, Color.GREEN,
        Color.ORANGE, Color.MAGENTA, Color.CYAN,
        Color.PINK, Color.YELLOW, Color.GRAY
    };

    private int baseDiameter = 80;
    private int padding = 80;
    private int xStart = 100;
    private int yStart = 180;

    private int[] bollardHeight = new int[9];
    private boolean[] isRising = new boolean[9];
    private boolean[] isClickable = new boolean[9];

    private Random random = new Random();
    private int targetIndex = -1;
    private int lives = 5;
    private int correctCount = 0;
    private boolean gameOver = false;

    private boolean tutorialActive = true;
    private List<TutorialStep> steps = new ArrayList<>();
    private int tutorialIndex = 0;

    private static class TutorialStep {
        Rectangle highlight;
        String text;
        Point textPos;
        int bollardIndex;
        TutorialStep(Rectangle r, String t, Point p) { highlight = r; text = t; textPos = p; bollardIndex = -1; }
        TutorialStep(Rectangle r, String t, Point p, int bollardIdx) { highlight = r; text = t; textPos = p; bollardIndex = bollardIdx; }
    }

    public BollardGame3DTutorial() {
        addMouseListener(this);
        addComponentListener(this);
        targetIndex = random.nextInt(9);
        for (int i = 0; i < 9; i++) isClickable[i] = true;

        Timer animationTimer = new Timer(40, e -> {
            if (gameOver) return;
            for (int i = 0; i < 9; i++) {
                if (isRising[i]) {
                    if (bollardHeight[i] < 120) bollardHeight[i] += 5;
                } else {
                    if (bollardHeight[i] > 0) bollardHeight[i] -= 5;
                }
            }
            repaint();
        });
        animationTimer.start();
        SwingUtilities.invokeLater(this::createTutorialSteps);
    }

    private Rectangle getBollardBounds(int index) {
        int row = index / 3;
        int col = index % 3;
        int x = xStart + col * (baseDiameter + padding);
        int y = yStart + row * (baseDiameter + padding);
        return new Rectangle(x - 20, y - 40, baseDiameter + 40, baseDiameter + 80);
    }

    private void createTutorialSteps() {
        steps.clear();
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        Rectangle livesRect = new Rectangle(10, 10, 200, 36);
        steps.add(new TutorialStep(livesRect, "Lives: You start with 5 lives. Each wrong guess loses 1 life.", new Point(livesRect.x + livesRect.width + 12, livesRect.y)));

        Rectangle scoreRect = new Rectangle(120, 10, 200, 36);
        steps.add(new TutorialStep(scoreRect, "Correct: Shows how many rounds you've guessed correctly. Reach 3 to win.", new Point(scoreRect.x + scoreRect.width + 12, scoreRect.y)));

        Rectangle center = getBollardBounds(4);
        Point centerText = new Point(center.x, Math.max(10, center.y - 90));
        steps.add(new TutorialStep(center, "Click the bollard you think is the correct one. If you are correct it will rise.", centerText, 4));

        Rectangle other = getBollardBounds(0);
        Point otherText = new Point(other.x, Math.max(10, other.y - 90));
        steps.add(new TutorialStep(other, "If you click the wrong bollard, the correct one will rise so you can learn.", otherText, 0));

        Rectangle finalRect = new Rectangle((w - 360) / 2, h - 140, 360, 100);
        Point finalText = new Point(finalRect.x + 12, finalRect.y + 14);
        steps.add(new TutorialStep(finalRect, "You're ready! Click to start the game. Advance the tutorial by clicking anywhere.", finalText));

        tutorialIndex = 0;
        tutorialActive = true;
        repaint();
    }

    private void resetGame() {
        lives = 5;
        correctCount = 0;
        gameOver = false;
        targetIndex = random.nextInt(9);
        for (int i = 0; i < 9; i++) {
            bollardHeight[i] = 0;
            isRising[i] = false;
            isClickable[i] = true;
        }
        repaint();
    }

    private void showGameOverDialog(String message) {
        String[] options = {"Reset", "Exit"};
        int choice = JOptionPane.showOptionDialog(
                this,
                message + " What do you want to do?",
                "Game Over",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        if (choice == JOptionPane.YES_OPTION) {
            resetGame();
        } else {
            System.exit(0);
        }
    }

    private void drawBollard(Graphics2D g2d, int index, int heightOverride) {
        int row = index / 3;
        int col = index % 3;
        int x = xStart + col * (baseDiameter + padding);
        int y = yStart + row * (baseDiameter + padding);

        int d = baseDiameter;
        int h = heightOverride;

        g2d.setColor(new Color(0, 0, 0, 60));
        g2d.fillOval(x + 10, y + 40, d, d / 4);

        GradientPaint bodyPaint = new GradientPaint(
                x, y - h, colors[index].brighter(),
                x + d, y - h, colors[index].darker()
        );
        g2d.setPaint(bodyPaint);
        g2d.fillRect(x, y - h + d / 6, d, h);

        RadialGradientPaint topPaint = new RadialGradientPaint(
                new Point(x + d / 2, y - h + d / 6),
                d / 2f,
                new float[]{0f, 1f},
                new Color[]{colors[index].brighter(), colors[index].darker()}
        );
        g2d.setPaint(topPaint);
        g2d.fillOval(x, y - h, d, d / 3);

        g2d.setColor(colors[index].darker());
        g2d.fillOval(x, y - h + h, d, d / 3);

        g2d.setColor(new Color(255, 255, 255, 100));
        g2d.fillRect(x + d / 4, y - h + d / 6, 5, h);

        g2d.setColor(Color.BLACK);
        g2d.drawOval(x, y - h, d, d / 3);
        g2d.drawRect(x, y - h + d / 6, d, h);
        g2d.drawOval(x, y - h + h, d, d / 3);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int colorIndex = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                drawBollard(g2d, colorIndex, bollardHeight[colorIndex]);
                colorIndex++;
            }
        }

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString("Lives: " + lives, 20, 30);
        g2d.drawString("Correct: " + correctCount + "/3", 120, 30);

        if (tutorialActive && tutorialIndex >= 0 && tutorialIndex < steps.size()) {
            TutorialStep step = steps.get(tutorialIndex);
            int w = getWidth();
            int h = getHeight();

            g2d.setColor(new Color(0, 0, 0, 170));
            g2d.fillRect(0, 0, w, h);

            for (int i = 12; i >= 2; i -= 2) {
                int alpha = Math.min(200, (int) (20 + (12 - i) * 18));
                Color glow = new Color(255, 215, 0, alpha);
                g2d.setColor(glow);
                g2d.setStroke(new BasicStroke(i));
                g2d.drawRoundRect(step.highlight.x - 6, step.highlight.y - 6, step.highlight.width + 12, step.highlight.height + 12, 18, 18);
            }

            g2d.setStroke(new BasicStroke(3f));
            g2d.setColor(Color.YELLOW);
            g2d.drawRoundRect(step.highlight.x - 6, step.highlight.y - 6, step.highlight.width + 12, step.highlight.height + 12, 18, 18);

            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            g2d.drawString("Lives: " + lives, 20, 30);
            g2d.drawString("Correct: " + correctCount + "/3", 120, 30);

            if (step.bollardIndex >= 0) {
                drawBollard(g2d, step.bollardIndex, bollardHeight[step.bollardIndex]);
            }

            int boxW = Math.min(380, w - 40);
            int boxH = 100;
            int tx = step.textPos != null ? step.textPos.x : step.highlight.x + step.highlight.width + 8;
            int ty = step.textPos != null ? step.textPos.y : step.highlight.y - boxH - 8;

            tx = Math.max(10, Math.min(w - boxW - 10, tx));
            ty = Math.max(10, Math.min(h - boxH - 10, ty));

            g2d.setColor(new Color(0, 0, 0, 120));
            g2d.fill(new RoundRectangle2D.Float(tx + 4, ty + 6, boxW, boxH, 12, 12));

            g2d.setColor(new Color(255, 255, 255, 240));
            g2d.fill(new RoundRectangle2D.Float(tx, ty, boxW, boxH, 12, 12));
            g2d.setColor(Color.DARK_GRAY);
            g2d.setStroke(new BasicStroke(2f));
            g2d.draw(new RoundRectangle2D.Float(tx, ty, boxW, boxH, 12, 12));

            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
            FontMetrics fm = g2d.getFontMetrics();
            String[] lines = step.text.split("\n");
            int lineY = ty + 22;
            for (String line : lines) {
                if (fm.stringWidth(line) <= boxW - 20) {
                    g2d.drawString(line, tx + 10, lineY);
                    lineY += fm.getHeight();
                } else {
                    String[] words = line.split(" ");
                    String cur = "";
                    for (String wword : words) {
                        String test = cur.isEmpty() ? wword : cur + " " + wword;
                        if (fm.stringWidth(test) > boxW - 20) {
                            g2d.drawString(cur, tx + 10, lineY);
                            lineY += fm.getHeight();
                            cur = wword;
                        } else {
                            cur = test;
                        }
                    }
                    if (!cur.isEmpty()) {
                        g2d.drawString(cur, tx + 10, lineY);
                        lineY += fm.getHeight();
                    }
                }
            }

            g2d.setFont(new Font("SansSerif", Font.ITALIC, 12));
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawString("(Click anywhere to continue)", tx + 10, ty + boxH - 10);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (tutorialActive) {
            tutorialIndex++;
            if (tutorialIndex >= steps.size()) tutorialActive = false;
            repaint();
            return;
        }

        if (gameOver) return;

        int mx = e.getX();
        int my = e.getY();

        int colorIndex = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int x = xStart + col * (baseDiameter + padding);
                int y = yStart + row * (baseDiameter + padding);
                int d = baseDiameter;
                int h = bollardHeight[colorIndex];

                Rectangle rect = new Rectangle(x, y - h, d, h + d);

                if (rect.contains(mx, my) && isClickable[colorIndex]) {
                    final int clickedIndex = colorIndex;

                    if (clickedIndex == targetIndex) {
                        isRising[clickedIndex] = true;
                        isClickable[clickedIndex] = false;
                        new Timer(1000, ev -> {
                            isRising[clickedIndex] = false;
                            isClickable[clickedIndex] = true;
                            ((Timer) ev.getSource()).stop();
                            if (!gameOver) targetIndex = random.nextInt(9);
                        }).start();

                        correctCount++;
                        JOptionPane.showMessageDialog(this, "Correct!");

                        if (correctCount >= 3) {
                            gameOver = true;
                            JOptionPane.showMessageDialog(this, "🎉 YOU WIN!");
                            showGameOverDialog("");
                        }
                    } else {
                        lives--;
                        JOptionPane.showMessageDialog(this, "Wrong! Lives left: " + lives);

                        isRising[targetIndex] = true;
                        isClickable[targetIndex] = false;
                        new Timer(1000, ev2 -> {
                            isRising[targetIndex] = false;
                            isClickable[targetIndex] = true;
                            ((Timer) ev2.getSource()).stop();
                            if (!gameOver) targetIndex = random.nextInt(9);
                        }).start();

                        if (lives <= 0) {
                            gameOver = true;
                            JOptionPane.showMessageDialog(this, "💀 GAME OVER!");
                            showGameOverDialog("");
                        }
                    }
                }
                colorIndex++;
            }
        }
    }

    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void componentResized(ComponentEvent e) { createTutorialSteps(); }
    @Override public void componentMoved(ComponentEvent e) {}
    @Override public void componentShown(ComponentEvent e) { createTutorialSteps(); }
    @Override public void componentHidden(ComponentEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("3D Rising Bollards - Tutorial Demo");
            BollardGame3DTutorial panel = new BollardGame3DTutorial();
            frame.add(panel);
            frame.setSize(900, 800);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
