package DSA;
/* DSAVisualizerFull.java
 *
 * DSA Visualizer (Linear + Non-Linear structures) — Java Swing single-file demo
 *
 * Features:
 * - Tabs for Linear and Non-linear structures
 * - Linear: Array (sorting/visual), Linked List (insert/delete/traverse),
 *           Stack (push/pop), Queue (enqueue/dequeue)
 * - Non-linear: Binary Search Tree (insert/traversals), Graph (BFS/DFS)
 * - Simple animation via SwingWorker and publish/process pattern
 *
 * Compile:
 *   javac DSAVisualizerFull.java
 * Run:
 *   java DSAVisualizerFull
 *
 * Requires Java 8+
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class DSAVisualizerFull extends JFrame {
    public DSAVisualizerFull() {
        setTitle("DSA Visualizer (Linear & Non-Linear) — Java Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Linear Structures", new LinearPanel());
        tabs.addTab("Non-Linear Structures", new NonLinearPanel());

        add(tabs, BorderLayout.CENTER);
    }

    // ---------------------------
    // LINEAR PANEL (arrays, linked list, stack, queue)
    // ---------------------------
    private static class LinearPanel extends JPanel {
        private JTabbedPane subTabs;
        LinearPanel() {
            setLayout(new BorderLayout());
            subTabs = new JTabbedPane();
            subTabs.addTab("Array (Sorting)", new ArrayPanel());
            subTabs.addTab("Linked List", new LinkedListPanel());
            subTabs.addTab("Stack", new StackPanel());
            subTabs.addTab("Queue", new QueuePanel());
            add(subTabs, BorderLayout.CENTER);
        }
    }

    // ---------------------------
    // NON-LINEAR PANEL (BST, Graph)
    // ---------------------------
    private static class NonLinearPanel extends JPanel {
        private JTabbedPane subTabs;
        NonLinearPanel() {
            setLayout(new BorderLayout());
            subTabs = new JTabbedPane();
            subTabs.addTab("Binary Search Tree", new BSTPanel());
            subTabs.addTab("Graph (BFS/DFS)", new GraphPanel());
            add(subTabs, BorderLayout.CENTER);
        }
    }

    // ---------------------------
    // ARRAY PANEL (sorting) - adapted from earlier SortingVisualizer
    // ---------------------------
    private static class ArrayPanel extends JPanel {
        private VisualBarsPanel barsPanel;
        private JComboBox<String> algoCombo;
        private JButton startBtn, pauseBtn, resetBtn, shuffleBtn;
        private JSlider speedSlider, sizeSlider;
        private JLabel statusLabel;
        private int[] array;
        private SortWorker currentWorker;
        private AtomicBoolean paused = new AtomicBoolean(false);

        private static final String[] ALGORITHMS = {
                "Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort", "Quick Sort"
        };

        ArrayPanel() {
            setLayout(new BorderLayout());
            array = generateArray(60);
            barsPanel = new VisualBarsPanel(array);
            add(barsPanel, BorderLayout.CENTER);

            JPanel controls = new JPanel(new BorderLayout());
            controls.setBorder(new EmptyBorder(6,6,6,6));

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
            algoCombo = new JComboBox<>(ALGORITHMS);
            left.add(new JLabel("Algorithm:"));
            left.add(algoCombo);

            startBtn = new JButton("Start");
            pauseBtn = new JButton("Pause");
            resetBtn = new JButton("Reset");
            shuffleBtn = new JButton("Shuffle");
            left.add(startBtn);
            left.add(pauseBtn);
            left.add(resetBtn);
            left.add(shuffleBtn);

            startBtn.addActionListener(e -> startSorting());
            pauseBtn.addActionListener(e -> togglePause());
            resetBtn.addActionListener(e -> resetSorting());
            shuffleBtn.addActionListener(e -> shuffleArray());

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            speedSlider = new JSlider(1, 500, 80);
            speedSlider.setPreferredSize(new Dimension(220, 40));
            sizeSlider = new JSlider(10, 200, array.length);
            sizeSlider.setPreferredSize(new Dimension(220, 40));
            sizeSlider.addChangeListener(e -> {
                if (!sizeSlider.getValueIsAdjusting()) {
                    array = generateArray(sizeSlider.getValue());
                    barsPanel.setArray(array);
                }
            });

            right.add(new JLabel("Speed:"));
            right.add(speedSlider);
            right.add(new JLabel("Size:"));
            right.add(sizeSlider);

            controls.add(left, BorderLayout.WEST);
            controls.add(right, BorderLayout.EAST);

            statusLabel = new JLabel("Ready");
            statusLabel.setBorder(new EmptyBorder(6,10,6,10));
            add(statusLabel, BorderLayout.NORTH);

            add(controls, BorderLayout.SOUTH);
        }

        private void startSorting() {
            if (currentWorker != null && !currentWorker.isDone()) {
                statusLabel.setText("Sorting already in progress...");
                return;
            }
            paused.set(false);
            String algo = (String) algoCombo.getSelectedItem();
            currentWorker = new SortWorker(array.clone(), algo);
            currentWorker.execute();
            statusLabel.setText("Running: " + algo);
        }

        private void togglePause() {
            if (currentWorker == null) {
                statusLabel.setText("No active sorting.");
                return;
            }
            paused.set(!paused.get());
            pauseBtn.setText(paused.get() ? "Resume" : "Pause");
            statusLabel.setText(paused.get() ? "Paused" : "Running");
        }

        private void resetSorting() {
            if (currentWorker != null && !currentWorker.isDone()) currentWorker.cancel(true);
            array = generateArray(array.length);
            barsPanel.setArray(array);
            statusLabel.setText("Reset done");
        }

        private void shuffleArray() {
            if (currentWorker != null && !currentWorker.isDone()) currentWorker.cancel(true);
            shuffle(array);
            barsPanel.setArray(array);
            statusLabel.setText("Shuffled");
        }

        private int[] generateArray(int size) {
            int[] a = new int[size];
            for (int i = 0; i < size; i++) a[i] = i + 1;
            shuffle(a);
            return a;
        }

        private void shuffle(int[] a) {
            Random rnd = new Random();
            for (int i = a.length - 1; i > 0; i--) {
                int j = rnd.nextInt(i + 1);
                int tmp = a[i]; a[i] = a[j]; a[j] = tmp;
            }
        }

        // Panel that draws bars
        private class VisualBarsPanel extends JPanel {
            private Step latest;
            private int[] currentArray;
            VisualBarsPanel(int[] arr) { this.currentArray = arr.clone(); }

            void setArray(int[] arr) { this.currentArray = arr.clone(); latest = new Step(this.currentArray.clone(), -1, -1, "init"); repaint(); }
            void applyStep(Step s) { this.latest = s; this.currentArray = s.array.clone(); repaint(); }

            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (currentArray == null) return;
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth(), h = getHeight();
                int n = currentArray.length;
                int barWidth = Math.max(1, w / n);
                int max = 0; for (int v : currentArray) if (v > max) max = v;
                double scale = (double) (h - 30) / (double) max;
                for (int i = 0; i < n; i++) {
                    int val = currentArray[i];
                    int barHeight = (int) (val * scale);
                    int x = i * barWidth;
                    int y = h - barHeight;
                    Color col = new Color(100, 149, 237); // default
                    if (latest != null) {
                        if (i == latest.indexA || i == latest.indexB) {
                            if ("swap".equals(latest.action)) col = new Color(46, 204, 113);
                            else if ("compare".equals(latest.action)) col = new Color(231, 76, 60);
                            else if ("mark".equals(latest.action)) col = new Color(241, 196, 15);
                        }
                    }
                    g2.setColor(col);
                    g2.fillRect(x, y, barWidth - 1, barHeight);
                }
                g2.setColor(Color.DARK_GRAY);
                g2.drawString("Elements: " + n + "   Delay(ms): " + speedSlider.getValue(), 8, 16);
                if (latest != null) g2.drawString("Action: " + latest.action + " i:" + latest.indexA + " j:" + latest.indexB, 8, 32);
            }
        }

        // Step class re-used
        private static class Step {
            int[] array; int indexA, indexB; String action;
            Step(int[] array, int a, int b, String action) { this.array = array; indexA = a; indexB = b; this.action = action; }
        }

        // Worker (same structure as earlier)
        private class SortWorker extends SwingWorker<Void, Step> {
            private int[] arr; private String algorithm;
            SortWorker(int[] arr, String algorithm) { this.arr = arr; this.algorithm = algorithm; }

            @Override protected Void doInBackground() throws Exception {
                switch (algorithm) {
                    case "Bubble Sort": bubbleSort(arr); break;
                    case "Selection Sort": selectionSort(arr); break;
                    case "Insertion Sort": insertionSort(arr); break;
                    case "Merge Sort": mergeSort(arr, 0, arr.length - 1); break;
                    case "Quick Sort": quickSort(arr, 0, arr.length - 1); break;
                    default: bubbleSort(arr);
                }
                publish(new Step(arr.clone(), -1, -1, "done"));
                return null;
            }

            @Override protected void process(List<Step> chunks) {
                Step s = chunks.get(chunks.size() - 1);
                barsPanel.applyStep(s);
            }

            @Override protected void done() {
                try { get(); statusLabel.setText("Completed: " + algorithm); }
                catch (Exception e) { if (isCancelled()) statusLabel.setText("Cancelled"); else statusLabel.setText("Error: " + e.getMessage()); }
            }

            private void sleepRespectingPause() throws InterruptedException {
                int delay = speedSlider.getValue();
                int chunk = 10;
                while (delay > 0) {
                    if (isCancelled()) throw new InterruptedException("Cancelled");
                    while (paused.get()) { Thread.sleep(50); if (isCancelled()) throw new InterruptedException("Cancelled"); }
                    int step = Math.min(chunk, delay);
                    Thread.sleep(step);
                    delay -= step;
                }
            }

            private void bubbleSort(int[] a) throws InterruptedException {
                int n = a.length;
                for (int i = 0; i < n - 1 && !isCancelled(); i++) {
                    for (int j = 0; j < n - i - 1 && !isCancelled(); j++) {
                        publish(new Step(a.clone(), j, j + 1, "compare")); sleepRespectingPause();
                        if (a[j] > a[j + 1]) {
                            int tmp = a[j]; a[j] = a[j + 1]; a[j + 1] = tmp;
                            publish(new Step(a.clone(), j, j + 1, "swap")); sleepRespectingPause();
                        }
                    }
                }
            }

            private void selectionSort(int[] a) throws InterruptedException {
                int n = a.length;
                for (int i = 0; i < n - 1 && !isCancelled(); i++) {
                    int minIdx = i; publish(new Step(a.clone(), i, minIdx, "mark")); sleepRespectingPause();
                    for (int j = i + 1; j < n && !isCancelled(); j++) {
                        publish(new Step(a.clone(), minIdx, j, "compare")); sleepRespectingPause();
                        if (a[j] < a[minIdx]) { minIdx = j; publish(new Step(a.clone(), i, minIdx, "mark")); sleepRespectingPause(); }
                    }
                    if (minIdx != i) { int tmp = a[minIdx]; a[minIdx] = a[i]; a[i] = tmp; publish(new Step(a.clone(), i, minIdx, "swap")); sleepRespectingPause(); }
                }
            }

            private void insertionSort(int[] a) throws InterruptedException {
                int n = a.length;
                for (int i = 1; i < n && !isCancelled(); i++) {
                    int key = a[i]; int j = i - 1;
                    publish(new Step(a.clone(), i, j, "mark")); sleepRespectingPause();
                    while (j >= 0 && a[j] > key && !isCancelled()) {
                        publish(new Step(a.clone(), j, j + 1, "compare")); sleepRespectingPause();
                        a[j + 1] = a[j];
                        publish(new Step(a.clone(), j, j + 1, "swap")); sleepRespectingPause();
                        j--;
                    }
                    a[j + 1] = key; publish(new Step(a.clone(), j + 1, i, "mark")); sleepRespectingPause();
                }
            }

            private void mergeSort(int[] a, int l, int r) throws InterruptedException {
                if (l >= r || isCancelled()) return;
                int m = l + (r - l) / 2;
                mergeSort(a, l, m); mergeSort(a, m + 1, r);
                merge(a, l, m, r);
            }

            private void merge(int[] a, int l, int m, int r) throws InterruptedException {
                int n1 = m - l + 1, n2 = r - m;
                int[] L = new int[n1], R = new int[n2];
                System.arraycopy(a, l, L, 0, n1); System.arraycopy(a, m + 1, R, 0, n2);
                int i = 0, j = 0, k = l;
                while (i < n1 && j < n2 && !isCancelled()) {
                    publish(new Step(a.clone(), k, k, "compare")); sleepRespectingPause();
                    if (L[i] <= R[j]) a[k++] = L[i++]; else a[k++] = R[j++];
                    publish(new Step(a.clone(), k - 1, -1, "swap")); sleepRespectingPause();
                }
                while (i < n1 && !isCancelled()) { a[k++] = L[i++]; publish(new Step(a.clone(), k - 1, -1, "swap")); sleepRespectingPause(); }
                while (j < n2 && !isCancelled()) { a[k++] = R[j++]; publish(new Step(a.clone(), k - 1, -1, "swap")); sleepRespectingPause(); }
            }

            private void quickSort(int[] a, int low, int high) throws InterruptedException {
                if (low < high && !isCancelled()) {
                    int p = partition(a, low, high);
                    quickSort(a, low, p - 1); quickSort(a, p + 1, high);
                }
            }

            private int partition(int[] a, int low, int high) throws InterruptedException {
                int pivot = a[high], i = low - 1;
                publish(new Step(a.clone(), high, -1, "mark")); sleepRespectingPause();
                for (int j = low; j < high && !isCancelled(); j++) {
                    publish(new Step(a.clone(), j, high, "compare")); sleepRespectingPause();
                    if (a[j] < pivot) {
                        i++; int tmp = a[i]; a[i] = a[j]; a[j] = tmp;
                        publish(new Step(a.clone(), i, j, "swap")); sleepRespectingPause();
                    }
                }
                int tmp = a[i + 1]; a[i + 1] = a[high]; a[high] = tmp;
                publish(new Step(a.clone(), i + 1, high, "swap")); sleepRespectingPause();
                return i + 1;
            }
        }
    }

    // ---------------------------
    // LINKED LIST PANEL
    // ---------------------------
    private static class LinkedListPanel extends JPanel {
        private DrawListPanel drawPanel;
        private JTextField inputField;
        private JButton insertBtn, deleteBtn, traverseBtn, clearBtn;
        private JSlider speedSlider;
        private LinkedListWorker currentWorker;

        private Node head = null;
        private AtomicBoolean paused = new AtomicBoolean(false);

        LinkedListPanel() {
            setLayout(new BorderLayout());
            drawPanel = new DrawListPanel();
            add(drawPanel, BorderLayout.CENTER);

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
            inputField = new JTextField(8);
            insertBtn = new JButton("Insert (at end)");
            deleteBtn = new JButton("Delete (value)");
            traverseBtn = new JButton("Traverse");
            clearBtn = new JButton("Clear");
            speedSlider = new JSlider(50, 500, 200);
            speedSlider.setPreferredSize(new Dimension(200,40));
            controls.add(new JLabel("Value:"));
            controls.add(inputField);
            controls.add(insertBtn);
            controls.add(deleteBtn);
            controls.add(traverseBtn);
            controls.add(clearBtn);
            controls.add(new JLabel("Speed:"));
            controls.add(speedSlider);

            add(controls, BorderLayout.SOUTH);

            insertBtn.addActionListener(e -> {
                try {
                    int v = Integer.parseInt(inputField.getText().trim());
                    append(v);
                    drawPanel.repaint();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Enter integer value"); }
            });

            deleteBtn.addActionListener(e -> {
                try {
                    int v = Integer.parseInt(inputField.getText().trim());
                    deleteValue(v);
                    drawPanel.repaint();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Enter integer value"); }
            });

            traverseBtn.addActionListener(e -> {
                if (currentWorker != null && !currentWorker.isDone()) { currentWorker.cancel(true); }
                currentWorker = new LinkedListWorker();
                currentWorker.execute();
            });

            clearBtn.addActionListener(e -> { head = null; drawPanel.repaint(); });
        }

        private void append(int v) {
            Node n = new Node(v);
            if (head == null) head = n;
            else { Node cur = head; while (cur.next != null) cur = cur.next; cur.next = n; }
        }

        private void deleteValue(int v) {
            if (head == null) return;
            if (head.val == v) { head = head.next; return; }
            Node cur = head;
            while (cur.next != null && cur.next.val != v) cur = cur.next;
            if (cur.next != null) cur.next = cur.next.next;
        }

        private class DrawListPanel extends JPanel {
            private Node highlight = null;
            DrawListPanel() { setBackground(Color.WHITE); }
            void setHighlight(Node n) { highlight = n; repaint(); }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int x = 20, y = getHeight() / 2;
                Node cur = head;
                while (cur != null) {
                    if (cur == highlight) g2.setColor(new Color(241,196,15));
                    else g2.setColor(new Color(100,149,237));
                    g2.fillRect(x, y - 20, 60, 40);
                    g2.setColor(Color.BLACK);
                    g2.drawRect(x, y - 20, 60, 40);
                    g2.drawString(String.valueOf(cur.val), x + 22, y + 6);
                    // arrow
                    if (cur.next != null) {
                        int x2 = x + 60;
                        g2.setColor(Color.DARK_GRAY);
                        g2.drawLine(x2, y, x2 + 30, y);
                        g2.fillPolygon(new int[]{x2 + 30, x2 + 24, x2 + 24}, new int[]{y, y - 4, y + 4}, 3);
                    }
                    x += 100;
                    cur = cur.next;
                }
            }
        }

        private class LinkedListWorker extends SwingWorker<Void, Node> {
            @Override
            protected Void doInBackground() throws Exception {
                Node cur = head;
                while (cur != null && !isCancelled()) {
                    publish(cur);
                    Thread.sleep(speedSlider.getValue());
                    cur = cur.next;
                }
                publish(null); // clear highlight
                return null;
            }
            @Override
            protected void process(List<Node> chunks) {
                Node last = chunks.get(chunks.size()-1);
                drawPanel.setHighlight(last);
            }
        }

        private static class Node {
            int val; Node next;
            Node(int v) { val = v; next = null; }
        }
    }

    // ---------------------------
    // STACK PANEL
    // ---------------------------
    private static class StackPanel extends JPanel {
        private java.util.Stack<Integer> stack = new java.util.Stack<>();
        private DrawStackPanel drawPanel;
        private JTextField inputField;
        private JButton pushBtn, popBtn, clearBtn;
        private JSlider speedSlider;
        private AtomicBoolean paused = new AtomicBoolean(false);

        StackPanel() {
            setLayout(new BorderLayout());
            drawPanel = new DrawStackPanel();
            add(drawPanel, BorderLayout.CENTER);

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
            inputField = new JTextField(6);
            pushBtn = new JButton("Push");
            popBtn = new JButton("Pop");
            clearBtn = new JButton("Clear");
            speedSlider = new JSlider(50, 500, 200);
            speedSlider.setPreferredSize(new Dimension(200,40));
            controls.add(new JLabel("Value:"));
            controls.add(inputField);
            controls.add(pushBtn);
            controls.add(popBtn);
            controls.add(clearBtn);
            controls.add(new JLabel("Anim Speed:"));
            controls.add(speedSlider);
            add(controls, BorderLayout.SOUTH);

            pushBtn.addActionListener(e -> {
                try {
                    int v = Integer.parseInt(inputField.getText().trim());
                    stack.push(v);
                    drawPanel.repaint();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Enter integer"); }
            });
            popBtn.addActionListener(e -> {
                if (!stack.empty()) {
                    stack.pop();
                    drawPanel.repaint();
                } else JOptionPane.showMessageDialog(this, "Stack empty");
            });
            clearBtn.addActionListener(e -> { stack.clear(); drawPanel.repaint(); });
        }

        private class DrawStackPanel extends JPanel {
            DrawStackPanel() { setBackground(Color.WHITE); }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth(), h = getHeight();
                int x = w/2 - 50, y = h - 40;
                g2.setColor(Color.DARK_GRAY);
                g2.drawString("Top", x + 20, y - stack.size()*30 - 10);
                for (int i = stack.size()-1; i >= 0; i--) {
                    int val = stack.get(i);
                    g2.setColor(new Color(46,204,113));
                    g2.fillRect(x, y - 30, 100, 30);
                    g2.setColor(Color.BLACK);
                    g2.drawRect(x, y - 30, 100, 30);
                    g2.drawString(String.valueOf(val), x + 45, y - 10);
                    y -= 30;
                }
            }
        }
    }

    // ---------------------------
    // QUEUE PANEL
    // ---------------------------
    private static class QueuePanel extends JPanel {
        private java.util.Queue<Integer> queue = new LinkedList<>();
        private DrawQueuePanel drawPanel;
        private JTextField inputField;
        private JButton enqBtn, deqBtn, clearBtn;

        QueuePanel() {
            setLayout(new BorderLayout());
            drawPanel = new DrawQueuePanel();
            add(drawPanel, BorderLayout.CENTER);

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
            inputField = new JTextField(6);
            enqBtn = new JButton("Enqueue");
            deqBtn = new JButton("Dequeue");
            clearBtn = new JButton("Clear");
            controls.add(new JLabel("Value:"));
            controls.add(inputField);
            controls.add(enqBtn);
            controls.add(deqBtn);
            controls.add(clearBtn);
            add(controls, BorderLayout.SOUTH);

            enqBtn.addActionListener(e -> {
                try {
                    int v = Integer.parseInt(inputField.getText().trim());
                    queue.add(v); drawPanel.repaint();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Enter integer"); }
            });
            deqBtn.addActionListener(e -> {
                if (!queue.isEmpty()) { queue.poll(); drawPanel.repaint(); }
                else JOptionPane.showMessageDialog(this, "Queue empty");
            });
            clearBtn.addActionListener(e -> { queue.clear(); drawPanel.repaint(); });
        }

        private class DrawQueuePanel extends JPanel {
            DrawQueuePanel() { setBackground(Color.WHITE); }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int x = 20, y = getHeight()/2 - 20;
                int i = 0;
                for (Integer val : queue) {
                    g2.setColor(new Color(100,149,237));
                    g2.fillRect(x, y, 80, 40);
                    g2.setColor(Color.BLACK);
                    g2.drawRect(x, y, 80, 40);
                    g2.drawString(String.valueOf(val), x + 35, y + 25);
                    if (i == 0) g2.drawString("Front", x+10, y - 5);
                    x += 100; i++;
                }
            }
        }
    }

    // ---------------------------
    // BST PANEL (Binary Search Tree with insertion & traversal animations)
    // ---------------------------
    private static class BSTPanel extends JPanel {
        private BSTree tree = new BSTree();
        private DrawTreePanel drawPanel;
        private JTextField inputField;
        private JButton insertBtn, inorderBtn, preorderBtn, postorderBtn, clearBtn;
        private JSlider speedSlider;
        private TraversalWorker worker;

        BSTPanel() {
            setLayout(new BorderLayout());
            drawPanel = new DrawTreePanel();
            add(drawPanel, BorderLayout.CENTER);

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
            inputField = new JTextField(6);
            insertBtn = new JButton("Insert");
            inorderBtn = new JButton("Inorder");
            preorderBtn = new JButton("Preorder");
            postorderBtn = new JButton("Postorder");
            clearBtn = new JButton("Clear");
            speedSlider = new JSlider(50,500,200);
            speedSlider.setPreferredSize(new Dimension(200,40));
            controls.add(new JLabel("Value:"));
            controls.add(inputField);
            controls.add(insertBtn);
            controls.add(inorderBtn);
            controls.add(preorderBtn);
            controls.add(postorderBtn);
            controls.add(clearBtn);
            controls.add(new JLabel("Speed:"));
            controls.add(speedSlider);
            add(controls, BorderLayout.SOUTH);

            insertBtn.addActionListener(e -> {
                try {
                    int v = Integer.parseInt(inputField.getText().trim());
                    tree.insert(v); drawPanel.repaint();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Enter integer"); }
            });

            inorderBtn.addActionListener(e -> runTraversal("inorder"));
            preorderBtn.addActionListener(e -> runTraversal("preorder"));
            postorderBtn.addActionListener(e -> runTraversal("postorder"));
            clearBtn.addActionListener(e -> { tree.root = null; drawPanel.repaint(); });
        }

        private void runTraversal(String type) {
            if (worker != null && !worker.isDone()) worker.cancel(true);
            worker = new TraversalWorker(type);
            worker.execute();
        }

        private class DrawTreePanel extends JPanel {
            private BSTree.Node highlight = null;
            DrawTreePanel() { setBackground(Color.WHITE); }
            void setHighlight(BSTree.Node n) { highlight = n; repaint(); }

            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth();
                drawNode(g2, tree.root, w/2, 40, w/4, highlight);
            }

            private void drawNode(Graphics2D g2, BSTree.Node node, int x, int y, int hGap, BSTree.Node highlight) {
                if (node == null) return;
                // draw left child edge
                if (node.left != null) {
                    int childX = x - hGap, childY = y + 70;
                    g2.setColor(Color.DARK_GRAY);
                    g2.drawLine(x, y+20, childX, childY-10);
                    drawNode(g2, node.left, childX, childY, hGap/2, highlight);
                }
                if (node.right != null) {
                    int childX = x + hGap, childY = y + 70;
                    g2.setColor(Color.DARK_GRAY);
                    g2.drawLine(x, y+20, childX, childY-10);
                    drawNode(g2, node.right, childX, childY, hGap/2, highlight);
                }
                if (node == highlight) g2.setColor(new Color(241,196,15));
                else g2.setColor(new Color(100,149,237));
                g2.fillOval(x-20, y, 40, 40);
                g2.setColor(Color.BLACK);
                g2.drawOval(x-20, y, 40, 40);
                g2.drawString(String.valueOf(node.val), x-6, y+25);
            }
        }

        private class TraversalWorker extends SwingWorker<Void, BSTree.Node> {
            String type;
            TraversalWorker(String type) { this.type = type; }
            @Override protected Void doInBackground() throws Exception {
                if ("inorder".equals(type)) inorder(tree.root);
                else if ("preorder".equals(type)) preorder(tree.root);
                else postorder(tree.root);
                publish(null);
                return null;
            }

            void inorder(BSTree.Node node) throws InterruptedException {
                if (node == null) return;
                inorder(node.left);
                publish(node); Thread.sleep(speedSlider.getValue());
                inorder(node.right);
            }
            void preorder(BSTree.Node node) throws InterruptedException {
                if (node == null) return;
                publish(node); Thread.sleep(speedSlider.getValue());
                preorder(node.left); preorder(node.right);
            }
            void postorder(BSTree.Node node) throws InterruptedException {
                if (node == null) return;
                postorder(node.left); postorder(node.right);
                publish(node); Thread.sleep(speedSlider.getValue());
            }
            @Override protected void process(List<BSTree.Node> chunks) {
                BSTree.Node n = chunks.get(chunks.size()-1);
                drawPanel.setHighlight(n);
            }
        }

        private static class BSTree {
            static class Node { int val; Node left, right; Node(int v) { val=v; } }
            Node root;
            void insert(int v) { root = insertRec(root, v); }
            Node insertRec(Node r, int v) {
                if (r == null) return new Node(v);
                if (v < r.val) r.left = insertRec(r.left, v);
                else r.right = insertRec(r.right, v);
                return r;
            }
        }
    }

    // ---------------------------
    // GRAPH PANEL (fixed example graph, BFS/DFS)
    // ---------------------------
    private static class GraphPanel extends JPanel {
        private DrawGraphPanel drawPanel;
        private JButton bfsBtn, dfsBtn, resetBtn;
        private JSlider speedSlider;
        private GraphWorker currentWorker;
        private Graph g;

        GraphPanel() {
            setLayout(new BorderLayout());
            g = Graph.sampleGraph(); // small sample
            drawPanel = new DrawGraphPanel(g);
            add(drawPanel, BorderLayout.CENTER);

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
            bfsBtn = new JButton("BFS (start 0)");
            dfsBtn = new JButton("DFS (start 0)");
            resetBtn = new JButton("Reset");
            speedSlider = new JSlider(50, 500, 200);
            speedSlider.setPreferredSize(new Dimension(200,40));
            controls.add(bfsBtn); controls.add(dfsBtn); controls.add(resetBtn); controls.add(new JLabel("Speed:")); controls.add(speedSlider);
            add(controls, BorderLayout.SOUTH);

            bfsBtn.addActionListener(e -> {
                if (currentWorker != null && !currentWorker.isDone()) currentWorker.cancel(true);
                currentWorker = new GraphWorker("BFS", 0);
                currentWorker.execute();
            });
            dfsBtn.addActionListener(e -> {
                if (currentWorker != null && !currentWorker.isDone()) currentWorker.cancel(true);
                currentWorker = new GraphWorker("DFS", 0);
                currentWorker.execute();
            });
            resetBtn.addActionListener(e -> { g = Graph.sampleGraph(); drawPanel.setGraph(g); });
        }

        private class DrawGraphPanel extends JPanel {
            Graph graph; int radius = 24;
            int[] xs, ys;
            Set<Integer> highlighted = new HashSet<>();
            DrawGraphPanel(Graph g) { setBackground(Color.WHITE); setGraph(g); }

            void setGraph(Graph g) {
                this.graph = g;
                int n = g.n;
                xs = new int[n]; ys = new int[n];
                // compute circular positions
                int w = 900, h = 500;
                int cx = w/2, cy = h/2;
                for (int i = 0; i < n; i++) {
                    double ang = 2 * Math.PI * i / n;
                    xs[i] = (int) (cx + Math.cos(ang) * (Math.min(w,h)/3.0));
                    ys[i] = (int) (cy + Math.sin(ang) * (Math.min(w,h)/3.0));
                }
                repaint();
            }

            void setHighlighted(Set<Integer> s) { highlighted = s; repaint(); }

            @Override protected void paintComponent(Graphics g0) {
                super.paintComponent(g0);
                if (graph == null) return;
                Graphics2D g2 = (Graphics2D) g0;
                // scale positions to panel size
                int w = getWidth(), h = getHeight();
                int cx = w/2, cy = h/2;
                int n = graph.n;
                int[] sx = new int[n], sy = new int[n];
                for (int i = 0; i < n; i++) {
                    double ang = 2 * Math.PI * i / n;
                    sx[i] = (int) (cx + Math.cos(ang) * (Math.min(w,h)/3.0));
                    sy[i] = (int) (cy + Math.sin(ang) * (Math.min(w,h)/3.0));
                }

                // draw edges
                g2.setColor(Color.GRAY);
                for (int u = 0; u < n; u++) {
                    for (int v : graph.adj.get(u)) {
                        g2.drawLine(sx[u], sy[u], sx[v], sy[v]);
                    }
                }
                // draw nodes
                for (int i = 0; i < n; i++) {
                    if (highlighted.contains(i)) g2.setColor(new Color(241,196,15));
                    else g2.setColor(new Color(100,149,237));
                    g2.fillOval(sx[i]-radius, sy[i]-radius, radius*2, radius*2);
                    g2.setColor(Color.BLACK);
                    g2.drawOval(sx[i]-radius, sy[i]-radius, radius*2, radius*2);
                    g2.drawString(String.valueOf(i), sx[i]-4, sy[i]+4);
                }
            }
        }

        private class GraphWorker extends SwingWorker<Void, Set<Integer>> {
            String algo; int start;
            GraphWorker(String algo, int start) { this.algo = algo; this.start = start; }
            @Override protected Void doInBackground() throws Exception {
                if ("BFS".equals(algo)) {
                    boolean[] vis = new boolean[g.n];
                    Queue<Integer> q = new LinkedList<>();
                    q.add(start); vis[start]=true;
                    while (!q.isEmpty() && !isCancelled()) {
                        int node = q.poll();
                        Set<Integer> s = new HashSet<>(); s.add(node); publish(s); Thread.sleep(speedSlider.getValue());
                        for (int nb : g.adj.get(node)) {
                            if (!vis[nb]) { vis[nb]=true; q.add(nb); }
                        }
                    }
                } else { // DFS
                    boolean[] vis = new boolean[g.n];
                    Stack<Integer> st = new Stack<>();
                    st.push(start);
                    while (!st.isEmpty() && !isCancelled()) {
                        int node = st.pop();
                        if (vis[node]) continue;
                        vis[node] = true;
                        Set<Integer> s = new HashSet<>(); s.add(node); publish(s); Thread.sleep(speedSlider.getValue());
                        for (int nb : g.adj.get(node)) {
                            if (!vis[nb]) st.push(nb);
                        }
                    }
                }
                publish(new HashSet<>()); // clear highlight
                return null;
            }
            @Override protected void process(List<Set<Integer>> chunks) {
                Set<Integer> last = chunks.get(chunks.size()-1);
                drawPanel.setHighlighted(last);
            }
        }

        // Graph helper
        private static class Graph {
            int n; ArrayList<ArrayList<Integer>> adj;
            Graph(int n) { this.n=n; adj = new ArrayList<>(); for (int i=0;i<n;i++) adj.add(new ArrayList<>()); }
            void addEdge(int u,int v){ adj.get(u).add(v); adj.get(v).add(u); }
            static Graph sampleGraph() {
                Graph g = new Graph(7);
                g.addEdge(0,1); g.addEdge(0,2); g.addEdge(1,3); g.addEdge(1,4);
                g.addEdge(2,5); g.addEdge(2,6); g.addEdge(3,4); g.addEdge(5,6);
                return g;
            }
        }
    }

    // ---------------------------
    // Main
    // ---------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DSAVisualizerFull frame = new DSAVisualizerFull();
            frame.setVisible(true);        });
    }
}

