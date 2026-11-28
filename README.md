# 🛡️ NetGuard — Network Traffic Analyzer & Threat Detection System

NetGuard is a Java-based desktop application designed to analyze network traffic logs, identify potentially suspicious activity, and visualize communication patterns between IP addresses.

Built using **Java Swing and custom Data Structures & Algorithms**, NetGuard demonstrates how fundamental DSA concepts can be applied to a practical network monitoring scenario.

---

## 🚀 Features

### 1. CSV Dataset Loader
- Import network traffic logs through CSV files.
- Parse and process network records.
- Analyze uploaded datasets dynamically.

### 2. IP Intelligence
- Generate statistics for individual source IP addresses.
- Analyze traffic activity and network behavior.
- Display IP-related information in a structured table.

### 3. Threat Monitoring
- Detect potentially suspicious network activity.
- Calculate threat scores and assign severity levels.
- Rank IP addresses based on threat scores.
- Display reasons associated with detected threats.

### 4. Network Explorer
- Explore connections between IP addresses.
- Perform **Breadth-First Search (BFS)**.
- Perform **Depth-First Search (DFS)**.
- Identify reachable devices from a selected starting IP.

### 5. Shortest Path Finder
- Find the shortest path between two IP addresses.
- Implement **Dijkstra's Algorithm**.
- Consider network latency as the path weight.

### 6. Network Topology Visualization
- Visualize relationships between network devices.
- Identify connected components.
- Detect isolated IP addresses.
- Highlight connected network clusters.
- Display network statistics such as unique IPs and connections.

---

## 🧠 Data Structures & Algorithms Used

| Concept | Application in NetGuard |
|---|---|
| Custom HashMap | Efficient IP-based data storage and lookup |
| Custom HashSet | Maintaining unique IP addresses |
| Queue | BFS traversal |
| Stack | DFS traversal |
| Graph | Representing network connections |
| Min Heap | Priority-based processing |
| Dijkstra's Algorithm | Shortest path calculation |
| Connected Components | Network segmentation and isolation analysis |

NetGuard also uses graph traversal and sorting techniques to analyze network relationships and rank potential threats.

---

## 🛠️ Tech Stack

- **Language:** Java
- **GUI:** Java Swing
- **Data Processing:** CSV
- **Visualization:** Java AWT and Swing Graphics
- **Development Environment:** Visual Studio Code
- **Version Control:** Git & GitHub

No external Java frameworks are required.

---

## 📂 Project Structure

```text
NetGuard/
│
├── src/
│   ├── app/
│   │   └── Main.java
│   │
│   ├── model/
│   │   ├── NetworkRecord.java
│   │   ├── IPStatistics.java
│   │   └── ThreatAlert.java
│   │
│   ├── structures/
│   │   ├── CustomHashMap.java
│   │   ├── CustomHashSet.java
│   │   ├── CustomQueue.java
│   │   ├── CustomStack.java
│   │   ├── CustomGraph.java
│   │   └── CustomHeap.java
│   │
│   ├── services/
│   │   ├── CSVLoader.java
│   │   ├── TrafficAnalyzer.java
│   │   ├── ThreatDetector.java
│   │   ├── ThreatRanker.java
│   │   └── GraphAnalyzer.java
│   │
│   └── ui/
│       ├── MainFrame.java
│       └── NetworkTopologyPanel.java
│
├── data/
│   └── network_logs.csv
│
└── README.md
```

---

## ⚙️ Installation & Execution

### Prerequisites
- Java Development Kit (JDK 17 or later recommended)
- Visual Studio Code or any Java-compatible IDE
- Git

### 1. Clone the repository

```bash
git clone https://github.com/Aashish-2607/NetGuard.git
```

### 2. Navigate to the project directory

```bash
cd NetGuard
```

### 3. Compile the source files

**Windows PowerShell:**

```powershell
javac -d out src/model/*.java src/structures/*.java src/services/*.java src/ui/*.java src/app/Main.java
```

### 4. Run the application

```powershell
java -cp out app.Main
```

---

## 📊 Dataset Format

NetGuard accepts CSV network traffic logs with the following columns:

| Column | Description |
|---|---|
| timestamp | Time of network activity |
| source_ip | Originating IP address |
| destination_ip | Target IP address |
| source_port | Source port number |
| destination_port | Destination port number |
| protocol | Network protocol (TCP/UDP) |
| bytes | Data transferred |
| action | Traffic action (ALLOW/BLOCK) |
| latency_ms | Network latency in milliseconds |

A sample dataset is available in the `data/` directory.

---

## 🎯 Project Objective

The primary objective of NetGuard is to demonstrate the practical implementation of Data Structures and Algorithms through a network traffic analysis application.

Instead of using only built-in collections, the project incorporates custom implementations of fundamental data structures to understand their working and practical applications.

---

## 🔮 Future Enhancements

- Real-time network traffic monitoring
- Advanced anomaly detection
- Integration with live network packet capture
- Exportable threat analysis reports
- Enhanced network visualization

---
---

*NetGuard — Exploring network security through Data Structures and Algorithms.*
