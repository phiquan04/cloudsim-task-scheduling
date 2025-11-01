package utils;

import org.cloudbus.cloudsim.Cloudlet;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

/**
 * Phân tích và so sánh kết quả của các thuật toán lập lịch
 * FCFS, Round Robin, SJF và PSO - KHÔNG dùng thư viện biểu đồ ngoài
 */
public class ResultAnalyzer {
    
    private List<Cloudlet> fcfsResults;
    private List<Cloudlet> roundRobinResults;
    private List<Cloudlet> sjfResults;
    private List<Cloudlet> psoResults;
    
    private double fcfsMakespan;
    private double rrMakespan;
    private double sjfMakespan;
    private double psoMakespan;
    
    private static final DecimalFormat df = new DecimalFormat("#.##");
    
    public ResultAnalyzer() {
    }
    
    public void setFCFSResults(List<Cloudlet> results, double makespan) {
        this.fcfsResults = results;
        this.fcfsMakespan = makespan;
    }
    
    public void setRoundRobinResults(List<Cloudlet> results, double makespan) {
        this.roundRobinResults = results;
        this.rrMakespan = makespan;
    }
    
    public void setSJFResults(List<Cloudlet> results, double makespan) {
        this.sjfResults = results;
        this.sjfMakespan = makespan;
    }
    
    public void setPSOResults(List<Cloudlet> results, double makespan) {
        this.psoResults = results;
        this.psoMakespan = makespan;
    }
    
    private double calculateAverageProcessingTime(List<Cloudlet> cloudlets) {
        if (cloudlets == null || cloudlets.isEmpty()) return 0;
        
        double totalTime = 0;
        for (Cloudlet cloudlet : cloudlets) {
            totalTime += cloudlet.getActualCPUTime();
        }
        return totalTime / cloudlets.size();
    }
    
    private double calculateThroughput(List<Cloudlet> cloudlets, double makespan) {
        if (cloudlets == null || cloudlets.isEmpty() || makespan == 0) return 0;
        return cloudlets.size() / makespan;
    }
    
    private double calculateAverageDelay(List<Cloudlet> cloudlets) {
        if (cloudlets == null || cloudlets.isEmpty()) return 0;
        
        double totalDelay = 0;
        for (Cloudlet cloudlet : cloudlets) {
            double waitingTime = cloudlet.getExecStartTime() - cloudlet.getSubmissionTime();
            totalDelay += waitingTime;
        }
        return totalDelay / cloudlets.size();
    }
    
    private double calculateAverageTurnaroundTime(List<Cloudlet> cloudlets) {
        if (cloudlets == null || cloudlets.isEmpty()) return 0;
        
        double totalTurnaround = 0;
        for (Cloudlet cloudlet : cloudlets) {
            double turnaroundTime = cloudlet.getFinishTime() - cloudlet.getSubmissionTime();
            totalTurnaround += turnaroundTime;
        }
        return totalTurnaround / cloudlets.size();
    }
    
