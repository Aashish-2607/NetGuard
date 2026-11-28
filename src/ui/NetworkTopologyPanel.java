
package ui;

import javax.swing.*;
import java.awt.geom.Point2D;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import model.NetworkRecord;
import structures.CustomQueue;

public class NetworkTopologyPanel extends JPanel {

    private final Color background;
    private final Color panelColor;
    private final Color accent;
    private final Color textColor;
    private final Color mutedColor;
    private final Color greenColor = new Color(74, 222, 128);
    private final Color orangeColor = new Color(251, 191, 36);

    private final Map<String, Set<String>> graph = new TreeMap<>();
    private final List<List<String>> components = new ArrayList<>();
    private final Map<String, Integer> componentMap = new HashMap<>();

    private JComboBox<String> ipSelector;
    private JLabel statsLabel;
    private JLabel selectionLabel;
    private GraphCanvas graphCanvas;

    private String selectedIP = null;
    private int totalEdges = 0;

    public NetworkTopologyPanel(
            Color background,
            Color panelColor,
            Color accent,
            Color textColor,
            Color mutedColor) {

        this.background = background;
        this.panelColor = panelColor;
        this.accent = accent;
        this.textColor = textColor;
        this.mutedColor = mutedColor;

        setLayout(new BorderLayout(12, 15));
        setBackground(background);
        setBorder(BorderFactory.createEmptyBorder(22, 25, 22, 25));

        createInterface();
    }

