package com.tournament.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;
import java.util.prefs.Preferences;

public class UITheme {
    // --- Theme State ---
    public static boolean isDarkMode = true;

    // --- Current Theme Color Palette (Dark Navy Gaming Dashboard) ---
    public static Color bgDark = new Color(15, 25, 35); // Deep navy background
    public static Color bgPanel = new Color(26, 35, 50); // Panel/card background
    public static Color bgSidebar = new Color(12, 18, 25); // Sidebar dark
    public static Color titleBarBg = new Color(10, 15, 22); // Darkest (top bar)
    public static Color textLight = new Color(220, 225, 235); // Primary text
    public static Color textMuted = new Color(120, 135, 155); // Muted text
    public static Color primaryColor = new Color(59, 130, 246); // Accent blue
    public static Color primaryHover = new Color(37, 99, 235); // Darker blue
    public static Color bdColor = new Color(35, 50, 65); // Border color
    public static Color inputBg = new Color(35, 48, 70); // Pop input bg
    public static Color inputBorderColor = new Color(60, 90, 130); // Pop input border
    public static Color errorColor = new Color(239, 68, 68); // Danger / Delete
    public static Color successColor = new Color(16, 185, 129); // Green

    // Stat card accent colors
    public static final Color STAT_BLUE = new Color(59, 130, 246);
    public static final Color STAT_ORANGE = new Color(249, 115, 22);
    public static final Color STAT_GREEN = new Color(34, 197, 94);
    public static final Color STAT_PURPLE = new Color(139, 92, 246);

    /**
     * Call once at startup before any UI is created.
     */
    public static void initLookAndFeel() {
        Preferences prefs = Preferences.userNodeForPackage(UITheme.class);
        isDarkMode = prefs.getBoolean("isDarkMode", true);
        applyColorPalette();

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        applyTheme();
    }

    public static void toggleTheme() {
        isDarkMode = !isDarkMode;
        Preferences prefs = Preferences.userNodeForPackage(UITheme.class);
        prefs.putBoolean("isDarkMode", isDarkMode);
        applyColorPalette();
        applyTheme();
    }

    private static void applyColorPalette() {
        if (isDarkMode) {
            bgDark = new Color(15, 25, 35);
            bgPanel = new Color(26, 35, 50);
            bgSidebar = new Color(12, 18, 25);
            titleBarBg = new Color(10, 15, 22);
            textLight = new Color(220, 225, 235);
            textMuted = new Color(120, 135, 155);
            bdColor = new Color(35, 50, 65);
            inputBg = new Color(20, 28, 40);
            inputBorderColor = new Color(45, 65, 90);
        } else {
            bgDark = new Color(235, 240, 250);
            bgPanel = new Color(255, 255, 255);
            bgSidebar = new Color(225, 230, 240);
            titleBarBg = new Color(215, 220, 230);
            textLight = new Color(30, 30, 40);
            textMuted = new Color(100, 110, 120);
            bdColor = new Color(200, 205, 215);
            inputBg = new Color(240, 245, 250);
            inputBorderColor = new Color(190, 205, 225);
        }
    }
    
    // --- Typography ---
    public static final Font mainFont = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font boldFont = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font titleFont = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font headerFont = new Font("Segoe UI", Font.BOLD, 22);