    public void printComparisonTable() {
        System.out.println("\n" + "=".repeat(120));
        System.out.println("SO SANH KET QUA CAC THUAT TOAN LAP LICH");
        System.out.println("=".repeat(120));
        
        String header = String.format("%-25s | %-15s | %-15s | %-15s | %-15s", 
            "Metrics", "FCFS", "Round Robin", "SJF", "PSO");
        System.out.println(header);
        System.out.println("-".repeat(120));
        
        // Makespan
        System.out.println(String.format("%-25s | %-15s | %-15s | %-15s | %-15s",
            "Makespan (s)",
            df.format(fcfsMakespan),
            df.format(rrMakespan),
            df.format(sjfMakespan),
            df.format(psoMakespan)));
        
        // Average Processing Time
        double fcfsAvgProc = calculateAverageProcessingTime(fcfsResults);
        double rrAvgProc = calculateAverageProcessingTime(roundRobinResults);
        double sjfAvgProc = calculateAverageProcessingTime(sjfResults);
        double psoAvgProc = calculateAverageProcessingTime(psoResults);
        
        System.out.println(String.format("%-25s | %-15s | %-15s | %-15s | %-15s",
            "Avg Processing Time (s)",
            df.format(fcfsAvgProc),
            df.format(rrAvgProc),
            df.format(sjfAvgProc),
            df.format(psoAvgProc)));
        
        // Throughput
        double fcfsThroughput = calculateThroughput(fcfsResults, fcfsMakespan);
        double rrThroughput = calculateThroughput(roundRobinResults, rrMakespan);
        double sjfThroughput = calculateThroughput(sjfResults, sjfMakespan);
        double psoThroughput = calculateThroughput(psoResults, psoMakespan);
        
        System.out.println(String.format("%-25s | %-15s | %-15s | %-15s | %-15s",
            "Throughput (tasks/s)",
            df.format(fcfsThroughput),
            df.format(rrThroughput),
            df.format(sjfThroughput),
            df.format(psoThroughput)));
        
        // Average Delay
        double fcfsAvgDelay = calculateAverageDelay(fcfsResults);
        double rrAvgDelay = calculateAverageDelay(roundRobinResults);
        double sjfAvgDelay = calculateAverageDelay(sjfResults);
        double psoAvgDelay = calculateAverageDelay(psoResults);
        
        System.out.println(String.format("%-25s | %-15s | %-15s | %-15s | %-15s",
            "Avg Waiting Time (s)",
            df.format(fcfsAvgDelay),
            df.format(rrAvgDelay),
            df.format(sjfAvgDelay),
            df.format(psoAvgDelay)));
        
        // Average Turnaround Time
        double fcfsAvgTurnaround = calculateAverageTurnaroundTime(fcfsResults);
        double rrAvgTurnaround = calculateAverageTurnaroundTime(roundRobinResults);
        double sjfAvgTurnaround = calculateAverageTurnaroundTime(sjfResults);
        double psoAvgTurnaround = calculateAverageTurnaroundTime(psoResults);
        
        System.out.println(String.format("%-25s | %-15s | %-15s | %-15s | %-15s",
            "Avg Turnaround Time (s)",
            df.format(fcfsAvgTurnaround),
            df.format(rrAvgTurnaround),
            df.format(sjfAvgTurnaround),
            df.format(psoAvgTurnaround)));
        
        // Number of Tasks
        System.out.println(String.format("%-25s | %-15s | %-15s | %-15s | %-15s",
            "Completed Tasks",
            fcfsResults != null ? fcfsResults.size() : 0,
            roundRobinResults != null ? roundRobinResults.size() : 0,
            sjfResults != null ? sjfResults.size() : 0,
            psoResults != null ? psoResults.size() : 0));
        
        System.out.println("=".repeat(120));
        
        // Xác định thuật toán tốt nhất
        System.out.println("\nPHAN TICH:");
        
        String bestMakespan = "FCFS";
        double minMakespan = fcfsMakespan;
        if (rrMakespan < minMakespan) {
            minMakespan = rrMakespan;
            bestMakespan = "Round Robin";
        }
        if (sjfMakespan < minMakespan) {
            minMakespan = sjfMakespan;
            bestMakespan = "SJF";
        }
        if (psoMakespan < minMakespan) {
            bestMakespan = "PSO";
        }
        System.out.println("- Makespan tot nhat: " + bestMakespan);
        
        String bestThroughput = "FCFS";
        double maxThroughput = fcfsThroughput;
        if (rrThroughput > maxThroughput) {
            maxThroughput = rrThroughput;
            bestThroughput = "Round Robin";
        }
        if (sjfThroughput > maxThroughput) {
            maxThroughput = sjfThroughput;
            bestThroughput = "SJF";
        }
        if (psoThroughput > maxThroughput) {
            bestThroughput = "PSO";
        }
        System.out.println("- Throughput cao nhat: " + bestThroughput);
        
        String bestDelay = "FCFS";
        double minDelay = fcfsAvgDelay;
        if (rrAvgDelay < minDelay) {
            minDelay = rrAvgDelay;
            bestDelay = "Round Robin";
        }
        if (sjfAvgDelay < minDelay) {
            minDelay = sjfAvgDelay;
            bestDelay = "SJF";
        }
        if (psoAvgDelay < minDelay) {
            bestDelay = "PSO";
        }
        System.out.println("- Do tre thap nhat: " + bestDelay);
        
        // Tính hiệu suất cải thiện của PSO so với thuật toán tốt nhất tiếp theo
        double secondBestMakespan = findSecondBestMakespan();
        if (psoMakespan < secondBestMakespan) {
            double improvement = ((secondBestMakespan - psoMakespan) / secondBestMakespan) * 100;
            System.out.println(String.format("- PSO cai thien makespan: %.2f%% so voi thuat toan tot thu hai", improvement));
        }
        
        System.out.println("=".repeat(120) + "\n");
    }
    
