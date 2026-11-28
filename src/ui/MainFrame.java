package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import model.NetworkRecord;
import model.IPStatistics;
import model.ThreatAlert;

import services.CSVLoader;
import services.TrafficAnalyzer;
import services.ThreatDetector;
import services.ThreatRanker;
import services.GraphAnalyzer;

import structures.CustomQueue;
import structures.CustomHashMap;
import structures.CustomGraph;

public class MainFrame extends JFrame {

    // ================= THEME =================

    private final Color background = new Color(15, 23, 42);
    private final Color panelColor = new Color(30, 41, 59);
    private final Color panelLight = new Color(38, 52, 74);
    private final Color accent = new Color(34, 211, 238);
    private final Color textColor = new Color(226, 232, 240);
    private final Color mutedColor = new Color(148, 163, 184);
    private final Color greenColor = new Color(74, 222, 128);
    private final Color redColor = new Color(248, 113, 113);
    private final Color orangeColor = new Color(251, 191, 36);

    private JTabbedPane tabs;
    private String loadedFilePath;
    private NetworkTopologyPanel topologyPanel;

    // Dashboard values
    private JLabel fileLabel;
    private JLabel recordsValue;
    private JLabel rejectedValue;
    private JLabel uniqueIPsValue;
    private JLabel totalBytesValue;
    private JLabel avgLatencyValue;
    private JLabel allowedValue;
    private JLabel deniedValue;
    private JPanel protocolChartPanel;
    private JPanel topSourcesPanel;
    private JLabel dashboardStatus;

    // Analysis components are fields so they can refresh after a new upload.
    private DefaultTableModel ipTableModel;
    private DefaultTableModel threatTableModel;
    private JLabel threatStatus;

    private JTextField explorerStartField;
    private JTextArea bfsArea;
    private JTextArea dfsArea;
    private JLabel explorerStatus;

    private JTextField shortestSourceField;
    private JTextField shortestDestinationField;
    private JTextArea shortestResultArea;
    private JLabel shortestStatus;

    public MainFrame() {
        setTitle("NetGuard | Network Security Analyzer");
        setSize(1250, 800);
        setMinimumSize(new Dimension(1050, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(background);

        createHeader();
        createNavigation();
        createFooter();
    }

    // ================= HEADER =================

    private void createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(panelColor);
        header.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));

        JLabel title = new JLabel("NETGUARD");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(accent);

