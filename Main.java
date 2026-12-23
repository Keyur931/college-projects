import javax.swing.*;
import java.awt.*;

/**
 * Entry point. Shows a difficulty select screen, then swaps in the
 * GamePanel for the chosen Constants.Difficulty.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("ChronoSnake");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            showDifficultyMenu(frame);

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    public static void showDifficultyMenu(JFrame frame) {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setPreferredSize(new Dimension(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT + Constants.HUD_HEIGHT));
        menu.setBackground(Constants.COLOR_BG);

        JLabel title = new JLabel("ChronoSnake");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Consolas", Font.BOLD, 36));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Select Difficulty");
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setFont(new Font("Consolas", Font.PLAIN, 18));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel controls = new JLabel("Arrows/WASD move  \u00b7  R rewind  \u00b7  P pause");
        controls.setForeground(Color.GRAY);
        controls.setFont(new Font("Consolas", Font.PLAIN, 13));
        controls.setAlignmentX(Component.CENTER_ALIGNMENT);

        menu.add(Box.createVerticalStrut(50));
        menu.add(title);
        menu.add(Box.createVerticalStrut(8));
        menu.add(subtitle);
        menu.add(Box.createVerticalStrut(30));

        menu.add(makeDifficultyButton(frame, "Easy  \u2014 slow speed, 5 rewinds", Constants.Difficulty.EASY));
        menu.add(Box.createVerticalStrut(14));
        menu.add(makeDifficultyButton(frame, "Medium  \u2014 normal speed, 3 rewinds", Constants.Difficulty.MEDIUM));
        menu.add(Box.createVerticalStrut(14));
        menu.add(makeDifficultyButton(frame, "Hard  \u2014 fast speed, 2 rewinds, obstacles", Constants.Difficulty.HARD));

        menu.add(Box.createVerticalStrut(30));
        menu.add(controls);

        frame.setContentPane(menu);
        frame.revalidate();
        frame.repaint();
    }

    private static JButton makeDifficultyButton(JFrame frame, String label, Constants.Difficulty diff) {
        JButton button = new JButton(label);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setFont(new Font("Consolas", Font.PLAIN, 16));
        button.setMaximumSize(new Dimension(340, 45));
        button.addActionListener(e -> startGame(frame, diff));
        return button;
    }

    private static void startGame(JFrame frame, Constants.Difficulty diff) {
        GamePanel panel = new GamePanel(diff, frame);
        frame.setContentPane(panel);
        frame.revalidate();
        frame.pack();
        panel.requestFocusInWindow();
    }
}