    private double findSecondBestMakespan() {
        double[] makespans = {fcfsMakespan, rrMakespan, sjfMakespan, psoMakespan};
        double best = Double.MAX_VALUE;
        double secondBest = Double.MAX_VALUE;
        
        for (double makespan : makespans) {
            if (makespan < best) {
                secondBest = best;
                best = makespan;
            } else if (makespan < secondBest && makespan != best) {
                secondBest = makespan;
            }
        }
        
        return secondBest;
    }
    
    /**
     * Vẽ biểu đồ so sánh Makespan
     */
    public void createMakespanChart() {
        String[] labels = {"FCFS", "Round Robin", "SJF", "PSO"};
        double[] values = {fcfsMakespan, rrMakespan, sjfMakespan, psoMakespan};
        Color[] colors = {
            new Color(52, 152, 219), 
            new Color(46, 204, 113), 
            new Color(155, 89, 182),
            new Color(231, 76, 60)
        };
        
        BarChartPanel panel = new BarChartPanel("So sanh Makespan", "Thuat toan", 
                                                 "Makespan (giay)", labels, values, colors);
        displayChart(panel, "Makespan Comparison");
    }
    
    /**
     * Vẽ biểu đồ so sánh Throughput
     */
    public void createThroughputChart() {
        double fcfsThroughput = calculateThroughput(fcfsResults, fcfsMakespan);
        double rrThroughput = calculateThroughput(roundRobinResults, rrMakespan);
        double sjfThroughput = calculateThroughput(sjfResults, sjfMakespan);
        double psoThroughput = calculateThroughput(psoResults, psoMakespan);
        
        String[] labels = {"FCFS", "Round Robin", "SJF", "PSO"};
        double[] values = {fcfsThroughput, rrThroughput, sjfThroughput, psoThroughput};
        Color[] colors = {
            new Color(231, 76, 60), 
            new Color(241, 196, 15), 
            new Color(26, 188, 156),
            new Color(142, 68, 173)
        };
        
        BarChartPanel panel = new BarChartPanel("So sanh Throughput", "Thuat toan", 
                                                 "Throughput (tasks/giay)", labels, values, colors);
        displayChart(panel, "Throughput Comparison");
    }
    
    /**
     * Vẽ biểu đồ so sánh Delay (Waiting Time)
     */
    public void createDelayChart() {
        double fcfsAvgDelay = calculateAverageDelay(fcfsResults);
        double rrAvgDelay = calculateAverageDelay(roundRobinResults);
        double sjfAvgDelay = calculateAverageDelay(sjfResults);
        double psoAvgDelay = calculateAverageDelay(psoResults);
        
        String[] labels = {"FCFS", "Round Robin", "SJF", "PSO"};
        double[] values = {fcfsAvgDelay, rrAvgDelay, sjfAvgDelay, psoAvgDelay};
        Color[] colors = {
            new Color(230, 126, 34), 
            new Color(149, 165, 166), 
            new Color(192, 57, 43),
            new Color(41, 128, 185)
        };
        
        BarChartPanel panel = new BarChartPanel("So sanh thoi gian cho trung binh", 
                                                 "Thuat toan", "Thoi gian cho (giay)", 
                                                 labels, values, colors);
        displayChart(panel, "Average Delay Comparison");
    }
    
