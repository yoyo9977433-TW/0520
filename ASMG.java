import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class ASMG extends JFrame {
    private GraphPanel graphPanel;
    private InputPanel inputPanel;

    public ASMG() {
        setTitle("圖形最短路徑視覺化");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        graphPanel = new GraphPanel();
        inputPanel = new InputPanel(graphPanel);

        setLayout(new BorderLayout());
        add(graphPanel, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.WEST);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ASMG());
    }
}

class GraphPanel extends JPanel {
    private static final int NODE_RADIUS = 25;
    private Map<Integer, Point> nodePositions = new HashMap<>();
    private java.util.List<Edge> edges = new ArrayList<>();
    private Map<Integer, String> nodeLabels = new HashMap<>();
    private java.util.List<Integer> shortestPath = new ArrayList<>();
    private int selectedStart = -1;
    private int selectedEnd = -1;

    public GraphPanel() {
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawEdges(g2d);
        drawNodes(g2d);
        drawPath(g2d);
    }

    private void drawEdges(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));

        for (Edge e : edges) {
            if (nodePositions.containsKey(e.from) && nodePositions.containsKey(e.to)) {
                Point p1 = nodePositions.get(e.from);
                Point p2 = nodePositions.get(e.to);
                g2d.drawLine(p1.x, p1.y, p2.x, p2.y);

                int midX = (p1.x + p2.x) / 2;
                int midY = (p1.y + p2.y) / 2;
                g2d.setColor(Color.BLUE);
                g2d.setFont(new Font("Arial", Font.BOLD, 12));
                g2d.drawString(String.valueOf(e.weight), midX, midY - 5);
                g2d.setColor(Color.BLACK);
            }
        }
    }

    private void drawNodes(Graphics2D g2d) {
        for (Map.Entry<Integer, Point> entry : nodePositions.entrySet()) {
            int id = entry.getKey();
            Point p = entry.getValue();

            if (id == selectedStart || id == selectedEnd) {
                g2d.setColor(new Color(255, 100, 100));
            } else if (shortestPath.contains(id)) {
                g2d.setColor(new Color(100, 255, 100));
            } else {
                g2d.setColor(new Color(200, 200, 255));
            }

            g2d.fillOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, 2 * NODE_RADIUS, 2 * NODE_RADIUS);
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, 2 * NODE_RADIUS, 2 * NODE_RADIUS);

            String label = nodeLabels.getOrDefault(id, String.valueOf(id));
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            FontMetrics fm = g2d.getFontMetrics();
            int textX = p.x - fm.stringWidth(label) / 2;
            int textY = p.y + (fm.getAscent() - fm.getDescent()) / 2;
            g2d.setColor(Color.BLACK);
            g2d.drawString(label, textX, textY);
        }
    }

    private void drawPath(Graphics2D g2d) {
        if (shortestPath.size() < 2) return;

        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(4));
        for (int i = 0; i < shortestPath.size() - 1; i++) {
            Point p1 = nodePositions.get(shortestPath.get(i));
            Point p2 = nodePositions.get(shortestPath.get(i + 1));
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }

    public void addNode(int id, String label) {
        nodeLabels.put(id, label);
        int x = 100 + (id % 5) * 150 + (int)(Math.random() * 50);
        int y = 100 + (id / 5) * 150 + (int)(Math.random() * 50);
        nodePositions.put(id, new Point(x, y));
        repaint();
    }

    public void addEdge(int from, int to, int weight) {
        edges.add(new Edge(from, to, weight));
        repaint();
    }

    public void setShortestPath(java.util.List<Integer> path) {
        shortestPath = path;
        repaint();
    }

    public void setSelectedNodes(int start, int end) {
        selectedStart = start;
        selectedEnd = end;
        repaint();
    }

    public void clear() {
        nodePositions.clear();
        edges.clear();
        nodeLabels.clear();
        shortestPath.clear();
        selectedStart = -1;
        selectedEnd = -1;
        repaint();
    }
}

class InputPanel extends JPanel {
    private GraphPanel graphPanel;
    private JSpinner nodeCountSpinner;
    private JButton addNodeButton;
    private JSpinner fromSpinner, toSpinner, weightSpinner;
    private JButton addEdgeButton;
    private JSpinner startSpinner, endSpinner;
    private JButton dijkstraButton, bellmanFordButton;
    private JTextArea resultArea;

    private int nodeCount = 0;
    private java.util.List<java.util.List<Edge>> adjList = new ArrayList<>();
    private java.util.List<Edge> allEdges = new ArrayList<>();
    private Map<Integer, String> nodeLabels = new HashMap<>();