    private void createInterface() {

        JLabel heading = new JLabel("NETWORK TOPOLOGY");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(accent);

        JLabel description = new JLabel(
            "Visual representation of IP connections and connected network components."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(mutedColor);

        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(description);

        ipSelector = new JComboBox<>();
        ipSelector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ipSelector.setPreferredSize(new Dimension(190, 34));
        ipSelector.addActionListener(e -> {
            if (ipSelector.getSelectedIndex() <= 0) {
                selectedIP = null;
                selectionLabel.setText("Showing all network connections.");
            } else {
                selectedIP = (String) ipSelector.getSelectedItem();
                Integer component = componentMap.get(selectedIP);

                if (component != null) {
                    selectionLabel.setText(
                        "Highlighted component: " + (component + 1)
                        + "  |  " + components.get(component).size() + " IPs"
                    );
                }
            }
            graphCanvas.repaint();
        });

        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        selectorPanel.setOpaque(false);

        JLabel selectLabel = new JLabel("Highlight IP:");
        selectLabel.setForeground(textColor);
        selectLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        selectorPanel.add(selectLabel);
        selectorPanel.add(ipSelector);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(headingPanel, BorderLayout.WEST);
        top.add(selectorPanel, BorderLayout.EAST);

        JPanel statsPanel = new JPanel(new BorderLayout());
        statsPanel.setBackground(panelColor);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        statsLabel = new JLabel("IPs: 0    Connections: 0    Components: 0    Isolated IPs: 0");
        statsLabel.setForeground(accent);
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        selectionLabel = new JLabel("Upload a CSV dataset to visualize its network.");
        selectionLabel.setForeground(mutedColor);
        selectionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel statsContent = new JPanel();
        statsContent.setOpaque(false);
        statsContent.setLayout(new BoxLayout(statsContent, BoxLayout.Y_AXIS));
        statsContent.add(statsLabel);
        statsContent.add(Box.createVerticalStrut(6));
        statsContent.add(selectionLabel);

        statsPanel.add(statsContent, BorderLayout.CENTER);

        graphCanvas = new GraphCanvas();
        JScrollPane scrollPane = new JScrollPane(graphCanvas);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        scrollPane.getViewport().setBackground(background);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(18);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(statsPanel, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 5));
        legend.setOpaque(false);

        legend.add(createLegendItem(accent, "Connected IP"));
        legend.add(createLegendItem(greenColor, "Selected component"));
        legend.add(createLegendItem(orangeColor, "Isolated IP"));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(legend, BorderLayout.WEST);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel createLegendItem(Color color, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setOpaque(false);

        JLabel dot = new JLabel("●");
        dot.setForeground(color);
        dot.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JLabel label = new JLabel(text);
        label.setForeground(mutedColor);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        item.add(dot);
        item.add(label);
        return item;
    }

    public void loadTopology(CustomQueue<NetworkRecord> records) {

        graph.clear();
        components.clear();
        componentMap.clear();
        totalEdges = 0;
        selectedIP = null;

        Set<String> uniqueEdges = new HashSet<>();

        while (!records.isEmpty()) {
            NetworkRecord record = records.dequeue();

            String source = record.getSourceIP();
            String destination = record.getDestinationIP();

            if (source == null || destination == null) {
                continue;
            }

            source = source.trim();
            destination = destination.trim();

            if (source.isEmpty() || destination.isEmpty()) {
                continue;
            }

            graph.putIfAbsent(source, new TreeSet<>());
            graph.putIfAbsent(destination, new TreeSet<>());

            graph.get(source).add(destination);
            graph.get(destination).add(source);

            String first = source.compareTo(destination) <= 0 ? source : destination;
            String second = source.compareTo(destination) <= 0 ? destination : source;

            uniqueEdges.add(first + "|" + second);
        }

        totalEdges = uniqueEdges.size();

        calculateComponents();
        updateSelector();
        updateStatistics();

        graphCanvas.revalidate();
        graphCanvas.repaint();
    }

    private void calculateComponents() {

        Set<String> visited = new HashSet<>();

        for (String start : graph.keySet()) {

            if (visited.contains(start)) {
                continue;
            }

            List<String> component = new ArrayList<>();
            Queue<String> queue = new LinkedList<>();

            queue.add(start);
            visited.add(start);

            while (!queue.isEmpty()) {

                String current = queue.poll();
                component.add(current);

                for (String neighbour : graph.get(current)) {
                    if (!visited.contains(neighbour)) {
                        visited.add(neighbour);
                        queue.add(neighbour);
                    }
                }
            }

            Collections.sort(component);

            int componentIndex = components.size();
            components.add(component);

            for (String ip : component) {
                componentMap.put(ip, componentIndex);
            }
        }
    }

    private void updateSelector() {

        ipSelector.removeAllItems();
        ipSelector.addItem("Show all IPs");

        for (String ip : graph.keySet()) {
            ipSelector.addItem(ip);
        }

        ipSelector.setSelectedIndex(0);
        selectedIP = null;

        selectionLabel.setText(
            graph.isEmpty()
                ? "No network connections available."
                : "Showing all network connections."
        );
    }

    private void updateStatistics() {

        int isolated = 0;

        for (String ip : graph.keySet()) {
            if (graph.get(ip).isEmpty()) {
                isolated++;
            }
        }

        statsLabel.setText(
            "Unique IPs: " + graph.size()
            + "    |    Connections: " + totalEdges
            + "    |    Components: " + components.size()
            + "    |    Isolated IPs: " + isolated
        );
    }

    private class GraphCanvas extends JPanel {

        private final Map<String, Point2D.Double> positions = new HashMap<>();

        GraphCanvas() {
            setBackground(background);
            setPreferredSize(new Dimension(1100, 650));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            positions.clear();

            if (components.isEmpty()) {
                g.setColor(mutedColor);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                g.drawString("Upload a CSV dataset to display network topology.", 35, 45);
                g.dispose();
                return;
            }

            int columns = Math.max(1, Math.min(3, (int) Math.ceil(Math.sqrt(components.size()))));
            int rows = (int) Math.ceil(components.size() / (double) columns);

            int cellWidth = Math.max(300, getWidth() / columns);
            int cellHeight = Math.max(270, getHeight() / Math.max(1, rows));

            setPreferredSize(new Dimension(
                columns * cellWidth,
                Math.max(650, rows * cellHeight)
            ));

            // Calculate a position for every IP.
            for (int c = 0; c < components.size(); c++) {

                List<String> component = components.get(c);

                int gridX = c % columns;
                int gridY = c / columns;

                double centerX = gridX * cellWidth + cellWidth / 2.0;
                double centerY = gridY * cellHeight + cellHeight / 2.0 + 10;

                double radius = Math.min(
                    105,
                    Math.max(35, 24 + component.size() * 7)
                );

                for (int i = 0; i < component.size(); i++) {

                    double angle = component.size() == 1
                        ? 0
                        : (2 * Math.PI * i / component.size()) - Math.PI / 2;

                    double x = centerX + radius * Math.cos(angle);
                    double y = centerY + radius * Math.sin(angle);

                    positions.put(component.get(i), new Point2D.Double(x, y));
                }

                g.setColor(new Color(38, 52, 74));
                g.setStroke(new BasicStroke(1.2f));
                g.drawRoundRect(
                    gridX * cellWidth + 12,
                    gridY * cellHeight + 12,
                    cellWidth - 24,
                    cellHeight - 24,
                    22,
                    22
                );

                g.setColor(mutedColor);
                g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g.drawString(
                    "COMPONENT " + (c + 1) + "  •  " + component.size() + " IP(s)",
                    gridX * cellWidth + 25,
                    gridY * cellHeight + 34
                );
            }

            // Draw actual connections.
            for (String source : graph.keySet()) {

                Point2D.Double p1 = positions.get(source);

                if (p1 == null) continue;

                for (String destination : graph.get(source)) {

                    if (source.compareTo(destination) >= 0) continue;

                    Point2D.Double p2 = positions.get(destination);

                    if (p2 == null) continue;

                    boolean highlighted = selectedIP != null
                        && componentMap.get(source).equals(componentMap.get(selectedIP));

                    g.setColor(highlighted
                        ? new Color(74, 222, 128, 190)
                        : new Color(100, 116, 139, 115));

                    g.setStroke(new BasicStroke(highlighted ? 2.2f : 1.2f));

                    g.drawLine(
                        (int) p1.x, (int) p1.y,
                        (int) p2.x, (int) p2.y
                    );
                }
            }

            // Draw IP nodes.
            for (String ip : graph.keySet()) {

                Point2D.Double point = positions.get(ip);

                if (point == null) continue;

                boolean isolated = graph.get(ip).isEmpty();

                boolean highlighted = selectedIP != null
                    && componentMap.get(ip).equals(componentMap.get(selectedIP));

                Color nodeColor;

                if (isolated) {
                    nodeColor = orangeColor;
                } else if (highlighted) {
                    nodeColor = greenColor;
                } else {
                    nodeColor = accent;
                }

                int nodeSize = graph.size() > 50 ? 12 : 16;

                g.setColor(new Color(
                    nodeColor.getRed(),
                    nodeColor.getGreen(),
                    nodeColor.getBlue(),
                    45
                ));

                g.fillOval(
                    (int) point.x - nodeSize,
                    (int) point.y - nodeSize,
                    nodeSize * 2,
                    nodeSize * 2
                );

                g.setColor(nodeColor);
                g.fillOval(
                    (int) point.x - nodeSize / 2,
                    (int) point.y - nodeSize / 2,
                    nodeSize,
                    nodeSize
                );

                g.setColor(textColor);
                g.setFont(new Font("Consolas", Font.PLAIN,
                    graph.size() > 40 ? 9 : 10));

                FontMetrics fm = g.getFontMetrics();

                int labelX = (int) point.x - fm.stringWidth(ip) / 2;
                int labelY = (int) point.y + nodeSize + 14;

                g.drawString(ip, labelX, labelY);
            }

            g.dispose();
        }
    }
}