    /**
     * Vẽ biểu đồ so sánh tất cả metrics (chuẩn hóa %)
     */
    public void createComprehensiveChart() {
        // Makespan (chuẩn hóa)
        double maxMakespan = Math.max(fcfsMakespan, Math.max(rrMakespan, Math.max(sjfMakespan, psoMakespan)));
        double[] makespanPercent = {
            (fcfsMakespan/maxMakespan)*100,
            (rrMakespan/maxMakespan)*100,
            (sjfMakespan/maxMakespan)*100,
            (psoMakespan/maxMakespan)*100
        };
        
        // Throughput (chuẩn hóa)
        double fcfsThroughput = calculateThroughput(fcfsResults, fcfsMakespan);
        double rrThroughput = calculateThroughput(roundRobinResults, rrMakespan);
        double sjfThroughput = calculateThroughput(sjfResults, sjfMakespan);
        double psoThroughput = calculateThroughput(psoResults, psoMakespan);
        double maxThroughput = Math.max(fcfsThroughput, Math.max(rrThroughput, Math.max(sjfThroughput, psoThroughput)));
        
        double[] throughputPercent = {
            (fcfsThroughput/maxThroughput)*100,
            (rrThroughput/maxThroughput)*100,
            (sjfThroughput/maxThroughput)*100,
            (psoThroughput/maxThroughput)*100
        };
        
        // Delay (chuẩn hóa)
        double fcfsAvgDelay = calculateAverageDelay(fcfsResults);
        double rrAvgDelay = calculateAverageDelay(roundRobinResults);
        double sjfAvgDelay = calculateAverageDelay(sjfResults);
        double psoAvgDelay = calculateAverageDelay(psoResults);
        double maxDelay = Math.max(fcfsAvgDelay, Math.max(rrAvgDelay, Math.max(sjfAvgDelay, psoAvgDelay)));
        
        double[] delayPercent = {
            (fcfsAvgDelay/maxDelay)*100,
            (rrAvgDelay/maxDelay)*100,
            (sjfAvgDelay/maxDelay)*100,
            (psoAvgDelay/maxDelay)*100
        };
        
        String[] labels = {"FCFS", "Round Robin", "SJF", "PSO"};
        String[] metrics = {"Makespan", "Throughput", "Delay"};
        double[][] allValues = {makespanPercent, throughputPercent, delayPercent};
        Color[] colors = {
            new Color(52, 152, 219), 
            new Color(46, 204, 113), 
            new Color(231, 76, 60),
            new Color(155, 89, 182)
        };
        
        GroupedBarChartPanel panel = new GroupedBarChartPanel("So sanh tong quan (chuan hoa %)", 
                                                               "Thuat toan", "Gia tri (%)", 
                                                               labels, metrics, allValues, colors);
        displayChart(panel, "Comprehensive Comparison");
    }
    
    /**
     * Vẽ biểu đồ hiệu suất tương đối (PSO so với các thuật toán khác)
     */
    public void createRelativePerformanceChart() {
        String[] labels = {"FCFS", "Round Robin", "SJF"};
        double[] improvementValues = new double[3];
        
        // Tính phần trăm cải thiện của PSO so với từng thuật toán
        improvementValues[0] = ((fcfsMakespan - psoMakespan) / fcfsMakespan) * 100;
        improvementValues[1] = ((rrMakespan - psoMakespan) / rrMakespan) * 100;
        improvementValues[2] = ((sjfMakespan - psoMakespan) / sjfMakespan) * 100;
        
        Color[] colors = {
            new Color(52, 152, 219), 
            new Color(46, 204, 113), 
            new Color(155, 89, 182)
        };
        
        BarChartPanel panel = new BarChartPanel("PSO Improvement Over Other Algorithms", 
                                                 "Compared Algorithm", "Improvement (%)", 
                                                 labels, improvementValues, colors);
        displayChart(panel, "PSO Relative Performance");
    }
    