        JLabel subtitle = new JLabel(
            "Network Traffic Analyzer  |  Threat Detection Simulator"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(mutedColor);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 3));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        JLabel version = new JLabel("SECURITY ANALYTICS");
        version.setFont(new Font("Segoe UI", Font.BOLD, 11));
        version.setForeground(greenColor);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(version, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    // ================= NAVIGATION =================

    private void createNavigation() {
    tabs = new JTabbedPane();
    tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
    tabs.setBackground(panelColor);

    tabs.addTab("Dashboard", createDashboard());
    tabs.addTab("IP Intelligence", createIPIntelligence());
    tabs.addTab("Threat Monitoring", createThreatMonitoring());
    tabs.addTab("Network Explorer", createNetworkExplorer());
    tabs.addTab("Shortest Path", createShortestPath());

    topologyPanel = new NetworkTopologyPanel(
        background,
        panelColor,
        accent,
        textColor,
        mutedColor
    );

    tabs.addTab("Network Topology", topologyPanel);

    add(tabs, BorderLayout.CENTER);
    }
    // ================= DASHBOARD =================

    private JPanel createDashboard() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(background);
        content.setBorder(BorderFactory.createEmptyBorder(25, 30, 28, 30));

        JPanel headingRow = new JPanel(new BorderLayout(15, 8));
        headingRow.setOpaque(false);
        headingRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Network Overview");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heading.setForeground(textColor);

        JLabel description = new JLabel(
            "A live snapshot of the network activity in your selected dataset."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(mutedColor);

        headingText.add(heading);
        headingText.add(Box.createVerticalStrut(5));
        headingText.add(description);

        JButton uploadButton = createPrimaryButton("+  Upload CSV Dataset");
        uploadButton.addActionListener(e -> loadCSV());

        headingRow.add(headingText, BorderLayout.WEST);
        headingRow.add(uploadButton, BorderLayout.EAST);
        content.add(headingRow);
        content.add(Box.createVerticalStrut(20));

        JPanel selectedDataset = createCardPanel();
        selectedDataset.setLayout(new BorderLayout(12, 4));
        selectedDataset.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedDataset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JLabel datasetCaption = new JLabel("CURRENT DATASET");
        datasetCaption.setFont(new Font("Segoe UI", Font.BOLD, 10));
        datasetCaption.setForeground(accent);

        fileLabel = new JLabel("No dataset selected — upload a CSV to begin");
        fileLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        fileLabel.setForeground(textColor);

        JPanel datasetText = new JPanel();
        datasetText.setOpaque(false);
        datasetText.setLayout(new BoxLayout(datasetText, BoxLayout.Y_AXIS));
        datasetText.add(datasetCaption);
        datasetText.add(Box.createVerticalStrut(6));
        datasetText.add(fileLabel);
        selectedDataset.add(datasetText, BorderLayout.CENTER);
        content.add(selectedDataset);
        content.add(Box.createVerticalStrut(18));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        recordsValue = new JLabel("—");
        uniqueIPsValue = new JLabel("—");
        totalBytesValue = new JLabel("—");
        avgLatencyValue = new JLabel("—");

        kpiGrid.add(createKpiCard("TOTAL CONNECTIONS", recordsValue, accent, "Records in dataset"));
        kpiGrid.add(createKpiCard("UNIQUE IP ADDRESSES", uniqueIPsValue, new Color(167, 139, 250), "Source + destination"));
        kpiGrid.add(createKpiCard("TOTAL DATA TRANSFERRED", totalBytesValue, new Color(96, 165, 250), "Combined bytes"));
        kpiGrid.add(createKpiCard("AVERAGE LATENCY", avgLatencyValue, orangeColor, "Across all records"));

        content.add(kpiGrid);
        content.add(Box.createVerticalStrut(18));

        JPanel lowerGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        lowerGrid.setOpaque(false);
        lowerGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        lowerGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 245));

        JPanel trafficCard = createCardPanel();
        trafficCard.setLayout(new BoxLayout(trafficCard, BoxLayout.Y_AXIS));
        JLabel trafficTitle = createCardHeading("TRAFFIC ACTIONS");
        trafficCard.add(trafficTitle);
        trafficCard.add(Box.createVerticalStrut(15));

        allowedValue = new JLabel("Allowed: —");
        allowedValue.setFont(new Font("Segoe UI", Font.BOLD, 13));
        allowedValue.setForeground(greenColor);
        deniedValue = new JLabel("Denied: —");
        deniedValue.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deniedValue.setForeground(redColor);

        JProgressBar allowedBar = createProgressBar(greenColor);
        JProgressBar deniedBar = createProgressBar(redColor);
        // Store progress bars as client properties so refresh can update them.
        trafficCard.putClientProperty("allowedBar", allowedBar);
        trafficCard.putClientProperty("deniedBar", deniedBar);

        trafficCard.add(allowedValue);
        trafficCard.add(Box.createVerticalStrut(5));
        trafficCard.add(allowedBar);
        trafficCard.add(Box.createVerticalStrut(14));
        trafficCard.add(deniedValue);
        trafficCard.add(Box.createVerticalStrut(5));
        trafficCard.add(deniedBar);
        trafficCard.add(Box.createVerticalStrut(8));

        JPanel protocolCard = createCardPanel();
        protocolCard.setLayout(new BorderLayout(0, 12));
        protocolCard.add(createCardHeading("PROTOCOL DISTRIBUTION"), BorderLayout.NORTH);
        protocolChartPanel = new JPanel();
        protocolChartPanel.setOpaque(false);
        protocolChartPanel.setLayout(new BoxLayout(protocolChartPanel, BoxLayout.Y_AXIS));
        protocolChartPanel.add(createMutedLabel("Upload a dataset to view protocol usage."));
        protocolCard.add(protocolChartPanel, BorderLayout.CENTER);

        lowerGrid.add(trafficCard);
        lowerGrid.add(protocolCard);
        content.add(lowerGrid);
        content.add(Box.createVerticalStrut(18));

        JPanel bottomGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomGrid.setOpaque(false);
        bottomGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 185));

        JPanel sourceCard = createCardPanel();
        sourceCard.setLayout(new BorderLayout(0, 10));
        sourceCard.add(createCardHeading("TOP SOURCE IPs"), BorderLayout.NORTH);
        topSourcesPanel = new JPanel();
        topSourcesPanel.setOpaque(false);
        topSourcesPanel.setLayout(new BoxLayout(topSourcesPanel, BoxLayout.Y_AXIS));
        topSourcesPanel.add(createMutedLabel("No source IP data yet."));
        sourceCard.add(topSourcesPanel, BorderLayout.CENTER);

        JPanel qualityCard = createCardPanel();
        qualityCard.setLayout(new BoxLayout(qualityCard, BoxLayout.Y_AXIS));
        qualityCard.add(createCardHeading("DATASET HEALTH"));
        qualityCard.add(Box.createVerticalStrut(15));
        rejectedValue = new JLabel("Rejected rows: —");
        rejectedValue.setFont(new Font("Segoe UI", Font.BOLD, 15));
        rejectedValue.setForeground(orangeColor);
        JLabel qualityInfo = new JLabel("Rows that could not be parsed from the CSV.");
        qualityInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        qualityInfo.setForeground(mutedColor);
        qualityCard.add(rejectedValue);
        qualityCard.add(Box.createVerticalStrut(7));
        qualityCard.add(qualityInfo);

        bottomGrid.add(sourceCard);
        bottomGrid.add(qualityCard);
        content.add(bottomGrid);
        content.add(Box.createVerticalStrut(15));

        dashboardStatus = new JLabel("●  System ready — waiting for a dataset");
        dashboardStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dashboardStatus.setForeground(greenColor);
        dashboardStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(dashboardStatus);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(background);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(background);
        page.add(scrollPane, BorderLayout.CENTER);
        return page;
    }

    private JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(panelColor);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85)),
            BorderFactory.createEmptyBorder(16, 17, 16, 17)
        ));
        return panel;
    }

    private JLabel createCardHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(accent);
        return label;
    }

    private JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(mutedColor);
        return label;
    }

    private JPanel createKpiCard(String title, JLabel value, Color valueColor, String hint) {
        JPanel card = createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLabel.setForeground(mutedColor);
        value.setFont(new Font("Segoe UI", Font.BOLD, 24));
        value.setForeground(valueColor);
        JLabel hintLabel = new JLabel(hint);
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        hintLabel.setForeground(mutedColor);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(9));
        card.add(value);
        card.add(Box.createVerticalStrut(4));
        card.add(hintLabel);
        return card;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(accent);
        button.setForeground(new Color(8, 20, 32));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 17, 11, 17));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JProgressBar createProgressBar(Color color) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(0);
        bar.setStringPainted(false);
        bar.setForeground(color);
        bar.setBackground(new Color(51, 65, 85));
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 12));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        return bar;
    }

    // ================= CSV LOADING + REFRESH =================

    private void loadCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Network Traffic CSV");

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            JOptionPane.showMessageDialog(
                this, "Please select a CSV file.", "Invalid File",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            CSVLoader loader = new CSVLoader();
            CustomQueue<NetworkRecord> records = loader.load(file.getAbsolutePath());

            // Only replace the active dataset after the new CSV loads successfully.
            loadedFilePath = file.getAbsolutePath();
            int totalRecords = records.size();
            int rejectedRows = loader.getRejectedRows();

            updateDashboard(file, totalRecords, rejectedRows);
            refreshAllAnalysisViews();

            dashboardStatus.setText(
                "●  Dataset loaded and all available analysis views refreshed"
            );
            dashboardStatus.setForeground(greenColor);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load dataset: " + ex.getMessage(),
                "Loading Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private CustomQueue<NetworkRecord> loadCurrentRecords() throws Exception {
        if (loadedFilePath == null) {
            throw new IllegalStateException("No dataset loaded.");
        }
        CSVLoader loader = new CSVLoader();
        return loader.load(loadedFilePath);
    }

    private void updateDashboard(File file, int totalRecords, int rejectedRows) throws Exception {
        fileLabel.setText(file.getName());
        recordsValue.setText(String.valueOf(totalRecords));
        rejectedValue.setText("Rejected rows: " + rejectedRows);

        CustomQueue<NetworkRecord> records = loadCurrentRecords();
        Set<String> uniqueIPs = new HashSet<>();
        Map<String, Integer> protocols = new HashMap<>();
        Map<String, Integer> sourceCounts = new HashMap<>();
        long totalBytes = 0;
        long allowed = 0;
        long denied = 0;
        double totalLatency = 0;
        int count = 0;

        while (!records.isEmpty()) {
            NetworkRecord record = records.dequeue();
            String source = record.getSourceIP();
            String destination = record.getDestinationIP();
            String protocol = record.getProtocol();
            String action = record.getAction();

            uniqueIPs.add(source);
            uniqueIPs.add(destination);
            sourceCounts.put(source, sourceCounts.getOrDefault(source, 0) + 1);
            protocols.put(protocol == null ? "UNKNOWN" : protocol.toUpperCase(),
                protocols.getOrDefault(protocol == null ? "UNKNOWN" : protocol.toUpperCase(), 0) + 1);

            totalBytes += record.getBytes();
            totalLatency += record.getLatency();
            count++;

            if (action != null && action.equalsIgnoreCase("ALLOW")) {
                allowed++;
            } else if (action != null && action.equalsIgnoreCase("DENY")) {
                denied++;
            }
        }

        uniqueIPsValue.setText(String.valueOf(uniqueIPs.size()));
        totalBytesValue.setText(formatBytes(totalBytes));
        avgLatencyValue.setText(count == 0 ? "0 ms" : String.format("%.2f ms", totalLatency / count));
        allowedValue.setText("Allowed: " + allowed);
        deniedValue.setText("Denied: " + denied);

        int totalActions = (int) (allowed + denied);
        int allowedPercent = totalActions == 0 ? 0 : (int) Math.round(allowed * 100.0 / totalActions);
        int deniedPercent = totalActions == 0 ? 0 : (int) Math.round(denied * 100.0 / totalActions);

        // The action bars are the first two progress bars in the traffic card.
        JPanel trafficCard = (JPanel) ((JPanel) allowedValue.getParent());
        JProgressBar allowedBar = (JProgressBar) trafficCard.getClientProperty("allowedBar");
        JProgressBar deniedBar = (JProgressBar) trafficCard.getClientProperty("deniedBar");
        if (allowedBar != null) allowedBar.setValue(allowedPercent);
        if (deniedBar != null) deniedBar.setValue(deniedPercent);

        updateProtocolChart(protocols, count);
        updateTopSources(sourceCounts);
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024L * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    private void updateProtocolChart(Map<String, Integer> protocols, int total) {
        protocolChartPanel.removeAll();
        if (protocols.isEmpty()) {
            protocolChartPanel.add(createMutedLabel("No protocol data available."));
            protocolChartPanel.revalidate();
            protocolChartPanel.repaint();
            return;
        }

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(protocols.entrySet());
        Collections.sort(entries, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
        Color[] colors = {accent, new Color(167, 139, 250), new Color(96, 165, 250), orangeColor};
        int index = 0;
        for (Map.Entry<String, Integer> entry : entries) {
            int percent = total == 0 ? 0 : (int) Math.round(entry.getValue() * 100.0 / total);
            JPanel row = new JPanel(new BorderLayout(10, 4));
            row.setOpaque(false);
            JLabel name = new JLabel(entry.getKey() + "  •  " + entry.getValue());
            name.setFont(new Font("Segoe UI", Font.BOLD, 11));
            name.setForeground(textColor);
            JLabel percentage = new JLabel(percent + "%");
            percentage.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            percentage.setForeground(mutedColor);
            JProgressBar bar = createProgressBar(colors[index % colors.length]);
            bar.setValue(percent);
            JPanel barAndPercent = new JPanel(new BorderLayout(8, 0));
            barAndPercent.setOpaque(false);
            barAndPercent.add(bar, BorderLayout.CENTER);
            barAndPercent.add(percentage, BorderLayout.EAST);
            row.add(name, BorderLayout.NORTH);
            row.add(barAndPercent, BorderLayout.CENTER);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            protocolChartPanel.add(row);
            protocolChartPanel.add(Box.createVerticalStrut(7));
            index++;
        }
        protocolChartPanel.revalidate();
        protocolChartPanel.repaint();
    }

    private void updateTopSources(Map<String, Integer> sourceCounts) {
        topSourcesPanel.removeAll();
        if (sourceCounts.isEmpty()) {
            topSourcesPanel.add(createMutedLabel("No source IP data available."));
            topSourcesPanel.revalidate();
            topSourcesPanel.repaint();
            return;
        }

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(sourceCounts.entrySet());
        Collections.sort(entries, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
        int limit = Math.min(4, entries.size());
        for (int i = 0; i < limit; i++) {
            Map.Entry<String, Integer> entry = entries.get(i);
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            JLabel ip = new JLabel((i + 1) + ".  " + entry.getKey());
            ip.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            ip.setForeground(textColor);
            JLabel count = new JLabel(entry.getValue() + " connections");
            count.setFont(new Font("Segoe UI", Font.BOLD, 11));
            count.setForeground(accent);
            row.add(ip, BorderLayout.WEST);
            row.add(count, BorderLayout.EAST);
            topSourcesPanel.add(row);
            topSourcesPanel.add(Box.createVerticalStrut(8));
        }
        topSourcesPanel.revalidate();
        topSourcesPanel.repaint();
    }

    private void refreshAllAnalysisViews() {
    refreshIPIntelligence(false);
    refreshThreatMonitoring(false);
    refreshNetworkExplorer(false);
    refreshShortestPath(false);
    refreshNetworkTopology();
    }

    private void refreshNetworkTopology() {
    if (loadedFilePath == null || topologyPanel == null) {
        return;
    }

    try {
        CustomQueue<NetworkRecord> records = loadCurrentRecords();
        topologyPanel.loadTopology(records);
    } catch (Exception ex) {
        showError("Network topology update failed: " + ex.getMessage());
    }
    }

    // ================= IP INTELLIGENCE =================

    private JPanel createIPIntelligence() {
        JPanel page = new JPanel(new BorderLayout(15, 20));
        page.setBackground(background);
        page.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("IP INTELLIGENCE");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(accent);

        JButton analyzeButton = createPrimaryButton("Refresh Analysis");
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(analyzeButton, BorderLayout.EAST);

        String[] columns = {"Source IP", "Connections", "Total Bytes", "Destinations", "Ports", "Allowed", "Denied", "Avg Latency"};
        ipTableModel = createReadOnlyModel(columns);
        JTable table = styleTable(new JTable(ipTableModel));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(background);
        page.add(top, BorderLayout.NORTH);
        page.add(scrollPane, BorderLayout.CENTER);

        analyzeButton.addActionListener(e -> refreshIPIntelligence(true));
        return page;
    }

    private void refreshIPIntelligence(boolean showMessage) {
        if (loadedFilePath == null || ipTableModel == null) return;
        try {
            CustomQueue<NetworkRecord> records = loadCurrentRecords();
            TrafficAnalyzer analyzer = new TrafficAnalyzer();
            CustomHashMap<String, IPStatistics> results = analyzer.analyze(records);

            ipTableModel.setRowCount(0);
            ArrayList<String> ips = results.getKeys();
            for (String ip : ips) {
                IPStatistics stats = results.get(ip);
                ipTableModel.addRow(new Object[] {
                    ip,
                    stats.getTotalConnections(),
                    stats.getTotalBytes(),
                    stats.getUniqueDestinations(),
                    stats.getUniquePorts(),
                    stats.getAllowedConnections(),
                    stats.getDeniedConnections(),
                    String.format("%.2f", stats.getAverageLatency())
                });
            }
        } catch (Exception ex) {
            if (showMessage) showError("IP analysis failed: " + ex.getMessage());
        }
    }

    // ================= THREAT MONITORING =================

    private JPanel createThreatMonitoring() {
        JPanel page = new JPanel(new BorderLayout(15, 20));
        page.setBackground(background);
        page.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("THREAT MONITORING");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(accent);

        JButton detectButton = createPrimaryButton("Refresh Threat Scan");
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(detectButton, BorderLayout.EAST);

        String[] columns = {"Rank", "Source IP", "Threat Score", "Severity", "Detection Reason"};
        threatTableModel = createReadOnlyModel(columns);
        JTable table = styleTable(new JTable(threatTableModel));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(background);

        threatStatus = new JLabel("Upload a dataset to automatically scan for suspicious activity.");
        threatStatus.setForeground(mutedColor);
        threatStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(threatStatus, BorderLayout.WEST);

        page.add(top, BorderLayout.NORTH);
        page.add(scrollPane, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        detectButton.addActionListener(e -> refreshThreatMonitoring(true));
        return page;
    }

    private void refreshThreatMonitoring(boolean showMessage) {
        if (loadedFilePath == null || threatTableModel == null) return;
        try {
            CustomQueue<NetworkRecord> records = loadCurrentRecords();
            TrafficAnalyzer analyzer = new TrafficAnalyzer();
            CustomHashMap<String, IPStatistics> ipData = analyzer.analyze(records);

            ThreatDetector detector = new ThreatDetector();
            ArrayList<ThreatAlert> alerts = detector.detect(ipData);
            ThreatRanker ranker = new ThreatRanker();
            ArrayList<ThreatAlert> rankedAlerts = ranker.getRankedThreats(alerts);

            threatTableModel.setRowCount(0);
            int rank = 1;
            for (ThreatAlert alert : rankedAlerts) {
                threatTableModel.addRow(new Object[] {
                    rank++, alert.getIpAddress(), alert.getThreatScore(),
                    alert.getSeverity(), alert.getReason()
                });
            }

            if (rankedAlerts.isEmpty()) {
                threatStatus.setText("No suspicious activity detected in the selected dataset.");
            } else {
                threatStatus.setText("Scan complete: " + rankedAlerts.size() + " suspicious IP(s) detected.");
            }
        } catch (Exception ex) {
            if (showMessage) showError("Threat analysis failed: " + ex.getMessage());
        }
    }

    // ================= NETWORK EXPLORER =================

    private JPanel createNetworkExplorer() {
        JPanel page = new JPanel(new BorderLayout(15, 20));
        page.setBackground(background);
        page.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("NETWORK EXPLORER");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(accent);

        JLabel startLabel = new JLabel("Starting IP:");
        styleInputLabel(startLabel);
        explorerStartField = createIPInputField();

        JButton exploreButton = createPrimaryButton("Run BFS & DFS");
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);
        controls.add(startLabel);
        controls.add(explorerStartField);
        controls.add(exploreButton);

        JPanel top = new JPanel(new BorderLayout(10, 15));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(controls, BorderLayout.SOUTH);

        bfsArea = createTraversalArea();
        dfsArea = createTraversalArea();
        JPanel bfsPanel = createTraversalPanel("BREADTH-FIRST SEARCH (BFS)", bfsArea);
        JPanel dfsPanel = createTraversalPanel("DEPTH-FIRST SEARCH (DFS)", dfsArea);

        JSplitPane resultsPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, bfsPanel, dfsPanel);
        resultsPane.setResizeWeight(0.5);
        resultsPane.setBorder(null);
        resultsPane.setOpaque(false);
        resultsPane.setBackground(background);

        explorerStatus = new JLabel("Enter a starting IP to explore the network.");
        explorerStatus.setForeground(mutedColor);
        explorerStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(explorerStatus, BorderLayout.WEST);

        page.add(top, BorderLayout.NORTH);
        page.add(resultsPane, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        exploreButton.addActionListener(e -> refreshNetworkExplorer(true));
        return page;
    }

    private void refreshNetworkExplorer(boolean showMessage) {
        if (loadedFilePath == null || explorerStartField == null) return;
        String startIP = explorerStartField.getText().trim();
        if (startIP.isEmpty()) {
            bfsArea.setText("Enter a starting IP address to run BFS.");
            dfsArea.setText("Enter a starting IP address to run DFS.");
            explorerStatus.setText("Dataset refreshed. Enter a starting IP to explore the updated network.");
            return;
        }

        try {
            CustomQueue<NetworkRecord> records = loadCurrentRecords();
            GraphAnalyzer graphAnalyzer = new GraphAnalyzer();
            CustomGraph graph = graphAnalyzer.buildGraph(records);

            if (!graph.containsVertex(startIP)) {
                bfsArea.setText("Starting IP was not found in the current dataset.");
                dfsArea.setText("Starting IP was not found in the current dataset.");
                explorerStatus.setText("The entered starting IP does not exist in the current dataset.");
                if (showMessage) {
                    JOptionPane.showMessageDialog(this,
                        "The entered IP was not found in the current dataset.",
                        "IP Not Found", JOptionPane.WARNING_MESSAGE);
                }
                return;
            }

            bfsArea.setText(captureTraversalOutput(graph, startIP, true));
            dfsArea.setText(captureTraversalOutput(graph, startIP, false));
            explorerStatus.setText("Network exploration refreshed for: " + startIP);
        } catch (Exception ex) {
            if (showMessage) showError("Network exploration failed: " + ex.getMessage());
        }
    }

    private JTextArea createTraversalArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Consolas", Font.PLAIN, 14));
        area.setBackground(panelColor);
        area.setForeground(textColor);
        area.setCaretColor(accent);
        area.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        return area;
    }

    private JPanel createTraversalPanel(String title, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(background);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(accent);
        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        scrollPane.getViewport().setBackground(panelColor);
        panel.add(label, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private String captureTraversalOutput(CustomGraph graph, String startIP, boolean breadthFirst) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (PrintStream capture = new PrintStream(output)) {
            System.setOut(capture);
            if (breadthFirst) graph.BFS(startIP);
            else graph.DFS(startIP);
            capture.flush();
        } finally {
            System.setOut(originalOut);
        }
        return output.toString();
    }

    // ================= SHORTEST PATH =================

    private JPanel createShortestPath() {
        JPanel page = new JPanel(new BorderLayout(15, 20));
        page.setBackground(background);
        page.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("SHORTEST PATH FINDER");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(accent);

        JLabel description = new JLabel(
            "Find the minimum-latency route between two network IPs using Dijkstra's algorithm."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(mutedColor);

        JLabel sourceLabel = new JLabel("Source IP:");
        styleInputLabel(sourceLabel);
        shortestSourceField = createIPInputField();
        shortestSourceField.setToolTipText("Enter the starting IP address");

        JLabel destinationLabel = new JLabel("Destination IP:");
        styleInputLabel(destinationLabel);
        shortestDestinationField = createIPInputField();
        shortestDestinationField.setToolTipText("Enter the target IP address");

        JButton findButton = createPrimaryButton("Find Shortest Path");
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controls.setOpaque(false);
        controls.add(sourceLabel);
        controls.add(shortestSourceField);
        controls.add(destinationLabel);
        controls.add(shortestDestinationField);
        controls.add(findButton);

        JPanel top = new JPanel(new BorderLayout(5, 12));
        top.setOpaque(false);
        JPanel topContent = new JPanel();
        topContent.setLayout(new BoxLayout(topContent, BoxLayout.Y_AXIS));
        topContent.setOpaque(false);
        topContent.add(heading);
        topContent.add(Box.createVerticalStrut(7));
        topContent.add(description);
        topContent.add(Box.createVerticalStrut(10));
        topContent.add(controls);
        top.add(topContent, BorderLayout.CENTER);

        shortestResultArea = createTraversalArea();
        shortestResultArea.setText(
            "SHORTEST PATH RESULTS\n\nEnter a source IP and destination IP, then click Find Shortest Path."
        );
        JPanel resultPanel = createTraversalPanel("DIJKSTRA ROUTE ANALYSIS", shortestResultArea);

        shortestStatus = new JLabel("Enter both IP addresses to begin.");
        shortestStatus.setForeground(mutedColor);
        shortestStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(shortestStatus, BorderLayout.WEST);

        page.add(top, BorderLayout.NORTH);
        page.add(resultPanel, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        findButton.addActionListener(e -> refreshShortestPath(true));
        return page;
    }

    private void refreshShortestPath(boolean showMessage) {
        if (loadedFilePath == null || shortestSourceField == null) return;
        String sourceIP = shortestSourceField.getText().trim();
        String destinationIP = shortestDestinationField.getText().trim();

        if (sourceIP.isEmpty() || destinationIP.isEmpty()) {
            shortestResultArea.setText(
                "SHORTEST PATH RESULTS\n\nEnter both source and destination IP addresses to calculate a route."
            );
            shortestStatus.setText("Dataset refreshed. Enter both IPs to run Dijkstra on the updated network.");
            return;
        }

        try {
            CustomQueue<NetworkRecord> records = loadCurrentRecords();
            GraphAnalyzer graphAnalyzer = new GraphAnalyzer();
            graphAnalyzer.buildWeightedGraph(records);
            String result = captureShortestPathOutput(graphAnalyzer, sourceIP, destinationIP);
            shortestResultArea.setText(result);
            shortestResultArea.setCaretPosition(0);

            if (result.contains("No path exists")) {
                shortestStatus.setText("No route exists between the selected IP addresses in this dataset.");
            } else if (result.contains("not found")) {
                shortestStatus.setText("One or both IP addresses are not present in the current dataset.");
                if (showMessage) {
                    JOptionPane.showMessageDialog(this,
                        "One or both IP addresses were not found in the dataset.",
                        "IP Not Found", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                shortestStatus.setText("Shortest path refreshed successfully using the current dataset.");
            }
        } catch (Exception ex) {
            if (showMessage) showError("Shortest path analysis failed: " + ex.getMessage());
        }
    }

    private String captureShortestPathOutput(GraphAnalyzer graphAnalyzer, String sourceIP, String destinationIP) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try (PrintStream capture = new PrintStream(output)) {
            System.setOut(capture);
            graphAnalyzer.findShortestPath(sourceIP, destinationIP);
            capture.flush();
        } finally {
            System.setOut(originalOut);
        }
        return output.toString();
    }

    // ================= SHARED COMPONENTS =================

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable styleTable(JTable table) {
        table.setRowHeight(33);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(panelColor);
        table.getTableHeader().setForeground(accent);
        table.getTableHeader().setReorderingAllowed(false);
        table.setBackground(panelColor);
        table.setForeground(textColor);
        table.setGridColor(new Color(51, 65, 85));
        table.setSelectionBackground(new Color(22, 78, 99));
        table.setSelectionForeground(Color.WHITE);
        return table;
    }

    private JTextField createIPInputField() {
        JTextField field = new JTextField(14);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(panelColor);
        field.setForeground(textColor);
        field.setCaretColor(accent);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private void styleInputLabel(JLabel label) {
        label.setForeground(textColor);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Analysis Error", JOptionPane.ERROR_MESSAGE);
    }

    // ================= FOOTER =================

    private void createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(panelColor);
        footer.setBorder(BorderFactory.createEmptyBorder(11, 25, 11, 25));

        JLabel status = new JLabel("● SYSTEM READY");
        status.setFont(new Font("Segoe UI", Font.BOLD, 11));
        status.setForeground(greenColor);

        JLabel version = new JLabel("NETGUARD v1.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(mutedColor);

        footer.add(status, BorderLayout.WEST);
        footer.add(version, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }
}