    public InputPanel(GraphPanel graphPanel) {
        this.graphPanel = graphPanel;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(240, 240, 240));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createNodeSection());
        add(Box.createVerticalStrut(10));
        add(createEdgeSection());
        add(Box.createVerticalStrut(10));
        add(createAlgorithmSection());
        add(Box.createVerticalStrut(10));
        add(createResultSection());
    }

    private JPanel createNodeSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("建立圖形"));
        panel.setMaximumSize(new Dimension(200, 100));

        JPanel nodePanel = new JPanel();
        nodePanel.add(new JLabel("節點數量:"));
        nodeCountSpinner = new JSpinner(new SpinnerNumberModel(5, 2, 20, 1));
        nodePanel.add(nodeCountSpinner);

        addNodeButton = new JButton("建立節點");
        addNodeButton.addActionListener(e -> createNodes());

        panel.add(nodePanel);
        panel.add(addNodeButton);
        return panel;
    }

    private JPanel createEdgeSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("添加邊"));
        panel.setMaximumSize(new Dimension(200, 120));

        JPanel row1 = new JPanel();
        row1.add(new JLabel("起點:"));
        fromSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 19, 1));
        row1.add(fromSpinner);

        JPanel row2 = new JPanel();
        row2.add(new JLabel("終點:"));
        toSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 19, 1));
        row2.add(toSpinner);

        JPanel row3 = new JPanel();
        row3.add(new JLabel("權重:"));
        weightSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        row3.add(weightSpinner);

        addEdgeButton = new JButton("添加邊");
        addEdgeButton.addActionListener(e -> addEdge());

        panel.add(row1);
        panel.add(row2);
        panel.add(row3);
        panel.add(addEdgeButton);
        return panel;
    }

    private JPanel createAlgorithmSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("搜尋最短路徑"));
        panel.setMaximumSize(new Dimension(200, 100));

        JPanel row1 = new JPanel();
        row1.add(new JLabel("起點:"));
        startSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 19, 1));
        row1.add(startSpinner);

        JPanel row2 = new JPanel();
        row2.add(new JLabel("終點:"));
        endSpinner = new JSpinner(new SpinnerNumberModel(4, 0, 19, 1));
        row2.add(endSpinner);

        dijkstraButton = new JButton("迪克斯特拉");
        dijkstraButton.addActionListener(e -> runDijkstra());

        bellmanFordButton = new JButton("貝爾曼-福特");
        bellmanFordButton.addActionListener(e -> runBellmanFord());

        panel.add(row1);
        panel.add(row2);
        panel.add(dijkstraButton);
        panel.add(bellmanFordButton);
        return panel;
    }

    private JPanel createResultSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("結果"));

        resultArea = new JTextArea(10, 20);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void createNodes() {
        nodeCount = (int) nodeCountSpinner.getValue();
        graphPanel.clear();
        adjList.clear();
        allEdges.clear();
        nodeLabels.clear();

        String[] labels = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T"};

        for (int i = 0; i < nodeCount; i++) {
            String label = labels[i % labels.length];
            nodeLabels.put(i, label);
            graphPanel.addNode(i, label);
            adjList.add(new ArrayList<>());
        }

        resultArea.setText("已建立 " + nodeCount + " 個節點\n");
    }

    private void addEdge() {
        int from = (int) fromSpinner.getValue();
        int to = (int) toSpinner.getValue();
        int weight = (int) weightSpinner.getValue();

        if (from < 0 || from >= nodeCount || to < 0 || to >= nodeCount) {
            resultArea.setText("無效的節點索引");
            return;
        }

        Edge edge = new Edge(from, to, weight);
        adjList.get(from).add(edge);
        adjList.get(to).add(new Edge(to, from, weight));
        allEdges.add(new Edge(from, to, weight));
        allEdges.add(new Edge(to, from, weight));

        graphPanel.addEdge(from, to, weight);
        resultArea.setText("已添加邊 " + nodeLabels.get(from) + " -> " + nodeLabels.get(to) + " (權重: " + weight + ")\n");
    }

    private void runDijkstra() {
        if (nodeCount == 0) {
            resultArea.setText("請先建立節點");
            return;
        }

        if (allEdges.isEmpty()) {
            resultArea.setText("請先添加邊");
            return;
        }

        int start = (int) startSpinner.getValue();
        int end = (int) endSpinner.getValue();

        if (start == end) {
            resultArea.setText("起點和終點不能相同");
            return;
        }

        if (start < 0 || start >= nodeCount || end < 0 || end >= nodeCount) {
            resultArea.setText("無效的起點或終點節點");
            return;
        }

        int[] dist = dijkstra(start);
        int[] parent = dijkstraParent(start);

        displayResult(dist, parent, start, end, "迪克斯特拉");
    }

    private void runBellmanFord() {
        if (nodeCount == 0) {
            resultArea.setText("請先建立節點");
            return;
        }

        if (allEdges.isEmpty()) {
            resultArea.setText("請先添加邊");
            return;
        }

        int start = (int) startSpinner.getValue();
        int end = (int) endSpinner.getValue();

        if (start == end) {
            resultArea.setText("起點和終點不能相同");
            return;
        }

        if (start < 0 || start >= nodeCount || end < 0 || end >= nodeCount) {
            resultArea.setText("無效的起點或終點節點");
            return;
        }

        int[] dist = bellmanFord(start);
        int[] parent = bellmanFordParent(start);

        displayResult(dist, parent, start, end, "貝爾曼-福特");
    }

    private int[] dijkstra(int start) {
        int[] dist = new int[nodeCount];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[start] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.add(new int[]{0, start});

        boolean[] visited = new boolean[nodeCount];

        while (!pq.isEmpty()) {
            int[] node = pq.poll();
            int u = node[1];

            if (visited[u]) continue;
            visited[u] = true;

            for (Edge edge : adjList.get(u)) {
                int v = edge.to;
                if (dist[u] != Integer.MAX_VALUE && dist[u] + edge.weight < dist[v]) {
                    dist[v] = dist[u] + edge.weight;
                    pq.add(new int[]{dist[v], v});
                }
            }
        }

        return dist;
    }

    private int[] dijkstraParent(int start) {
        int[] dist = new int[nodeCount];
        int[] parent = new int[nodeCount];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[start] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.add(new int[]{0, start});

        boolean[] visited = new boolean[nodeCount];

        while (!pq.isEmpty()) {
            int[] node = pq.poll();
            int u = node[1];

            if (visited[u]) continue;
            visited[u] = true;

            for (Edge edge : adjList.get(u)) {
                int v = edge.to;
                if (dist[u] != Integer.MAX_VALUE && dist[u] + edge.weight < dist[v]) {
                    dist[v] = dist[u] + edge.weight;
                    parent[v] = u;
                    pq.add(new int[]{dist[v], v});
                }
            }
        }

        return parent;
    }

    private int[] bellmanFord(int start) {
        int[] dist = new int[nodeCount];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[start] = 0;

        for (int i = 0; i < nodeCount - 1; i++) {
            for (Edge edge : allEdges) {
                if (dist[edge.from] != Integer.MAX_VALUE && dist[edge.from] + edge.weight < dist[edge.to]) {
                    dist[edge.to] = dist[edge.from] + edge.weight;
                }
            }
        }

        return dist;
    }

    private int[] bellmanFordParent(int start) {
        int[] dist = new int[nodeCount];
        int[] parent = new int[nodeCount];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[start] = 0;

        for (int i = 0; i < nodeCount - 1; i++) {
            for (Edge edge : allEdges) {
                if (dist[edge.from] != Integer.MAX_VALUE && dist[edge.from] + edge.weight < dist[edge.to]) {
                    dist[edge.to] = dist[edge.from] + edge.weight;
                    parent[edge.to] = edge.from;
                }
            }
        }

        return parent;
    }

    private void displayResult(int[] dist, int[] parent, int start, int end, String algorithm) {
        StringBuilder result = new StringBuilder();
        result.append(algorithm).append(" 演算法\n");
        result.append("================\n");

        if (dist[end] == Integer.MAX_VALUE) {
            result.append("找不到從 ").append(nodeLabels.get(start)).append(" 到 ").append(nodeLabels.get(end)).append(" 的路徑");
            resultArea.setText(result.toString());
            graphPanel.setShortestPath(new ArrayList<>());
            return;
        }

        java.util.List<Integer> path = new ArrayList<>();
        int current = end;
        while (current != -1) {
            path.add(current);
            current = parent[current];
        }
        Collections.reverse(path);

        result.append("路徑: ");
        for (int i = 0; i < path.size(); i++) {
            result.append(nodeLabels.get(path.get(i)));
            if (i < path.size() - 1) result.append(" -> ");
        }
        result.append("\n");
        result.append("距離: ").append(dist[end]).append("\n");

        if (algorithm.equals("迪克斯特拉")) {
            result.append("時間複雜度: O((V+E)logV)");
        } else {
            result.append("時間複雜度: O(V*E)");
        }

        resultArea.setText(result.toString());
        graphPanel.setShortestPath(path);
        graphPanel.setSelectedNodes(start, end);
    }
}

class Edge {
    int from, to, weight;

    Edge(int from, int to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }
}
