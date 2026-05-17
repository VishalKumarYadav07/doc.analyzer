import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;

/**
 * DocumentAnalyzer - A Java Swing application to analyze documents.
 * Supports .txt and .pdf files with word/character count and file statistics.
 *
 * HOW TO COMPILE & RUN:
 *   javac DocumentAnalyzer.java
 *   java DocumentAnalyzer
 */
public class DocumentAnalyzer extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(0x0D, 0x11, 0x17);
    private static final Color BG_CARD       = new Color(0x16, 0x1B, 0x27);
    private static final Color ACCENT_CYAN   = new Color(0x00, 0xD4, 0xFF);
    private static final Color ACCENT_PURPLE = new Color(0x7C, 0x3A, 0xED);
    private static final Color ACCENT_GREEN  = new Color(0x10, 0xB9, 0x81);
    private static final Color ACCENT_AMBER  = new Color(0xF5, 0x9E, 0x0B);
    private static final Color TEXT_PRIMARY  = new Color(0xF0, 0xF6, 0xFF);
    private static final Color TEXT_MUTED    = new Color(0x6B, 0x80, 0x9A);
    private static final Color BORDER_COLOR  = new Color(0x1E, 0x2D, 0x3D);

    // ── State ─────────────────────────────────────────────────────────────────
    private File selectedFile = null;
    private final Map<String, JLabel> statValues = new LinkedHashMap<>();
    private JLabel dropLabel, fileNameLabel, filePathLabel;
    private JProgressBar progressBar;
    private JButton analyzeBtn;
    private JPanel statsPanel;
    private JTextArea previewArea;
    private JLabel statusLabel;

    // ── Stat card config ──────────────────────────────────────────────────────
    private static final String[][] STAT_DEFS = {
        {"fileSize",       "FILE SIZE",         "0 B",   "#00D4FF"},
        {"wordCount",      "WORDS",              "0",     "#7C3AED"},
        {"charCount",      "CHARACTERS",         "0",     "#10B981"},
        {"charNoSpace",    "CHARS (NO SPACES)",  "0",     "#F59E0B"},
        {"lineCount",      "LINES",              "0",     "#EC4899"},
        {"sentenceCount",  "SENTENCES",          "0",     "#3B82F6"},
        {"longestWord",    "LONGEST WORD",       "—",     "#00D4FF"},
        {"avgWordLen",     "AVG WORD LENGTH",    "0.0",   "#10B981"},
        {"uniqueWords",    "UNIQUE WORDS",       "0",     "#7C3AED"},
        {"paragraphs",     "PARAGRAPHS",         "0",     "#F59E0B"},
    };

    // ─────────────────────────────────────────────────────────────────────────
    public DocumentAnalyzer() {
        setTitle("DocAnalyzer — File Size Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 760);
        setMinimumSize(new Dimension(800, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new GradientPanel(BG_DARK, new Color(0x0A, 0x0E, 0x14));
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(20, 28, 20, 28));

        JLabel title = new JLabel("DOC ANALYZER");
        title.setFont(loadFont(28f, Font.BOLD));
        title.setForeground(ACCENT_CYAN);

        JLabel subtitle = new JLabel("  ·  File Size Calculator & Document Statistics");
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(title);
        left.add(subtitle);

        JLabel version = new JLabel("v1.0");
        version.setFont(new Font("Monospaced", Font.PLAIN, 11));
        version.setForeground(TEXT_MUTED);

        header.add(left, BorderLayout.WEST);
        header.add(version, BorderLayout.EAST);

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        sep.setBackground(BORDER_COLOR);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BG_DARK);
        wrap.add(header, BorderLayout.CENTER);
        wrap.add(sep, BorderLayout.SOUTH);
        return wrap;
    }

    // ── Center ────────────────────────────────────────────────────────────────
    private JSplitPane buildCenter() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildLeft(), buildRight());
        split.setDividerLocation(380);
        split.setDividerSize(4);
        split.setBackground(BORDER_COLOR);
        split.setBorder(null);
        return split;
    }

    // ── Left panel: Drop zone + controls ──────────────────────────────────────
    private JPanel buildLeft() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(20, 20, 20, 10));

        // Drop zone
        JPanel dropZone = new RoundedPanel(16, BORDER_COLOR);
        dropZone.setBackground(BG_CARD);
        dropZone.setLayout(new GridBagLayout());
        dropZone.setPreferredSize(new Dimension(340, 190));
        dropZone.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0,0,8,0);

        JLabel icon = new JLabel("📄");
        icon.setFont(new Font("Serif", Font.PLAIN, 40));
        dropZone.add(icon, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0,0,4,0);
        dropLabel = new JLabel("Click to select a document");
        dropLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
        dropLabel.setForeground(TEXT_PRIMARY);
        dropZone.add(dropLabel, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0,0,0,0);
        JLabel dropSub = new JLabel("Supports .txt and .pdf");
        dropSub.setFont(new Font("Monospaced", Font.PLAIN, 11));
        dropSub.setForeground(TEXT_MUTED);
        dropZone.add(dropSub, gbc);

        dropZone.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { openFileChooser(); }
            @Override public void mouseEntered(MouseEvent e) {
                dropZone.setBackground(new Color(0x1C, 0x25, 0x35));
            }
            @Override public void mouseExited(MouseEvent e) {
                dropZone.setBackground(BG_CARD);
            }
        });

        // File info card
        JPanel fileCard = new RoundedPanel(12, BORDER_COLOR);
        fileCard.setBackground(BG_CARD);
        fileCard.setLayout(new BorderLayout(0, 4));
        fileCard.setBorder(new EmptyBorder(12, 14, 12, 14));

        fileNameLabel = new JLabel("No file selected");
        fileNameLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        fileNameLabel.setForeground(TEXT_PRIMARY);

        filePathLabel = new JLabel(" ");
        filePathLabel.setFont(new Font("Monospaced", Font.PLAIN, 10));
        filePathLabel.setForeground(TEXT_MUTED);

        fileCard.add(fileNameLabel, BorderLayout.NORTH);
        fileCard.add(filePathLabel, BorderLayout.CENTER);

        // Progress
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setForeground(ACCENT_CYAN);
        progressBar.setBackground(BORDER_COLOR);
        progressBar.setBorderPainted(false);
        progressBar.setValue(0);
        progressBar.setPreferredSize(new Dimension(0, 4));

        // Analyze button
        analyzeBtn = new JButton("ANALYZE DOCUMENT") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isEnabled()) {
                    GradientPaint gp = new GradientPaint(0, 0, ACCENT_CYAN, getWidth(), 0, ACCENT_PURPLE);
                    g2.setPaint(gp);
                } else {
                    g2.setColor(BORDER_COLOR);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(isEnabled() ? TEXT_PRIMARY : TEXT_MUTED);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        analyzeBtn.setFont(new Font("Monospaced", Font.BOLD, 13));
        analyzeBtn.setPreferredSize(new Dimension(0, 44));
        analyzeBtn.setEnabled(false);
        analyzeBtn.setContentAreaFilled(false);
        analyzeBtn.setBorderPainted(false);
        analyzeBtn.setFocusPainted(false);
        analyzeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        analyzeBtn.addActionListener(e -> analyzeDocument());

        // Clear button
        JButton clearBtn = new JButton("Clear") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BORDER_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(TEXT_MUTED);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        clearBtn.setFont(new Font("Monospaced", Font.BOLD, 12));
        clearBtn.setPreferredSize(new Dimension(0, 36));
        clearBtn.setContentAreaFilled(false);
        clearBtn.setBorderPainted(false);
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearAll());

        JPanel btns = new JPanel(new GridLayout(2, 1, 0, 8));
        btns.setOpaque(false);
        btns.add(analyzeBtn);
        btns.add(clearBtn);

        panel.add(dropZone, BorderLayout.NORTH);

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setOpaque(false);
        mid.add(fileCard);
        mid.add(Box.createVerticalStrut(8));
        mid.add(progressBar);
        panel.add(mid, BorderLayout.CENTER);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    // ── Right panel: Stats + Preview ──────────────────────────────────────────
    private JPanel buildRight() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(20, 10, 20, 20));

        // Stats grid
        statsPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        statsPanel.setOpaque(false);

        for (String[] def : STAT_DEFS) {
            Color accent = Color.decode(def[3]);
            JPanel card = buildStatCard(def[0], def[1], def[2], accent);
            statsPanel.add(card);
        }

        // Preview
        JPanel previewCard = new RoundedPanel(12, BORDER_COLOR);
        previewCard.setBackground(BG_CARD);
        previewCard.setLayout(new BorderLayout());
        previewCard.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel previewTitle = new JLabel("DOCUMENT PREVIEW");
        previewTitle.setFont(new Font("Monospaced", Font.BOLD, 11));
        previewTitle.setForeground(TEXT_MUTED);
        previewTitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        previewArea = new JTextArea(6, 0);
        previewArea.setEditable(false);
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewArea.setBackground(BG_CARD);
        previewArea.setForeground(TEXT_PRIMARY);
        previewArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        previewArea.setCaretColor(ACCENT_CYAN);
        previewArea.setText("No document loaded. Select a file to begin analysis.");

        JScrollPane scroll = new JScrollPane(previewArea);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setBackground(BG_CARD);

        previewCard.add(previewTitle, BorderLayout.NORTH);
        previewCard.add(scroll, BorderLayout.CENTER);

        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(previewCard, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatCard(String key, String label, String value, Color accent) {
        JPanel card = new RoundedPanel(10, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60));
        card.setBackground(BG_CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(new CompoundBorder(
            new RoundedBorder(10, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80)),
            new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Monospaced", Font.PLAIN, 10));
        lbl.setForeground(TEXT_MUTED);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Monospaced", Font.BOLD, 18));
        val.setForeground(accent);

        statValues.put(key, val);

        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG_CARD);
        footer.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
            new EmptyBorder(8, 20, 8, 20)
        ));

        statusLabel = new JLabel("Ready — Select a .txt or .pdf file to begin.");
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        statusLabel.setForeground(TEXT_MUTED);

        JLabel hint = new JLabel("DocAnalyzer  ·  Java Swing");
        hint.setFont(new Font("Monospaced", Font.PLAIN, 11));
        hint.setForeground(new Color(0x2E, 0x40, 0x55));

        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(hint, BorderLayout.EAST);
        return footer;
    }

    // ── File Selection ────────────────────────────────────────────────────────
    private void openFileChooser() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Select a Document");
        fc.setFileFilter(new FileNameExtensionFilter("Documents (*.txt, *.pdf)", "txt", "pdf"));
        fc.setAcceptAllFileFilterUsed(false);

        int result = fc.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fc.getSelectedFile();
            fileNameLabel.setText(selectedFile.getName());
            String path = selectedFile.getAbsolutePath();
            filePathLabel.setText(path.length() > 48 ? "..." + path.substring(path.length() - 45) : path);
            dropLabel.setText("File selected ✓");
            analyzeBtn.setEnabled(true);
            setStatus("File loaded: " + selectedFile.getName() + "  — Click ANALYZE to proceed.");
        }
    }

    // ── Analysis ──────────────────────────────────────────────────────────────
    private void analyzeDocument() {
        if (selectedFile == null) return;
        analyzeBtn.setEnabled(false);
        progressBar.setValue(0);
        setStatus("Analyzing…");

        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            String content = "";
            String errorMsg = null;

            @Override protected Void doInBackground() throws Exception {
                publish(10);
                String name = selectedFile.getName().toLowerCase();
                if (name.endsWith(".txt")) {
                    content = Files.readString(selectedFile.toPath());
                } else if (name.endsWith(".pdf")) {
                    content = extractPdfText(selectedFile);
                }
                publish(60);
                Thread.sleep(200); // slight pause for UX
                publish(100);
                return null;
            }

            @Override protected void process(List<Integer> chunks) {
                progressBar.setValue(chunks.get(chunks.size() - 1));
            }

            @Override protected void done() {
                try { get(); } catch (Exception ex) {
                    errorMsg = ex.getMessage();
                }
                if (errorMsg != null) {
                    setStatus("Error: " + errorMsg);
                    analyzeBtn.setEnabled(true);
                    return;
                }
                populateStats(content);
                analyzeBtn.setEnabled(true);
                setStatus("Analysis complete for: " + selectedFile.getName());
            }
        };
        worker.execute();
    }

    private void populateStats(String content) {
        long bytes = selectedFile.length();
        String size = formatSize(bytes);

        String[] words = content.trim().isEmpty() ? new String[0]
                         : content.trim().split("\\s+");
        int wordCount = words.length;
        int charCount = content.length();
        int charNoSpace = content.replaceAll("\\s", "").length();
        long lineCount = content.lines().count();
        long sentences = Arrays.stream(content.split("[.!?]+")).filter(s -> !s.isBlank()).count();

        String longest = Arrays.stream(words)
            .map(w -> w.replaceAll("[^a-zA-Z]", ""))
            .max(Comparator.comparingInt(String::length))
            .orElse("—");

        double avgLen = words.length == 0 ? 0 :
            Arrays.stream(words).mapToInt(String::length).average().orElse(0);

        long unique = Arrays.stream(words)
            .map(w -> w.toLowerCase().replaceAll("[^a-z]", ""))
            .filter(w -> !w.isBlank())
            .distinct().count();

        long paragraphs = Arrays.stream(content.split("\\n\\s*\\n"))
            .filter(p -> !p.isBlank()).count();

        updateStat("fileSize",      size);
        updateStat("wordCount",     String.valueOf(wordCount));
        updateStat("charCount",     String.valueOf(charCount));
        updateStat("charNoSpace",   String.valueOf(charNoSpace));
        updateStat("lineCount",     String.valueOf(lineCount));
        updateStat("sentenceCount", String.valueOf(sentences));
        updateStat("longestWord",   longest.isEmpty() ? "—" : longest);
        updateStat("avgWordLen",    String.format("%.1f", avgLen));
        updateStat("uniqueWords",   String.valueOf(unique));
        updateStat("paragraphs",    String.valueOf(paragraphs));

        String preview = content.length() > 600 ? content.substring(0, 600) + "…" : content;
        previewArea.setText(preview.isBlank() ? "(Empty or binary content)" : preview);
        previewArea.setCaretPosition(0);
    }

    private void updateStat(String key, String value) {
        JLabel lbl = statValues.get(key);
        if (lbl != null) {
            lbl.setText(value);
            // Animate: quick fade via opacity trick using alpha label color
            javax.swing.Timer timer = new javax.swing.Timer(0, null);
            timer.addActionListener(new ActionListener() {
                int step = 0;
                @Override public void actionPerformed(ActionEvent e) {
                    float alpha = Math.min(1f, step / 8f);
                    Color base = lbl.getForeground();
                    lbl.setForeground(new Color(base.getRed(), base.getGreen(), base.getBlue(), (int)(alpha * 255)));
                    if (++step > 8) ((javax.swing.Timer) e.getSource()).stop();
                }
            });
            timer.setDelay(30);
            timer.start();
        }
    }

    // ── PDF text extraction (no external libs needed for basic text PDFs) ─────
    private String extractPdfText(File file) throws IOException {
        // Naive raw-byte extractor for simple text PDFs.
        // For production use, integrate Apache PDFBox.
        byte[] bytes = Files.readAllBytes(file.toPath());
        String raw = new String(bytes, "ISO-8859-1");
        StringBuilder sb = new StringBuilder();

        // Extract text between BT...ET markers (PDF text streams)
        int btIdx;
        int start = 0;
        while ((btIdx = raw.indexOf("BT", start)) != -1) {
            int etIdx = raw.indexOf("ET", btIdx);
            if (etIdx == -1) break;
            String block = raw.substring(btIdx, etIdx);
            // Extract content inside parentheses (Tj / TJ operators)
            int i = 0;
            while (i < block.length()) {
                int open = block.indexOf('(', i);
                if (open == -1) break;
                int close = open + 1;
                while (close < block.length()) {
                    if (block.charAt(close) == ')' && block.charAt(close - 1) != '\\') break;
                    close++;
                }
                if (close < block.length()) {
                    sb.append(block, open + 1, close).append(" ");
                }
                i = close + 1;
            }
            sb.append("\n");
            start = etIdx + 2;
        }
        String extracted = sb.toString().trim();
        return extracted.isEmpty()
            ? "(PDF text extraction limited — install Apache PDFBox for full support)\nFile: " + file.getName()
            : extracted;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void clearAll() {
        selectedFile = null;
        fileNameLabel.setText("No file selected");
        filePathLabel.setText(" ");
        dropLabel.setText("Click to select a document");
        analyzeBtn.setEnabled(false);
        progressBar.setValue(0);
        previewArea.setText("No document loaded. Select a file to begin analysis.");
        for (String[] def : STAT_DEFS) updateStat(def[0], def[2]);
        setStatus("Cleared — Ready.");
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    private String formatSize(long bytes) {
        if (bytes < 1024)         return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    private Font loadFont(float size, int style) {
        return new Font("Monospaced", style, (int) size);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Custom Swing components
    // ─────────────────────────────────────────────────────────────────────────

    static class GradientPanel extends JPanel {
        private final Color from, to;
        GradientPanel(Color from, Color to) { this.from = from; this.to = to; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, from, 0, getHeight(), to));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundedPanel extends JPanel {
        private final int arc;
        private final Color border;
        RoundedPanel(int arc, Color border) { this.arc = arc; this.border = border; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundedBorder extends AbstractBorder {
        private final int arc;
        private final Color color;
        RoundedBorder(int arc, Color color) { this.arc = arc; this.color = color; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(1,1,1,1); }
    }

    // ─────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Dark title bar on supported platforms
        System.setProperty("sun.java2d.uiScale", "1.0");
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        // Override scrollbar & menu defaults
        UIManager.put("ScrollBar.thumb", new Color(0x1E, 0x2D, 0x3D));
        UIManager.put("ScrollBar.track", new Color(0x0D, 0x11, 0x17));

        SwingUtilities.invokeLater(DocumentAnalyzer::new);
    }
}