    /**
     * Applies the UI theme globally to the UIManager
     */
    public static void applyTheme() {

        // Apply custom fonts globally
        FontUIResource fontUIRes = new FontUIResource(mainFont);
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, fontUIRes);
            }
        }

        // Global Component Coloring
        UIManager.put("Panel.background", bgDark);
        UIManager.put("Label.foreground", textLight);

        // Buttons
        UIManager.put("Button.background", primaryColor);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", boldFont);
        UIManager.put("Button.border", new EmptyBorder(10, 20, 10, 20));
        UIManager.put("Button.focus", new Color(0, 0, 0, 0)); // Remove focus ring
        UIManager.put("Button.select", primaryHover);

        // Create a universal compound border that implements UIResource
        javax.swing.border.Border textFieldBorder = new javax.swing.plaf.BorderUIResource.CompoundBorderUIResource(
                new RoundedBorder(inputBorderColor, 32),
                new EmptyBorder(10, 16, 10, 16));

        // TextFields
        UIManager.put("TextField.background", inputBg);
        UIManager.put("TextField.foreground", textLight);
        UIManager.put("TextField.caretForeground", textLight);
        UIManager.put("TextField.border", textFieldBorder);
        UIManager.put("TextField.selectionBackground", primaryColor);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextField.focus", new Color(0, 0, 0, 0));

        // PasswordFields
        UIManager.put("PasswordField.background", inputBg);
        UIManager.put("PasswordField.foreground", textLight);
        UIManager.put("PasswordField.caretForeground", textLight);
        UIManager.put("PasswordField.border", textFieldBorder);
        UIManager.put("PasswordField.selectionBackground", primaryColor);
        UIManager.put("PasswordField.selectionForeground", Color.WHITE);
        UIManager.put("PasswordField.focus", new Color(0, 0, 0, 0));

        // Combo Boxes
        UIManager.put("ComboBox.background", inputBg);
        UIManager.put("ComboBox.foreground", textLight);
        UIManager.put("ComboBox.selectionBackground", new Color(255, 255, 255, 20));
        UIManager.put("ComboBox.selectionForeground", textLight);
        UIManager.put("ComboBox.border", new javax.swing.plaf.BorderUIResource.CompoundBorderUIResource(
                new RoundedBorder(inputBorderColor, 32),
                new EmptyBorder(4, 12, 4, 12)));
        UIManager.put("ComboBox.focus", new Color(0, 0, 0, 0));

        // Tables
        UIManager.put("Table.background", bgPanel);
        UIManager.put("Table.foreground", textLight);
        UIManager.put("Table.selectionBackground", primaryColor);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.gridColor", bdColor);
        UIManager.put("Table.font", mainFont);
        UIManager.put("Table.rowHeight", 50); // Increased from 40 to 50 to prevent font clipping at the bottom
        UIManager.put("Table.showVerticalLines", false);

        // Table Headers
        UIManager.put("TableHeader.background", titleBarBg);
        UIManager.put("TableHeader.foreground", textLight);
        UIManager.put("TableHeader.font", boldFont);
        UIManager.put("TableHeader.cellBorder", BorderFactory.createEmptyBorder(0, 5, 0, 5));

        // Scrollbars & Viewports
        UIManager.put("ScrollBar.background", bgDark);
        UIManager.put("ScrollBar.thumb", bdColor);
        UIManager.put("ScrollBar.track", bgDark);
        UIManager.put("Viewport.background", bgDark); // Fixes the white table background empty areas
        UIManager.put("ScrollPane.background", bgDark);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("Table.scrollPaneBorder", BorderFactory.createEmptyBorder());

        // Tabs
        UIManager.put("TabbedPane.background", bgDark);
        UIManager.put("TabbedPane.foreground", textMuted);
        UIManager.put("TabbedPane.selected", bgPanel);
        UIManager.put("TabbedPane.contentAreaColor", bgPanel);
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        UIManager.put("TabbedPane.selectedForeground", primaryColor);
        UIManager.put("TabbedPane.contentBorderInsets", new java.awt.Insets(0, 0, 0, 0));
        UIManager.put("TabbedPane.tabsOverlapBorder", true);
        UIManager.put("TabbedPane.tabInsets", new java.awt.Insets(8, 20, 8, 20));

        // Inject custom Modern Tab UI
        UIManager.put("TabbedPaneUI", ModernTabbedPaneUI.class.getName());

        // Split Panes
        UIManager.put("SplitPane.background", bgPanel);
        UIManager.put("SplitPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("SplitPane.dividerSize", 5);
        UIManager.put("SplitPaneDivider.border", new EmptyBorder(0, 0, 0, 0));
        UIManager.put("SplitPane.darkShadow", bgPanel);
        UIManager.put("SplitPane.highlight", bgPanel);
        UIManager.put("SplitPane.shadow", bgPanel);
        UIManager.put("SplitPaneDivider.draggingColor", bdColor);

        // Titled Borders
        UIManager.put("TitledBorder.border", new javax.swing.plaf.BorderUIResource.LineBorderUIResource(bdColor));
        UIManager.put("TitledBorder.titleColor", textMuted);

        // Option Panes (Dialogs)
        UIManager.put("OptionPane.background", bgPanel);
        UIManager.put("Panel.background", bgPanel);
        UIManager.put("OptionPane.messageForeground", textLight);

        // Custom Window Decorations (if JFrame.setDefaultLookAndFeelDecorated(true) is
        // used)
        UIManager.put("activeCaption", titleBarBg);
        UIManager.put("activeCaptionText", textLight);
        UIManager.put("activeCaptionBorder", bdColor);
        UIManager.put("inactiveCaption", titleBarBg);
        UIManager.put("inactiveCaptionText", textMuted);
        UIManager.put("inactiveCaptionBorder", bdColor);
        UIManager.put("windowBorder", bdColor);

        // Radio Buttons & CheckBoxes
        UIManager.put("RadioButton.background", bgPanel);
        UIManager.put("RadioButton.foreground", textLight);
        UIManager.put("RadioButton.font", mainFont);
        UIManager.put("RadioButton.focus", new Color(0, 0, 0, 0));

        UIManager.put("CheckBox.background", bgPanel);
        UIManager.put("CheckBox.foreground", textLight);
        UIManager.put("CheckBox.font", mainFont);
        UIManager.put("CheckBox.focus", new Color(0, 0, 0, 0));

        // Global Button UI override for JOptionPane and general buttons
        UIManager.put("ButtonUI", FlatButtonUI.class.getName());
    }

    /**
     * Custom ButtonUI — flat pill-shaped styling for all buttons globally.
     */
    public static class FlatButtonUI extends javax.swing.plaf.basic.BasicButtonUI {
        private static final FlatButtonUI buttonUI = new FlatButtonUI();

        public static javax.swing.plaf.ComponentUI createUI(JComponent c) {
            return buttonUI;
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            AbstractButton btn = (AbstractButton) c;
            btn.setOpaque(false);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setFont(boldFont);
            btn.setForeground(Color.WHITE);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(new EmptyBorder(8, 16, 8, 16));

            if (btn.getBackground() == null || btn.getBackground() instanceof javax.swing.plaf.UIResource) {
                btn.setBackground(primaryColor);
            }
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton btn = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = btn.getBackground();
            if (btn.getModel().isRollover() || btn.getModel().isPressed()) {
                bg = bg.equals(primaryColor) ? primaryHover : bg.darker();
            }

            // Flat solid fill — no gradient, no gloss
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, btn.getWidth(), btn.getHeight(), btn.getHeight(), btn.getHeight());

            super.paint(g, c);
            g2.dispose();
        }
    }

    /**
     * Custom TabbedPaneUI for sleek, borderless modern tabs.
     * Uses a subtle bottom border for the active tab instead of a full enclosing
     * box.
     */
    public static class ModernTabbedPaneUI extends javax.swing.plaf.basic.BasicTabbedPaneUI {
        public static javax.swing.plaf.ComponentUI createUI(JComponent c) {
            return new ModernTabbedPaneUI();
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                boolean isSelected) {
            // Do not paint default 3D borders
            if (isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(primaryColor);
                // Draw a 3px thick indicator line at the bottom of the selected tab
                g2.fillRect(x + 4, y + h - 3, w - 8, 3);
                g2.dispose();
            }
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isSelected) {
                g2.setColor(bgPanel);
            } else {
                g2.setColor(bgDark);
            }

            // Fill background with a slight top rounding
            g2.fillRoundRect(x, y, w, h + 10, 8, 8);
            g2.dispose();
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            // Remove the bounding box around the content area
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex,
                Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            // No dotted focus square
        }
    }

    /**
     * Helper to create styled primary buttons dynamically since Swing's UIManager
     * caching can sometimes conflict with complex borders on hover.
     */
    public static JButton createPrimaryButton(String text) {
        return createButton(text, primaryColor, primaryHover);
    }

    /**
     * Creates a text field with gray placeholder text.
     */
    public static JTextField createTextField(String placeholder) {
        JTextField tf = new JTextField(15) {
            @Override
            protected void paintComponent(Graphics g) {
                // Paint rounded background
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(inputBg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
                g2.dispose();
                
                super.paintComponent(g);
                String p = (String) getClientProperty("placeholder");
                if (p != null && getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2p = (Graphics2D) g.create();
                    g2p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2p.setColor(textMuted);
                    g2p.setFont(getFont().deriveFont(Font.ITALIC));
                    FontMetrics fm = g2p.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2p.drawString(p, getInsets().left, y);
                    g2p.dispose();
                }
            }
        };
        tf.setOpaque(false); // Prevents drawing the sharp rectangular default background
        tf.putClientProperty("placeholder", placeholder);
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                tf.repaint();
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                tf.repaint();
            }
        });
        tf.setPreferredSize(new Dimension(tf.getPreferredSize().width + 20, 42)); // Increased height from 36 to 42,
                                                                                  // added +20 pixel width
        tf.setMargin(new Insets(2, 8, 2, 8)); // Added heavier padding around the text
        return tf;
    }

    /**
     * Creates a password field with gray placeholder text.
     */
    public static JPasswordField createPasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField(15) {
            @Override
            protected void paintComponent(Graphics g) {
                // Paint rounded background
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(inputBg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
                g2.dispose();
                
                super.paintComponent(g);
                String p = (String) getClientProperty("placeholder");
                if (p != null && getPassword().length == 0 && !isFocusOwner()) {
                    Graphics2D g2p = (Graphics2D) g.create();
                    g2p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2p.setColor(textMuted);
                    g2p.setFont(getFont().deriveFont(Font.ITALIC));
                    FontMetrics fm = g2p.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2p.drawString(p, getInsets().left, y);
                    g2p.dispose();
                }
            }
        };
        pf.setOpaque(false); // Prevents drawing the sharp rectangular default background
        pf.putClientProperty("placeholder", placeholder);
        pf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                pf.repaint();
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                pf.repaint();
            }
        });
        pf.setPreferredSize(new Dimension(pf.getPreferredSize().width + 20, 42)); // Increased height from 36 to 42,
                                                                                  // added +20 pixel width
        pf.setMargin(new Insets(2, 8, 2, 8)); // Added heavier padding around the text
        return pf;
    }

    /**
     * Applies a gray placeholder text for comboboxes and fully flattens the UI to
     * remove Metal artifacts.
     */
    public static <T> void setComboBoxPlaceholder(JComboBox<T> box, String placeholder) {
        box.setOpaque(false);
        box.setBackground(new Color(0, 0, 0, 0));
        box.putClientProperty("placeholder", placeholder);

        box.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                // Paint the rounded background before the combo box paints its internals
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(inputBg);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 32, 32);
                g2.dispose();
                super.paint(g, c);
            }
            
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("\u25BC"); // Down arrow
                button.setBackground(new Color(0, 0, 0, 0));
                button.setForeground(textMuted);
                button.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
                button.setFocusPainted(false);
                button.setContentAreaFilled(false);
                button.setOpaque(false);
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return button;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                // Do nothing, we already painted the whole rounded background in paint()
            }
        });

        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {

                // A container to hold the padded text and allow custom rounded painting for
                // selected items
                JPanel panel = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (isSelected && index != -1) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(255, 255, 255, 10)); // Subtle hover tint
                            g2.fillRoundRect(4, 2, getWidth() - 8, getHeight() - 4, 12, 12);
                            g2.dispose();
                        }
                    }
                };
                panel.setOpaque(true);
                panel.setBackground(inputBg);

                boolean isMainDisplay = (index == -1);

                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, false, false);
                label.setOpaque(false); // Let the panel's background show through

                String p = (String) box.getClientProperty("placeholder");
                if (isMainDisplay && value != null && p != null) {
                    label.setText(p + ": " + value.toString());
                }

                label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                label.setForeground(textLight);

                panel.add(label, BorderLayout.CENTER);
                return panel;
            }
        });

        // Add padding to longest string via a custom prototype display value
        box.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                updateComboBoxPrototypeDisplayValue(box);
            }

            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
            }

            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
            }
        });

        // Initialize display value
        updateComboBoxPrototypeDisplayValue(box);

        box.setBackground(inputBg);
        box.setForeground(textLight);
        box.setOpaque(true);
        box.setPreferredSize(null);
    }

    private static <T> void updateComboBoxPrototypeDisplayValue(JComboBox<T> box) {
        String longest = "";
        String p = (String) box.getClientProperty("placeholder");
        if (p != null) {
            longest = p + ": ";
        }

        for (int i = 0; i < box.getItemCount(); i++) {
            T item = box.getItemAt(i);
            if (item != null) {
                String str = item.toString();
                if (str.length() > longest.length()) {
                    longest = str;
                }
            }
        }

        // Add extra spaces for the arrow and scrollbar padding
        longest += "      ";

        // Cast hack to set prototype
        @SuppressWarnings("unchecked")
        JComboBox<String> strBox = (JComboBox<String>) (JComboBox<?>) box;
        strBox.setPrototypeDisplayValue(longest);
    }

    public static JButton createButton(String text, Color bg, Color hover) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        // Hover effects handled by custom UI
        return btn;
    }

    /**
     * Wraps a component with padding and standard panel background.
     */
    public static JPanel wrapPadded(JComponent comp, int padding) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(bgPanel);
        p.setBorder(new EmptyBorder(padding, padding, padding, padding));
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    public static class RoundedBorder implements javax.swing.border.Border, javax.swing.plaf.UIResource {
        private Color color;
        private int radius;

        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }

    public static void centerTableText(JTable table) {
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setVerticalAlignment(SwingConstants.CENTER);
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, centerRenderer);
        table.setDefaultRenderer(String.class, centerRenderer);
        table.setDefaultRenderer(Integer.class, centerRenderer);
        table.setRowHeight(40);
        table.setIntercellSpacing(new Dimension(1, 6));

        if (table.getTableHeader().getDefaultRenderer() instanceof JLabel) {
            ((JLabel) table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    /**
     * Sets preferred column widths proportionally.
     * Pass an array of relative weights, one per column.
     * E.g. {1, 3, 3, 1, 2, 2} gives Name/Game 3x the space of ID.
     */
    public static void setColumnWidths(JTable table, int[] weights) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        javax.swing.table.TableColumnModel cm = table.getColumnModel();
        int total = 0;
        for (int w : weights)
            total += w;
        int tableWidth = 900; // reasonable default reference width
        for (int i = 0; i < Math.min(weights.length, cm.getColumnCount()); i++) {
            int colWidth = (tableWidth * weights[i]) / total;
            cm.getColumn(i).setPreferredWidth(colWidth);
        }
    }
}
