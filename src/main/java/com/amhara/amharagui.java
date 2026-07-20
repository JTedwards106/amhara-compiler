package com.amhara;

import com.amhara.grammar.TokenLister;
import com.amhara.grammar.Yylex;
import com.amhara.grammar.parser;
import com.amhara.node.AstPrinter;
import com.amhara.node.ProgramNode;
import com.amhara.node.RunEnv;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class amharagui extends JFrame {

    // ---- Palette (Catppuccin-Mocha inspired) ----
    private static final Color BG_DARK = new Color(30, 30, 46);
    private static final Color BG_PANEL = new Color(24, 24, 37);
    private static final Color BG_EDITOR = new Color(17, 17, 27);
    private static final Color ACCENT_PURPLE = new Color(203, 166, 247);
    private static final Color ACCENT_PINK = new Color(245, 194, 231);
    private static final Color ACCENT_TEAL = new Color(148, 226, 213);
    private static final Color ACCENT_AQUA = new Color(0, 210, 200);
    private static final Color ACCENT_YELLOW = new Color(249, 226, 175);
    private static final Color ACCENT_GREEN = new Color(166, 227, 161);
    private static final Color ACCENT_RED = new Color(243, 139, 168);
    private static final Color ACCENT_BLUE = new Color(137, 180, 250);
    private static final Color TEXT_DIM = new Color(127, 132, 156);

    private static final Pattern TREE_PREFIX = Pattern.compile("^[\\s\u2502\u251c\u2514\u2500]*");
    private static final Random RANDOM = new Random();
    private static final String[] SUCCESS_LINES = {
            "Nice - You did that!",
            "Parsed clean, no errors.",
            "Tokens collected, AST assembled and it was smoothly done.",
            "Error where?  You must be dreaming.",
            "Compiler worked - Finally, I was tired.",
            "Ran first try. no debugging to do."
    };

    // The main GUI components
    private final JTextArea sourceArea = new JTextArea();
    private final JTextPane tokensPane = new JTextPane();
    private final JTextPane astPane = new JTextPane();
    private final JTextArea llmPane = new JTextArea();
    private final JTextArea consoleArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("I'm waiting... let's go");

    // code 1
    private static final String SAMPLE_1 = """
            let A = 20
            let B = 40
            let C = A + B * B
            try
            let D = C / 0
            catch
            display "Error: Division by zero attempted but not allowed."
            display "The result is " C
            end
            """;

    // code 2
    private static final String SAMPLE_2 = """
            let X = 100
            function showX()
            display "X = " X
            end
            function outer()
            let X = 50
            showX()
            end
            showX()
            outer()
            """;

    // Component of what builds the pop up display
    public amharagui() {
        super("Amhara Compiler");
        applyNimbusIfAvailable();
        setIconImage(buildAppIcon());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);

        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.add(buildHeader());
        topStack.add(buildToolbar());

        root.add(topStack, BorderLayout.NORTH);
        root.add(buildMainSplit(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);
        sourceArea.setText(SAMPLE_1);
    }

    // ---- Fonts----

    private static Font monoFont(int style, int size) {
        return pickFont(new String[] { "JetBrains Mono", "Fira Code", "Consolas", "Menlo" }, Font.MONOSPACED, style,
                size);
    }

    private static Font uiFont(int style, int size) {
        return pickFont(new String[] { "Segoe UI Semibold", "Segoe UI", "Verdana" }, Font.SANS_SERIF, style, size);
    }

    private static Font pickFont(String[] preferred, String fallback, int style, int size) {
        List<String> installed = List
                .of(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : preferred) {
            if (installed.contains(name))
                return new Font(name, style, size);
        }
        return new Font(fallback, style, size);
    }

    private void applyNimbusIfAvailable() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // go back to default
        }
        // JMenu/JMenuItem, so the menu bar text stays dark-on-dark unless we
        // override these UI defaults directly before the menu bar is built.
        UIManager.put("MenuBar.background", BG_PANEL);
        UIManager.put("MenuBar.foreground", TEXT_DIM);
        UIManager.put("Menu.background", BG_PANEL);
        UIManager.put("Menu.foreground", TEXT_DIM);
        UIManager.put("Menu.selectionForeground", BG_DARK);
        UIManager.put("Menu.selectionBackground", ACCENT_AQUA);
        UIManager.put("MenuItem.background", BG_PANEL);
        UIManager.put("MenuItem.foreground", TEXT_DIM);
        UIManager.put("MenuItem.selectionForeground", BG_DARK);
        UIManager.put("MenuItem.selectionBackground", ACCENT_AQUA);
        UIManager.put("PopupMenu.background", BG_PANEL);
    }

    // this block of code creates the Amhara icon
    private Image buildAppIcon() {
        BufferedImage img = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(ACCENT_PURPLE);
        g.fillOval(2, 2, 44, 44);
        g.setColor(BG_DARK);
        g.setFont(uiFont(Font.BOLD, 26));
        FontMetrics fm = g.getFontMetrics();
        String letter = "A";
        int tx = (48 - fm.stringWidth(letter)) / 2;
        int ty = (48 - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(letter, tx, ty);
        g.dispose();
        return img;
    }

    // ---- Layout ----

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(0, 0, ACCENT_PURPLE, getWidth(), getHeight(), ACCENT_BLUE);
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(getWidth() - 90, -30, 140, 140);
                g2.fillOval(getWidth() - 220, 20, 70, 70);
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(10, 78));
        header.setOpaque(false);

        JLabel title = new JLabel("  Amhara Compiler");
        title.setFont(uiFont(Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("  1 Amhara, Never 2!!");
        subtitle.setFont(uiFont(Font.ITALIC, 13));
        subtitle.setForeground(new Color(255, 255, 255, 210));

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(Box.createVerticalStrut(10));
        textStack.add(title);
        textStack.add(subtitle);

        header.add(textStack, BorderLayout.WEST);
        return header;
    }

    private JComponent buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bar.setBackground(BG_PANEL);

        JButton runButton = fancyButton("Run", ACCENT_AQUA, BG_DARK);
        runButton.addActionListener(e -> runSource());

        JButton clearButton = fancyButton("Clear Output", ACCENT_RED, BG_DARK);
        clearButton.addActionListener(e -> clearOutputTabs());

        bar.add(runButton);
        bar.add(clearButton);
        return bar;
    }

    private JButton fancyButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(uiFont(Font.BOLD, 14));
        b.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorderPainted(false);
        Color hover = bg.brighter();
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(bg);
            }
        });
        return b;
    }

    // separates the sample codes from the parse tree
    private JSplitPane buildMainSplit() {
        sourceArea.setFont(monoFont(Font.PLAIN, 14));
        sourceArea.setBackground(BG_EDITOR);
        sourceArea.setForeground(TEXT_DIM);
        sourceArea.setCaretColor(ACCENT_TEAL);
        sourceArea.setSelectionColor(ACCENT_PURPLE);
        sourceArea.setSelectedTextColor(BG_DARK);
        sourceArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane sourceScroll = new JScrollPane(sourceArea);
        sourceScroll.setBorder(titledBorder("Amhara Source", ACCENT_TEAL));
        sourceScroll.getViewport().setBackground(BG_EDITOR);

        for (JTextPane pane : List.of(tokensPane, astPane)) {
            pane.setFont(monoFont(Font.PLAIN, 13));
            pane.setBackground(BG_EDITOR);
            pane.setForeground(TEXT_DIM);
            pane.setEditable(false);
            pane.setBorder(new EmptyBorder(8, 8, 8, 8));
        }

        llmPane.setFont(monoFont(Font.PLAIN, 13));
        llmPane.setBackground(BG_EDITOR);
        llmPane.setForeground(ACCENT_BLUE);
        llmPane.setEditable(false);
        llmPane.setLineWrap(true);
        llmPane.setWrapStyleWord(true);
        llmPane.setBorder(new EmptyBorder(8, 8, 8, 8));

        consoleArea.setFont(monoFont(Font.PLAIN, 13));
        consoleArea.setBackground(BG_EDITOR);
        consoleArea.setForeground(ACCENT_RED);
        consoleArea.setEditable(false);
        consoleArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JTabbedPane outputTabs = new JTabbedPane();
        outputTabs.setFont(uiFont(Font.BOLD, 13));
        outputTabs.setBackground(BG_PANEL);
        outputTabs.setForeground(TEXT_DIM);
        outputTabs.addTab("Tokens", scrolled(tokensPane));
        outputTabs.addTab("AST", scrolled(astPane));
        outputTabs.addTab("LLM Output", scrolled(llmPane));
        outputTabs.addTab("Console / Errors", scrolled(consoleArea));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sourceScroll, outputTabs);
        split.setResizeWeight(0.45);
        split.setBackground(BG_DARK);
        split.setBorder(null);
        split.setContinuousLayout(true);
        return split;
    }

    private JScrollPane scrolled(JComponent inner) {
        JScrollPane sp = new JScrollPane(inner);
        sp.getViewport().setBackground(BG_EDITOR);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private TitledBorder titledBorder(String title, Color color) {
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleColor(color);
        border.setTitleFont(uiFont(Font.BOLD, 13));
        return border;
    }

    private JComponent buildStatusBar() {
        statusLabel.setBorder(new EmptyBorder(8, 14, 8, 14));
        statusLabel.setFont(uiFont(Font.PLAIN, 13));
        statusLabel.setForeground(TEXT_DIM);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(BG_PANEL);
        return statusLabel;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(BG_PANEL);

        JMenu fileMenu = new JMenu("File");
        JMenuItem open = new JMenuItem("Open...");
        JMenuItem save = new JMenuItem("Save As...");
        JMenuItem exit = new JMenuItem("Exit");
        open.addActionListener(e -> openFile());
        save.addActionListener(e -> saveFile());
        exit.addActionListener(e -> dispose());
        fileMenu.add(open);
        fileMenu.add(save);
        fileMenu.addSeparator();
        fileMenu.add(exit);

        JMenu samplesMenu = new JMenu("Samples");
        JMenuItem sample1 = new JMenuItem("Sample 1: arithmetic + try/catch");
        JMenuItem sample2 = new JMenuItem("Sample 2: scope and binding demo");
        sample1.addActionListener(e -> sourceArea.setText(SAMPLE_1));
        sample2.addActionListener(e -> sourceArea.setText(SAMPLE_2));
        samplesMenu.add(sample1);
        samplesMenu.add(sample2);

        for (JMenu m : List.of(fileMenu, samplesMenu)) {
            m.setForeground(TEXT_DIM);
        }

        menuBar.add(fileMenu);
        menuBar.add(samplesMenu);
        return menuBar;
    }

    // ---- Actions ----

    private void runSource() {
        clearOutputTabs();
        String source = sourceArea.getText();
        consoleArea.setForeground(ACCENT_GREEN);

        llmPane.setText("Asking Gemini what this program should print...");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return queryLlmExpectedOutput(source);
            }

            @Override
            protected void done() {
                try {
                    llmPane.setText(get());
                } catch (Exception ex) {
                    llmPane.setText("LLM comparison failed: " + ex.getMessage()
                            + "\n\n(Check that the GEMINI_API_KEY environment variable is set.)");
                }
            }
        }.execute();

        try {
            renderTokens(TokenLister.listTokens(source));
        } catch (Exception tokenEx) {
            appendStyled(tokensPane, "Could not tokenize source: " + tokenEx.getMessage(), ACCENT_RED, false);
        }

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream stdoutBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream stderrBuffer = new ByteArrayOutputStream();
        PrintStream capturedOut = new PrintStream(stdoutBuffer, true, StandardCharsets.UTF_8);
        PrintStream capturedErr = new PrintStream(stderrBuffer, true, StandardCharsets.UTF_8);

        System.setOut(capturedOut);
        System.setErr(capturedErr);

        try {
            StringReader reader = new StringReader(source);
            Yylex lexer = new Yylex(reader);
            parser p = new parser(lexer);
            Object parseResult = p.parse().value;

            if (!(parseResult instanceof ProgramNode root)) {
                throw new IllegalStateException("Parsing did not produce a runnable program.");
            }

            renderAst(AstPrinter.print(root));

            root.eval(new RunEnv());

            String stdoutText = stdoutBuffer.toString(StandardCharsets.UTF_8).trim();
            String stderrText = stderrBuffer.toString(StandardCharsets.UTF_8).trim();

            if (!stdoutText.isEmpty()) {
                consoleArea.append(stdoutText + System.lineSeparator());
            }
            if (!stderrText.isEmpty()) {
                consoleArea.append("\nDiagnostics:\n" + stderrText + System.lineSeparator());
                consoleArea.setForeground(ACCENT_RED);
                statusLabel.setForeground(ACCENT_RED);
                statusLabel.setText("Execution completed with diagnostics.");
            } else {
                consoleArea.append("\n--- Execution Finished Successfully ---" + System.lineSeparator());
                statusLabel.setForeground(ACCENT_GREEN);
                statusLabel.setText("Program executed successfully.");
            }
        } catch (com.amhara.node.AmharaRuntimeException runEx) {
            consoleArea.append("> " + runEx.getMessage() + System.lineSeparator());
            consoleArea.setForeground(ACCENT_RED);
            statusLabel.setForeground(ACCENT_RED);
            statusLabel.setText("Runtime error. Check the console.");
        } catch (Exception ex) {
            consoleArea.append("Error: " + ex.getMessage() + System.lineSeparator());
            if (ex.getCause() != null) {
                consoleArea.append("Cause: " + ex.getCause().getMessage() + System.lineSeparator());
            }
            String stderrText = stderrBuffer.toString(StandardCharsets.UTF_8).trim();
            if (!stderrText.isEmpty()) {
                consoleArea.append("\nDiagnostics:\n" + stderrText + System.lineSeparator());
            }
            consoleArea.setForeground(ACCENT_RED);
            statusLabel.setForeground(ACCENT_RED);
            statusLabel.setText("Execution failed. Check the console.");
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    /**
     * Calls the Gemini API and asks it to predict what the given Amhara source
     * program should print, so it can be eyeballed against the interpreter's
     * actual output in the "LLM Output" tab.
     *
     * Requires the GEMINI_API_KEY environment variable to be set.
     */
    private String queryLlmExpectedOutput(String source) throws Exception {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY environment variable is not set.");
        }

        String promptSpec = """
                You are simulating an interpreter for a small imperative language called Amhara.
                Rules:
                  - "let X = expr" declares/binds X in the current lexical scope.
                  - "X = expr" assigns to the nearest enclosing X.
                  - "display expr expr ..." prints each expression's value concatenated together, followed by a newline.
                  - "function name(params) ... end" declares a function; calls use name(args).
                  - Scope is lexical/static: a "let" inside a function is local to that call and does not affect same-named variables outside it.
                  - "try ... catch ... end" catches runtime errors (e.g. division by zero) and runs the catch block instead.
                  - Arithmetic: standard +,-,*,/ with * and / binding tighter, left-to-right otherwise.

                Given the Amhara source code below, respond with ONLY the exact text you predict this program would print to the console when run, one line per display, and nothing else (no commentary, no markdown fences, no explanation).

                Source code:
                %s
                """
                .formatted(source);

        String body = "{"
                + "\"contents\":[{\"parts\":[{\"text\":\"" + jsonEscape(promptSpec) + "\"}]}],"
                + "\"generationConfig\":{"
                + "\"thinkingConfig\":{\"thinkingBudget\":0},"
                + "\"maxOutputTokens\":256"
                + "}"
                + "}";

        // NOTE: check aistudio.google.com for the current model name you have access
        // to (e.g. gemini-3.5-flash, gemini-3.5-pro) - swap it in below if this 404s.
        String model = "gemini-3.5-flash";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                        + model + ":generateContent?key=" + apiKey))
                .timeout(Duration.ofSeconds(30))
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Gemini API returned HTTP " + response.statusCode() + ": " + response.body());
        }

        String text = extractFirstTextField(response.body());
        if (text == null) {
            throw new IllegalStateException("Could not find a text field in the API response:\n" + response.body());
        }
        return text;
    }

    /**
     * Minimal hand-rolled extraction of the first "text":"..." field from a JSON
     * response body, with JSON escape-sequence decoding. Avoids adding a full
     * JSON library dependency just for this one lookup.
     */
    private static final Pattern TEXT_FIELD_PATTERN = Pattern.compile("\"text\"\\s*:\\s*\"");

    private static String extractFirstTextField(String json) {
        Matcher m = TEXT_FIELD_PATTERN.matcher(json);
        if (!m.find())
            return null;
        int start = m.end();
        StringBuilder sb = new StringBuilder();
        boolean escape = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escape) {
                switch (c) {
                    case 'n' -> sb.append('\n');
                    case 't' -> sb.append('\t');
                    case 'r' -> sb.append('\r');
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    default -> sb.append(c);
                }
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String jsonEscape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String pad(String s, int width) {
        if (s.length() >= width) {
            return s;
        }
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private void renderTokens(List<TokenLister.TokenInfo> tokens) {
        for (TokenLister.TokenInfo t : tokens) {
            appendStyled(tokensPane, pad(t.name, 15), colorForToken(t.name), true);
            appendStyled(tokensPane, " '" + t.lexeme + "'", TEXT_DIM, false);
            appendStyled(tokensPane, "   (line " + t.line + ")\n", TEXT_DIM, false);
        }
    }

    private void renderAst(String astText) {
        for (String line : astText.split("\n", -1)) {
            if (line.isEmpty()) {
                continue;
            }
            Matcher m = TREE_PREFIX.matcher(line);
            String prefix = "";
            if (m.find()) {
                prefix = m.group();
            }
            String label = line.substring(prefix.length());
            appendStyled(astPane, prefix, TEXT_DIM, false);
            appendStyled(astPane, label + "\n", colorForAstLabel(label), label.startsWith("Program"));
        }
    }

    private Color colorForToken(String tokenName) {
        return switch (tokenName) {
            case "LET", "FUNCTION", "END", "RETURN", "DISPLAY", "TRY", "CATCH" -> ACCENT_PURPLE;
            case "IDENTIFIER" -> ACCENT_BLUE;
            case "NUMBER" -> ACCENT_YELLOW;
            case "STRING_LITERAL" -> ACCENT_GREEN;
            case "ASSIGN", "PLUS", "MINUS", "MULT", "DIV", "LPAREN", "RPAREN", "COMMA" -> ACCENT_PINK;
            case "EOF" -> TEXT_DIM;
            default -> TEXT_DIM;
        };
    }

    private Color colorForAstLabel(String label) {
        if (label.startsWith("Program"))
            return ACCENT_PURPLE;
        if (label.startsWith("Declaration") || label.startsWith("Assignment"))
            return ACCENT_BLUE;
        if (label.startsWith("OutputStmt"))
            return ACCENT_GREEN;
        if (label.startsWith("TryCatch"))
            return ACCENT_RED;
        if (label.startsWith("FunctionDecl") || label.startsWith("FunctionCall"))
            return ACCENT_PINK;
        if (label.startsWith("ReturnStmt"))
            return ACCENT_PINK;
        if (label.startsWith("Plus") || label.startsWith("Minus") || label.startsWith("Times")
                || label.startsWith("Divide") || label.startsWith("Negate") || label.startsWith("Number")) {
            return ACCENT_YELLOW;
        }
        if (label.startsWith("String"))
            return ACCENT_GREEN;
        if (label.startsWith("Identifier"))
            return ACCENT_BLUE;
        return TEXT_DIM;
    }

    private void appendStyled(JTextPane pane, String text, Color color, boolean bold) {
        StyledDocument doc = pane.getStyledDocument();
        SimpleAttributeSet set = new SimpleAttributeSet();
        StyleConstants.setForeground(set, color);
        StyleConstants.setBold(set, bold);
        try {
            doc.insertString(doc.getLength(), text, set);
        } catch (BadLocationException ignored) {
            // never happens when inserting at doc.getLength()
        }
    }

    /**
     * Prints the offending source line (1-based) followed by a descriptive
     * error message, e.g.:
     * > let D = C/0
     * > Error: Unexpected token
     */
    private void appendSourceLineError(String source, int line, String message) {
        String[] lines = source.split("\n", -1);
        int idx = line - 1;
        String lineText = (idx >= 0 && idx < lines.length) ? lines[idx].strip() : "";
        if (!lineText.isEmpty()) {
            consoleArea.append("> " + lineText + System.lineSeparator());
        }
        consoleArea.append("> Error: " + message + System.lineSeparator());
        consoleArea.setForeground(ACCENT_RED);
    }

    private void reportError(String kind, String message) {
        consoleArea.setText(kind + ":\n" + message);
        statusLabel.setForeground(ACCENT_RED);
        statusLabel.setText(kind + " - check the Console / Errors tab.");
    }

    private void clearOutputTabs() {
        tokensPane.setText("");
        astPane.setText("");
        llmPane.setText("");
        consoleArea.setText("");
        statusLabel.setForeground(TEXT_DIM);
        statusLabel.setText("I'm waiting... let's go");
    }

    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File f = chooser.getSelectedFile();
                sourceArea.setText(Files.readString(f.toPath(), StandardCharsets.UTF_8));
                statusLabel.setForeground(TEXT_DIM);
                statusLabel.setText("Loaded " + f.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not open file: " + ex.getMessage(),
                        "Open Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File f = chooser.getSelectedFile();
                Files.writeString(f.toPath(), sourceArea.getText(), StandardCharsets.UTF_8);
                statusLabel.setForeground(TEXT_DIM);
                statusLabel.setText("Saved " + f.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not save file: " + ex.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ---- Entry point ----

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new amharagui().setVisible(true));
    }
}