    /**
     * Hiển thị biểu đồ trong cửa sổ JFrame
     */
    private void displayChart(JPanel chartPanel, String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);
        frame.add(chartPanel);
        frame.setVisible(true);
    }
    
    /**
     * Hiển thị tất cả biểu đồ
     */
    public void displayAllCharts() {
        printComparisonTable();
        createMakespanChart();
        createThroughputChart();
        createDelayChart();
        createComprehensiveChart();
        createRelativePerformanceChart();
    }
    
    // ============= INNER CLASSES - VẼ BIỂU ĐỒ BẰNG SWING =============
    
    /**
     * Panel vẽ biểu đồ cột đơn giản
     */
    private static class BarChartPanel extends JPanel {
        private String title;
        private String xLabel;
        private String yLabel;
        private String[] labels;
        private double[] values;
        private Color[] colors;
        
        public BarChartPanel(String title, String xLabel, String yLabel, 
                            String[] labels, double[] values, Color[] colors) {
            this.title = title;
            this.xLabel = xLabel;
            this.yLabel = yLabel;
            this.labels = labels;
            this.values = values;
            this.colors = colors;
            setBackground(Color.WHITE);
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            int padding = 80;
            int chartWidth = width - 2 * padding;
            int chartHeight = height - 2 * padding;
            
            // Vẽ tiêu đề
            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            FontMetrics fm = g2d.getFontMetrics();
            int titleWidth = fm.stringWidth(title);
            g2d.drawString(title, (width - titleWidth) / 2, 30);
            
            // Tìm giá trị max
            double maxValue = 0;
            for (double v : values) {
                if (v > maxValue) maxValue = v;
            }
            maxValue = maxValue * 1.1; // Thêm 10% để có khoảng trống
            
            // Vẽ trục Y
            g2d.setColor(Color.BLACK);
            g2d.drawLine(padding, padding, padding, height - padding);
            
            // Vẽ trục X
            g2d.drawLine(padding, height - padding, width - padding, height - padding);
            
            // Vẽ nhãn trục Y
            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            for (int i = 0; i <= 5; i++) {
                double value = (maxValue / 5) * i;
                int y = height - padding - (int) ((chartHeight / 5.0) * i);
                g2d.drawString(df.format(value), 10, y + 5);
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.drawLine(padding, y, width - padding, y);
                g2d.setColor(Color.BLACK);
            }
            
            // Vẽ cột
            int barWidth = chartWidth / (labels.length * 2);
            int spacing = barWidth / 2;
            
            for (int i = 0; i < values.length; i++) {
                int barHeight = (int) ((values[i] / maxValue) * chartHeight);
                int x = padding + spacing + i * (barWidth + spacing);
                int y = height - padding - barHeight;
                
                // Vẽ cột với gradient
                GradientPaint gradient = new GradientPaint(x, y, colors[i], 
                                                           x, y + barHeight, colors[i].darker());
                g2d.setPaint(gradient);
                g2d.fillRect(x, y, barWidth, barHeight);
                
                // Vẽ viền cột
                g2d.setColor(colors[i].darker());
                g2d.drawRect(x, y, barWidth, barHeight);
                
                // Vẽ giá trị trên cột
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Arial", Font.BOLD, 11));
                String valueStr = df.format(values[i]);
                int valueWidth = g2d.getFontMetrics().stringWidth(valueStr);
                g2d.drawString(valueStr, x + (barWidth - valueWidth) / 2, y - 5);
                
                // Vẽ nhãn dưới cột
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                int labelWidth = g2d.getFontMetrics().stringWidth(labels[i]);
                g2d.drawString(labels[i], x + (barWidth - labelWidth) / 2, height - padding + 20);
            }
            
            // Vẽ nhãn trục X
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            int xLabelWidth = g2d.getFontMetrics().stringWidth(xLabel);
            g2d.drawString(xLabel, (width - xLabelWidth) / 2, height - 20);
            
            // Vẽ nhãn trục Y (xoay 90 độ)
            g2d.rotate(-Math.PI / 2);
            int yLabelWidth = g2d.getFontMetrics().stringWidth(yLabel);
            g2d.drawString(yLabel, -(height + yLabelWidth) / 2, 20);
        }
    }
    
    /**
     * Panel vẽ biểu đồ cột nhóm (grouped bar chart)
     */
    private static class GroupedBarChartPanel extends JPanel {
        private String title;
        private String xLabel;
        private String yLabel;
        private String[] groups;
        private String[] series;
        private double[][] values;
        private Color[] colors;
        
        public GroupedBarChartPanel(String title, String xLabel, String yLabel,
                                   String[] groups, String[] series, 
                                   double[][] values, Color[] colors) {
            this.title = title;
            this.xLabel = xLabel;
            this.yLabel = yLabel;
            this.groups = groups;
            this.series = series;
            this.values = values;
            this.colors = colors;
            setBackground(Color.WHITE);
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            int padding = 80;
            int chartWidth = width - 2 * padding;
            int chartHeight = height - 2 * padding - 50; // Extra space for legend
            
            // Vẽ tiêu đề
            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            FontMetrics fm = g2d.getFontMetrics();
            int titleWidth = fm.stringWidth(title);
            g2d.drawString(title, (width - titleWidth) / 2, 30);
            
            // Tìm giá trị max
            double maxValue = 0;
            for (double[] row : values) {
                for (double v : row) {
                    if (v > maxValue) maxValue = v;
                }
            }
            maxValue = Math.min(maxValue * 1.1, 100); // Chuẩn hóa đến 100%
            
            // Vẽ trục
            g2d.setColor(Color.BLACK);
            g2d.drawLine(padding, padding, padding, height - padding - 30);
            g2d.drawLine(padding, height - padding - 30, width - padding, height - padding - 30);
            
            // Vẽ nhãn trục Y
            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            for (int i = 0; i <= 5; i++) {
                double value = (maxValue / 5) * i;
                int y = height - padding - 30 - (int) ((chartHeight / 5.0) * i);
                g2d.drawString(df.format(value), 10, y + 5);
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.drawLine(padding, y, width - padding, y);
                g2d.setColor(Color.BLACK);
            }
            
            // Vẽ các nhóm cột
            int groupWidth = chartWidth / groups.length;
            int barWidth = groupWidth / (series.length + 1);
            
            for (int i = 0; i < groups.length; i++) {
                for (int j = 0; j < series.length; j++) {
                    double value = values[j][i];
                    int barHeight = (int) ((value / maxValue) * chartHeight);
                    int x = padding + i * groupWidth + j * barWidth + barWidth / 2;
                    int y = height - padding - 30 - barHeight;
                    
                    // Vẽ cột
                    g2d.setColor(colors[j]);
                    g2d.fillRect(x, y, barWidth, barHeight);
                    g2d.setColor(colors[j].darker());
                    g2d.drawRect(x, y, barWidth, barHeight);
                    
                    // Vẽ giá trị
                    g2d.setColor(Color.BLACK);
                    g2d.setFont(new Font("Arial", Font.PLAIN, 9));
                    String valueStr = df.format(value);
                    g2d.drawString(valueStr, x + 2, y - 2);
                }
                
                // Vẽ nhãn nhóm
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                int labelWidth = g2d.getFontMetrics().stringWidth(groups[i]);
                g2d.drawString(groups[i], padding + i * groupWidth + (groupWidth - labelWidth) / 2, 
                              height - padding - 10);
            }
            
            // Vẽ legend
            int legendY = height - 25;
            int legendX = padding;
            g2d.setFont(new Font("Arial", Font.PLAIN, 11));
            for (int i = 0; i < series.length; i++) {
                g2d.setColor(colors[i]);
                g2d.fillRect(legendX, legendY, 15, 15);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(legendX, legendY, 15, 15);
                g2d.drawString(series[i], legendX + 20, legendY + 12);
                legendX += g2d.getFontMetrics().stringWidth(series[i]) + 40;
            }
        }
    }
}