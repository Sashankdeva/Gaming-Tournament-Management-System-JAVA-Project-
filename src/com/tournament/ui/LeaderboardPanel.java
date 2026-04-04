package com.tournament.ui;

import com.tournament.dao.PlayerDAO;
import com.tournament.dao.TeamDAO;
import com.tournament.model.Player;
import com.tournament.model.Team;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import com.tournament.util.UITheme;

public class LeaderboardPanel extends JPanel {
    private PlayerDAO playerDAO = new PlayerDAO();
    private TeamDAO teamDAO = new TeamDAO();
    private DefaultTableModel playersTableModel;
    private DefaultTableModel teamsTableModel;
    private JTable playersTable;
    private JTable teamsTable;
    private JComboBox<String> gameBox;
    private JComboBox<String> viewTypeBox;
    private JPanel centerPanel;
    private JPanel teamsPanel;
    private JPanel playersPanel;
    private String role;

    public LeaderboardPanel(MainFrame mainFrame, String role) {
        this.role = role;
        setLayout(new BorderLayout());

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel headerLabel = new JLabel("Global Leaderboards");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        topContainer.add(headerLabel, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        gameBox = new JComboBox<>();
        gameBox.addItem("Select Game");
        for (String g : com.tournament.util.RankManager.getGames())
            gameBox.addItem(g);
        UITheme.setComboBoxPlaceholder(gameBox, "Game");
        topPanel.add(gameBox);

        viewTypeBox = new JComboBox<>(new String[] { "Players", "Teams" });
        UITheme.setComboBoxPlaceholder(viewTypeBox, "View");
        topPanel.add(viewTypeBox);

        topPanel.add(viewTypeBox);

        topContainer.add(topPanel, BorderLayout.CENTER);
        add(topContainer, BorderLayout.NORTH);

        centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // Teams Table
        teamsTableModel = new DefaultTableModel(new String[] { "Team Rank", "Name", "Wins", "Points", "ID" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        teamsTable = new JTable(teamsTableModel);
        teamsTable.getTableHeader().setReorderingAllowed(false);

        // Hide ID column
        teamsTable.getColumnModel().getColumn(4).setMinWidth(0);
        teamsTable.getColumnModel().getColumn(4).setMaxWidth(0);
        teamsTable.getColumnModel().getColumn(4).setWidth(0);

        teamsPanel = new JPanel(new BorderLayout());

        JLabel tLbl = new JLabel("Top Teams", SwingConstants.CENTER);
        tLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        tLbl.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        teamsPanel.add(tLbl, BorderLayout.NORTH);
        teamsPanel.add(new JScrollPane(teamsTable), BorderLayout.CENTER);

        // Players Table
        playersTableModel = new DefaultTableModel(new String[] { "Player Rank", "Name", "Skill Level", "Points", "ID" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        playersTable = new JTable(playersTableModel);
        playersTable.getTableHeader().setReorderingAllowed(false);

        // Hide ID column
        playersTable.getColumnModel().getColumn(4).setMinWidth(0);
        playersTable.getColumnModel().getColumn(4).setMaxWidth(0);
        playersTable.getColumnModel().getColumn(4).setWidth(0);

        playersPanel = new JPanel(new BorderLayout());

        JLabel pLbl = new JLabel("Top Players", SwingConstants.CENTER);
        pLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        pLbl.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        playersPanel.add(pLbl, BorderLayout.NORTH);
        playersPanel.add(new JScrollPane(playersTable), BorderLayout.CENTER);

        // Apply Custom Banned Renderer
        TableCellRenderer bannedRenderer = new BannedCellRenderer();
        playersTable.setDefaultRenderer(Object.class, bannedRenderer);
        teamsTable.setDefaultRenderer(Object.class, bannedRenderer);

        // Set row height and spacing to prevent text clipping
        playersTable.setRowHeight(40);
        playersTable.setIntercellSpacing(new Dimension(1, 6));
        teamsTable.setRowHeight(40);
        teamsTable.setIntercellSpacing(new Dimension(1, 6));

        // Center table headers
        if (playersTable.getTableHeader().getDefaultRenderer() instanceof JLabel) {
            ((JLabel) playersTable.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        }
        if (teamsTable.getTableHeader().getDefaultRenderer() instanceof JLabel) {
            ((JLabel) teamsTable.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        }

        // Set proportional column widths
        // teamsTable: Team Rank, Name, Wins, Points, ID(hidden)
        UITheme.setColumnWidths(teamsTable, new int[] { 1, 4, 2, 2, 0 });
        // playersTable: Player Rank, Name, Skill Level, Points, ID(hidden)
        UITheme.setColumnWidths(playersTable, new int[] { 1, 4, 2, 2, 0 });

        centerPanel.add(playersPanel, BorderLayout.CENTER); // Default

        add(centerPanel, BorderLayout.CENTER);

        gameBox.addActionListener(e -> loadData());

        viewTypeBox.addActionListener(e -> {
            centerPanel.removeAll();
            if ("Players".equals(viewTypeBox.getSelectedItem())) {
                centerPanel.add(playersPanel, BorderLayout.CENTER);
            } else {
                centerPanel.add(teamsPanel, BorderLayout.CENTER);
            }
            centerPanel.revalidate();
            centerPanel.repaint();
        });

        loadData();
    }

    public LeaderboardPanel(MainFrame mainFrame) {
        this(mainFrame, "ADMIN");
    }

    private void loadData() {
        String game = (String) gameBox.getSelectedItem();
        if (game == null || game.equals("Select Game")) {
            teamsTableModel.setRowCount(0);
            playersTableModel.setRowCount(0);
            return;
        }

        String pointsLabel = "Points";
        if (game != null && (game.equalsIgnoreCase("Fortnite") || game.equalsIgnoreCase("PUBG: Battlegrounds")
                || game.equalsIgnoreCase("PUBG"))) {
            pointsLabel = "Placement & Kill Pts";
        }

        teamsTableModel.setColumnIdentifiers(new String[] { "Team Rank", "Name", "Wins", pointsLabel, "ID" });
        teamsTable.getColumnModel().getColumn(4).setMinWidth(0);
        teamsTable.getColumnModel().getColumn(4).setMaxWidth(0);
        teamsTable.getColumnModel().getColumn(4).setWidth(0);

        playersTableModel
                .setColumnIdentifiers(new String[] { "Player Rank", "Name", "Skill Level", pointsLabel, "ID" });
        playersTable.getColumnModel().getColumn(4).setMinWidth(0);
        playersTable.getColumnModel().getColumn(4).setMaxWidth(0);
        playersTable.getColumnModel().getColumn(4).setWidth(0);

        teamsTableModel.setRowCount(0);
        List<Team> teams = teamDAO.getTopTeams(game);
        teamBanReasons.clear();
        for (int i = 0; i < teams.size(); i++) {
            Team t = teams.get(i);
            String displayName = t.getName() + (t.isBanned() ? " (BANNED)" : "");
            String rankDisplay = getMedalRank(i + 1, t.isBanned());
            teamsTableModel.addRow(
                    new Object[] { rankDisplay, displayName, t.getWins(), t.getPoints(), t.getId() });
            if (t.isBanned() && t.getBanReason() != null) {
                teamBanReasons.put(i, t.getBanReason());
            }
        }

        playersTableModel.setRowCount(0);
        List<Player> players = playerDAO.getTopPlayers(game);
        playerBanReasons.clear();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            String banTag = p.isBanned()
                    ? (p.getBanReason() != null && p.getBanReason().startsWith("Team ban:") ? " (TEAM BANNED)"
                            : " (BANNED)")
                    : "";
            String displayName = p.getName() + banTag;
            String rankDisplay = getMedalRank(i + 1, p.isBanned());
            playersTableModel
                    .addRow(new Object[] { rankDisplay, displayName, p.getSkillLevel(), p.getPoints(), p.getId() });
            if (p.isBanned() && p.getBanReason() != null) {
                playerBanReasons.put(i, p.getBanReason());
            }
        }
    }

    public void highlightPlayer(String playerName, String game) {
        // Set game
        gameBox.setSelectedItem(game);

        if (viewTypeBox != null) {
            viewTypeBox.setSelectedItem("Players");
        }

        loadData(); // Ensure UI reflects the data before searching

        for (int i = 0; i < playersTable.getRowCount(); i++) {
            if (playersTable.getValueAt(i, 1).toString().equals(playerName)) {
                playersTable.setRowSelectionInterval(i, i);
                playersTable.scrollRectToVisible(playersTable.getCellRect(i, 0, true));
                break;
            }
        }
    }

    // Ban reason storage for tooltips
    private Map<Integer, String> playerBanReasons = new HashMap<>();
    private Map<Integer, String> teamBanReasons = new HashMap<>();

    private String getMedalRank(int rank, boolean isBanned) {
        if (isBanned)
            return "#" + rank;
        switch (rank) {
            case 1:
                return "[1st] #1";
            case 2:
                return "[2nd] #2";
            case 3:
                return "[3rd] #3";
            default:
                return "#" + rank;
        }
    }

    // Custom renderer for coloring banned entities deeply red + gold/silver/bronze
    // for top 3
    private class BannedCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);

            boolean isBanned = false;

            try {
                String name = table.getModel().getValueAt(table.convertRowIndexToModel(row), 1).toString();
                if (name != null && (name.endsWith("(BANNED)") || name.endsWith("(TEAM BANNED)"))) {
                    isBanned = true;
                }
            } catch (Exception e) {
            }

            if (isBanned) {
                c.setBackground(new Color(80, 20, 20)); // dark red background
                c.setForeground(new Color(255, 100, 100)); // bright red text
                // Set tooltip with ban reason
                Map<Integer, String> reasons = (table == teamsTable) ? teamBanReasons : playerBanReasons;
                String reason = reasons.get(row);
                if (reason != null) {
                    setToolTipText("Ban Reason: " + reason);
                } else {
                    setToolTipText("BANNED");
                }
            } else {
                // Top 3 highlighting
                int modelRow = table.convertRowIndexToModel(row);
                String rankStr = table.getModel().getValueAt(modelRow, 0).toString();
                if (rankStr.equals("[1st] #1") && !isSelected) {
                    c.setBackground(new Color(50, 45, 15));
                    c.setForeground(new Color(255, 215, 0));
                } else if (rankStr.equals("[2nd] #2") && !isSelected) {
                    c.setBackground(new Color(40, 40, 45));
                    c.setForeground(new Color(192, 192, 210));
                } else if (rankStr.equals("[3rd] #3") && !isSelected) {
                    c.setBackground(new Color(45, 35, 20));
                    c.setForeground(new Color(205, 127, 50));
                } else {
                    c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                    c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                }
                setToolTipText(null);
            }

            return c;
        }
    }
}
