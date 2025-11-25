import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

// -----------------------------
// Cell class represents each square in the Minesweeper grid
// -----------------------------
class Cell extends JButton {
    boolean isMine;       // True if the cell contains a mine
    boolean isRevealed;   // True if the cell has been revealed (clicked)
    boolean isFlagged;    // True if the cell is flagged by the player
    int adjacentMines;    // Number of adjacent mines
    int row, col;         // Row and column position in the grid

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.isMine = false;
        this.isRevealed = false;
        this.isFlagged = false;
        this.adjacentMines = 0;

        // Visual styling of each cell
        setFont(new Font("Arial", Font.BOLD, 20));
        setBackground(new Color(180, 180, 180)); // Default color for unrevealed cell
        setOpaque(true);
        setBorder(BorderFactory.createLineBorder(Color.GRAY));
    }
}

// -----------------------------
// Main Minesweeper game class
// -----------------------------
public class Minesweeper extends JFrame {
    private int ROWS, COLS, MINES;  // Grid dimensions and mine count
    private Cell[][] cells;          // 2D array to store all cells
    private boolean gameOver = false;// True if the game has ended
    private Color difficultyColor;   // Background color based on difficulty

    // Constructor
    public Minesweeper(int rows, int cols, int mines, Color diffColor) {
        this.ROWS = rows;
        this.COLS = cols;
        this.MINES = mines;
        this.difficultyColor = diffColor;
        cells = new Cell[ROWS][COLS];

        // Window settings
        setTitle("Minesweeper");
        setSize(Math.min(COLS * 40, 1200), Math.min(ROWS * 40, 800));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(ROWS, COLS));

        // Show instructions when the game starts
        showInstructions();

        // Initialize the board, place mines, calculate numbers
        initializeBoard();
        placeMines();
        calculateAdjacency();

        getContentPane().setBackground(difficultyColor); // Set background by difficulty
        setVisible(true);
    }

    // -----------------------------
    // Show instructions popup
    // -----------------------------
    private void showInstructions() {
        String message = "How to Play Minesweeper:\n\n"
                + "- Left-click a square to reveal it.\n"
                + "- Right-click a square to flag/unflag it as a mine.\n"
                + "- Numbers show how many mines are adjacent.\n"
                + "- Reveal all non-mine squares to win.\n"
                + "- Clicking a mine ends the game.";
        JOptionPane.showMessageDialog(this, message, "Instructions", JOptionPane.INFORMATION_MESSAGE);
    }

    // -----------------------------
    // Initialize the board with cells and attach mouse listeners
    // -----------------------------
    private void initializeBoard() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Cell cell = new Cell(row, col);
                cells[row][col] = cell;
                add(cell);

                // Mouse listener for left-click (reveal) and right-click (flag)
                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (gameOver) return; // Ignore if game over
                        if (SwingUtilities.isRightMouseButton(e)) {
                            toggleFlag(cell);
                        } else {
                            revealCell(cell);
                        }
                        checkWin();
                    }
                });
            }
        }
    }

    // -----------------------------
    // Place mines randomly on the board
    // -----------------------------
    private void placeMines() {
        Random rand = new Random();
        int placed = 0;
        while (placed < MINES) {
            int row = rand.nextInt(ROWS);
            int col = rand.nextInt(COLS);
            if (!cells[row][col].isMine) {
                cells[row][col].isMine = true;
                placed++;
            }
        }
    }

    // -----------------------------
    // Calculate the number of adjacent mines for each cell
    // -----------------------------
    private void calculateAdjacency() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (!cells[row][col].isMine) {
                    int count = 0;
                    // Check all neighbors
                    for (int i = -1; i <= 1; i++) {
                        for (int j = -1; j <= 1; j++) {
                            int r = row + i;
                            int c = col + j;
                            if (r >= 0 && r < ROWS && c >= 0 && c < COLS && cells[r][c].isMine) {
                                count++;
                            }
                        }
                    }
                    cells[row][col].adjacentMines = count;
                }
            }
        }
    }

    // -----------------------------
    // Toggle a flag on a cell (right-click)
    // -----------------------------
    private void toggleFlag(Cell cell) {
        if (!cell.isRevealed) {
            cell.isFlagged = !cell.isFlagged;
            cell.setText(cell.isFlagged ? "F" : "");
            cell.setForeground(Color.RED);
        }
    }

    // -----------------------------
    // Reveal a cell when left-clicked
    // -----------------------------
    private void revealCell(Cell cell) {
        if (cell.isRevealed || cell.isFlagged) return;

        cell.isRevealed = true;
        cell.setEnabled(false);
        cell.setBackground(Color.WHITE); // Revealed cell color

        if (cell.isMine) { // If mine, game over
            cell.setBackground(new Color(200, 0, 0));
            cell.setText("M");
            cell.setForeground(Color.BLACK);
            gameOver();
            return;
        }

        if (cell.adjacentMines > 0) { // Show number
            cell.setText(String.valueOf(cell.adjacentMines));
            cell.setForeground(getNumberColor(cell.adjacentMines));
        } else {
            // Flood fill empty neighbors
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    int r = cell.row + i;
                    int c = cell.col + j;
                    if (r >= 0 && r < ROWS && c >= 0 && c < COLS) {
                        revealCell(cells[r][c]);
                    }
                }
            }
        }
    }

    // -----------------------------
    // Get color for the numbers 1-8
    // -----------------------------
    private Color getNumberColor(int number) {
        switch (number) {
            case 1: return Color.BLUE;
            case 2: return new Color(0, 128, 0);
            case 3: return Color.RED;
            case 4: return new Color(128, 0, 128);
            case 5: return new Color(128, 0, 0);
            case 6: return Color.CYAN;
            case 7: return Color.BLACK;
            case 8: return Color.GRAY;
            default: return Color.BLACK;
        }
    }

    // -----------------------------
    // Handle game over state
    // -----------------------------
    private void gameOver() {
        gameOver = true;
        JOptionPane.showMessageDialog(this, "Game Over!");
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Cell cell = cells[row][col];
                if (cell.isMine) {
                    cell.setText("M");
                    cell.setBackground(new Color(200, 0, 0));
                }
            }
        }
    }

    // -----------------------------
    // Check if the player has won
    // -----------------------------
    private void checkWin() {
        boolean won = true;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Cell cell = cells[row][col];
                if (!cell.isMine && !cell.isRevealed) {
                    won = false;
                    break;
                }
            }
        }
        if (won) {
            gameOver = true;
            JOptionPane.showMessageDialog(this, "You Win!");
        }
    }

    // -----------------------------
    // Main method: select difficulty and launch game
    // -----------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String[] options = {"Easy", "Medium", "Hard"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Select Difficulty",
                    "Minesweeper",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            // Set grid size, mines, and background color based on difficulty
            int rows = 9, cols = 9, mines = 10;
            Color bgColor = new Color(200, 255, 200); // Easy = green
            switch (choice) {
                case 0: rows = 9; cols = 9; mines = 10; bgColor = new Color(200, 255, 200); break;
                case 1: rows = 16; cols = 16; mines = 40; bgColor = new Color(255, 200, 100); break;
                case 2: rows = 16; cols = 30; mines = 99; bgColor = new Color(255, 100, 100); break;
                default: System.exit(0);
            }

            new Minesweeper(rows, cols, mines, bgColor);
        });
    }
}






