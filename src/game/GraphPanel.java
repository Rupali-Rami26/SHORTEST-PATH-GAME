package game;

import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JFrame;
import javax.swing.JLabel;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

public class GraphPanel extends JPanel {

    // ===== INNER CLASSES =====
    class Node {
        String name;
        int x, y;

        Node(String name, int x, int y) {
            this.name = name;
            this.x = x;
            this.y = y;
        }
    }

    class Edge {
        String from, to;
        int weight;

        Edge(String from, String to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    // ===== CONSTANTS =====
    private final int WIDTH = 800;
    private final int HEIGHT = 500;
    private final int RADIUS = 15;

    // ===== DATA =====
    private List<Node> nodes = new ArrayList<>();
    private List<Edge> edges = new ArrayList<>();

    private List<String> userPath = new ArrayList<>();
    private List<String> shortestPath = new ArrayList<>();

    private String startNode;
    private String endNode;

    private boolean gameOver = false;
    private boolean userCorrect = false;

    private JFrame parent;
    private JLabel infoLabel;

    // ===== CONSTRUCTOR =====
    public GraphPanel(JFrame parent, JLabel infoLabel) {
        this.parent = parent;
        this.infoLabel = infoLabel;

        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));

        generateEdges();
        resetGame();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (gameOver) return;

                for (Node n : nodes) {
                    if (isClicked(n, e.getX(), e.getY())) {

                        // Start node ko dobara click nahi kar sakte
                        if (n.name.equals(startNode)) return;

                        if (!userPath.contains(n.name)) {
                            userPath.add(n.name);
                        }

                        updateText();

                        if (n.name.equals(endNode) && userPath.size() >= 2) {
                            gameOver = true;
                            evaluateResult();
                        }

                        repaint();
                        break;
                    }
                }
            }
        });
    }

    // ===== RESET GAME =====
    private void resetGame() {
        generateRandomNodes();

        Random r = new Random();
        startNode = nodes.get(r.nextInt(nodes.size())).name;

        do {
            endNode = nodes.get(r.nextInt(nodes.size())).name;
        } while (endNode.equals(startNode));

        userPath.clear();
        userPath.add(startNode);

        shortestPath = dijkstra(startNode, endNode);

        gameOver = false;
        userCorrect = false;

        updateText();
    }

    // ===== RANDOM NODES =====
    private void generateRandomNodes() {
        nodes.clear();
        Random rand = new Random();
        int padding = 80;

        for (char c = 'A'; c <= 'E'; c++) {
            int x = padding + rand.nextInt(WIDTH - 2 * padding);
            int y = padding + rand.nextInt(HEIGHT - 2 * padding);
            nodes.add(new Node(String.valueOf(c), x, y));
        }
    }

    // ===== EDGES =====
    private void generateEdges() {
        edges.clear();
        edges.add(new Edge("A", "B", 4));
        edges.add(new Edge("B", "C", 6));
        edges.add(new Edge("A", "D", 3));
        edges.add(new Edge("D", "E", 2));
        edges.add(new Edge("E", "B", 1));
    }

    // ===== DIJKSTRA ALGORITHM =====
    private List<String> dijkstra(String start, String end) {

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (Node n : nodes) {
            dist.put(n.name, Integer.MAX_VALUE);
        }
        dist.put(start, 0);

        while (visited.size() < nodes.size()) {
            String u = null;
            int min = Integer.MAX_VALUE;

            for (String key : dist.keySet()) {
                if (!visited.contains(key) && dist.get(key) < min) {
                    min = dist.get(key);
                    u = key;
                }
            }

            if (u == null) break;
            visited.add(u);

            for (Edge e : edges) {
                if (e.from.equals(u) || e.to.equals(u)) {
                    String v = e.from.equals(u) ? e.to : e.from;
                    int alt = dist.get(u) + e.weight;

                    if (alt < dist.get(v)) {
                        dist.put(v, alt);
                        prev.put(v, u);
                    }
                }
            }
        }

        List<String> path = new ArrayList<>();
        String step = end;
        while (step != null) {
            path.add(0, step);
            step = prev.get(step);
        }
        return path;
    }

    // ===== RESULT CHECK =====
    private void evaluateResult() {

        userCorrect = userPath.equals(shortestPath);

        int userDist = calculateDistance(userPath);
        int optimalDist = calculateDistance(shortestPath);

        String msg = userCorrect
                ? "✅ Correct! You found the shortest path.\nDistance: " + optimalDist
                : "❌ Not the shortest path\nYour distance: " + userDist +
                  "\nOptimal distance: " + optimalDist;

        int option = JOptionPane.showConfirmDialog(
                parent,
                msg + "\n\nPlay again?",
                "Result",
                JOptionPane.YES_NO_OPTION
        );

        if (option == JOptionPane.YES_OPTION) {
            resetGame();
            repaint();
        } else {
            parent.dispose();
            new StartScreen();
        }
    }

    // ===== DRAWING =====
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Draw edges
        g2.setColor(Color.GRAY);
        for (Edge e : edges) {
            Node n1 = getNode(e.from);
            Node n2 = getNode(e.to);
            g2.drawLine(n1.x, n1.y, n2.x, n2.y);
        }

        // Highlight paths after game over
        if (gameOver && !userCorrect) {
            g2.setColor(Color.GREEN);
            drawPath(g2, shortestPath);

            g2.setColor(Color.RED);
            drawPath(g2, userPath);
        }

        // Draw nodes
        for (Node n : nodes) {

            if (n.name.equals(startNode)) {
                g2.setColor(Color.ORANGE);

            } else if (n.name.equals(endNode)) {
                g2.setColor(Color.RED);

            } else if (userPath.contains(n.name)) {
                if (!gameOver) {
                    g2.setColor(Color.GREEN);     // 🟢 while playing
                } else if (!userCorrect) {
                    g2.setColor(Color.RED);       // 🔴 wrong answer
                } else {
                    g2.setColor(Color.GREEN);     // ✅ correct answer
                }

            } else {
                g2.setColor(Color.LIGHT_GRAY);
            }

            g2.fillOval(n.x - RADIUS, n.y - RADIUS, RADIUS * 2, RADIUS * 2);
            g2.setColor(Color.BLACK);
            g2.drawString(n.name, n.x - 4, n.y + 4);
        }
    }

    private void drawPath(Graphics2D g2, List<String> path) {
        for (int i = 0; i < path.size() - 1; i++) {
            Node a = getNode(path.get(i));
            Node b = getNode(path.get(i + 1));
            g2.drawLine(a.x, a.y, b.x, b.y);
        }
    }

    // ===== UTIL METHODS =====
    private boolean isClicked(Node n, int mx, int my) {
        return Math.hypot(n.x - mx, n.y - my) <= RADIUS;
    }

    private Node getNode(String name) {
        for (Node n : nodes) {
            if (n.name.equals(name)) return n;
        }
        return null;
    }

    private int calculateDistance(List<String> path) {
        int sum = 0;

        for (int i = 0; i < path.size() - 1; i++) {
            for (Edge e : edges) {
                if ((e.from.equals(path.get(i)) && e.to.equals(path.get(i + 1))) ||
                    (e.to.equals(path.get(i)) && e.from.equals(path.get(i + 1)))) {
                    sum += e.weight;
                }
            }
        }
        return sum;
    }

    private void updateText() {
        infoLabel.setText(
                "START: " + startNode +
                " | END: " + endNode +
                " | Path: " + String.join(" → ", userPath)
        );
    }
}

