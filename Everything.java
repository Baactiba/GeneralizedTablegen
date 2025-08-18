package GeneralizedTablegen;
import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;

public class Everything extends JComponent implements Runnable
{
    public static void main (String[] args) {
        SwingUtilities.invokeLater(new Everything());
    }

    static JTextArea stuffs = new JTextArea();
    static {
        stuffs.setEditable(false);
        stuffs.setPreferredSize(new Dimension(650, 130));
        stuffs.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
    }

    public void go() throws IOException {

        JFrame progress = new JFrame();
        progress.setLayout(new BorderLayout());
        progress.setPreferredSize(new Dimension(650, 130));
        progress.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        progress.setLocationRelativeTo(null);
        progress.setTitle("Table Progress");
        JScrollPane stuff = new JScrollPane(stuffs, JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        progress.add(stuff);
        progress.pack();
        progress.setVisible(true);

        new Thread( () -> {
            try {
                Generate.initLayers();
                Generate.generateAll(2);
                Solver.solveAll(Generate.lastUnemptyLayer);
            } catch (Exception e) {
                e.printStackTrace();
            }
            Layer two;
            try {
                two = new Layer(new File(Generate.FILE_PREFIX + "4.txt"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            stuffs.setText("Final success rate: ~" + two.layer[0].sr);
            if (two.layer[0].sr > 0.9 && two.layer[0].sr < 1)
                stuffs.append("\nThis is approximately 1 - 1 / " + (int) (1.0 / (1.0 - two.layer[0].sr)));
            if (two.layer[0].sr < 0.1 && two.layer[0].sr > 0)
                stuffs.append("\nThis is approximately 1 / " + (int) (1.0 / two.layer[0].sr));
            stuffs.setCaretPosition(stuffs.getDocument().getLength());
        }).start();
    }
    public void run() {
        JFrame everything = new JFrame();
        JPanel topPanel = new JPanel();
        JPanel topPanel2 = new JPanel(new GridLayout(5, 1));
        JPanel bottomPanel = new JPanel(new BorderLayout());
        Container cont = everything.getContentPane();
        everything.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        everything.setSize(800, 600);
        everything.setLocationRelativeTo(null);
        everything.setResizable(true);
        everything.setLayout(new BorderLayout());
        everything.setTitle("Baactiba's Generalized Tablegen (For Use With 3x3 Trainer)");

        Choice tableType = new Choice();
        tableType.add("Choose Table Type");
        tableType.add("Tile");
        tableType.add("Special TileSet");
        tableType.add("No-X");
        tableType.add("Three Tile");
        topPanel.add(tableType);

        JTextField noxgoal = new JTextField("No-X Goal (Expected Points):");
        topPanel2.add(noxgoal);
        JTextField goal = new JTextField("Goal Tile log2 (Ex : enter 10 if goal is 1024):");
        topPanel2.add(goal);
        JTextField specialGoal = new JTextField("Special TileSet (Ex: for 1k + 512 enter \"10 9\" or for 256 + 128 + 64 enter \"8 7 6\"):");
        topPanel2.add(specialGoal);
        JTextField maxLayer = new JTextField("Max Layer (max sum / 2):");
        topPanel2.add(maxLayer);


        JTextArea tellUserToPick = new JTextArea("Pick a directory for the tables: ");
        tellUserToPick.setFocusable(false);
        tellUserToPick.setFont(new Font("Monospaced", Font.PLAIN, 20));
        bottomPanel.add(tellUserToPick, BorderLayout.NORTH);
        JFileChooser directory_chooser = new JFileChooser();
        directory_chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        directory_chooser.addActionListener(_ -> {
            System.out.println(directory_chooser.getSelectedFile().getAbsolutePath());
            directory_chooser.setVisible(false);
            Generate.FILE_PREFIX = directory_chooser.getSelectedFile().getAbsolutePath() + "\\";
            bottomPanel.remove(directory_chooser);
            JTextArea notify = new JTextArea("Chosen Directory: " + Generate.FILE_PREFIX + "\nIf this is the wrong directory," +
                    "just reopen the program bro");
            notify.setFocusable(false);
            notify.setFont(new Font("Monospaced", Font.PLAIN, 16));
            bottomPanel.add(notify, BorderLayout.SOUTH);
        });

        JButton go = new JButton("Start");
        go.setPreferredSize(new Dimension(100, 250));
        go.addActionListener(_ -> {
            boolean going = true;
            try {
                Board3x3.MAX_LAYER = Integer.parseInt(maxLayer.getText());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error reading max layer.\n" + goal.getText());
                going = false;
            }
            switch (tableType.getSelectedItem()) {
                case "Choose Table Type":
                    JOptionPane.showMessageDialog(bottomPanel, "You must select a table type.");
                    going = false;
                    break;
                case "Tile":
                    try {
                        Board3x3.GOAL = Integer.parseInt(goal.getText());
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null, "Error reading goal tile.\n" + goal.getText());
                        going = false;
                    }
                    break;
                case "Special TileSet":
                    Board3x3.SPECIAL_SUCCESS = true;
                    Scanner in = new Scanner(specialGoal.getText());
                    try {
                        while (in.hasNextInt())
                            Board3x3.SPECIAL_GOAL[in.nextInt()] = true;
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null, "Error reading special tileset.");
                        going = false;
                    }
                    break;
                case "No-X":
                    Board3x3.NO_X = true;
                    try {
                        Board3x3.NO_X_GOAL = Integer.parseInt(noxgoal.getText());
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(bottomPanel, "Error reading No-X goal.");
                        going = false;
                    }
                    try {
                        Board3x3.GOAL = Integer.parseInt(goal.getText());
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null, "Error reading goal tile.\n" + goal.getText());
                        going = false;
                    }
                    break;
                case "Three Tile":
                    Board3x3.THREE_TILE = true;
                    try {
                        Board3x3.GOAL = Integer.parseInt(goal.getText());
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(null, "Error reading goal tile.\n" + goal.getText());
                        going = false;
                    }
                    if (Board3x3.GOAL > 6) {
                        JOptionPane.showMessageDialog(null, "Three Tile goal should not be greater than 6.\n" + goal.getText());
                        going = false;
                    }
                    break;
            }
            if (going)
                try {
                    everything.setVisible(false);
                    go();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
        });
        topPanel2.add(go);

        bottomPanel.add(directory_chooser, BorderLayout.SOUTH);
        cont.add(topPanel, BorderLayout.NORTH);
        cont.add(topPanel2, BorderLayout.CENTER);
        cont.add(bottomPanel, BorderLayout.SOUTH);
        everything.setVisible(true);
    }
}