import java.util.Scanner;
import java.util.Random;

/**
 * Clase principal que gestiona el juego Hundir la Flota.
 * Implementa la lógica de turnos, gestión de tableros y disparos.
 */


/**
 * Motor del juego que controla el flujo principal.
 */
class GameEngine {
    private Board playerBoard;
    private Board cpuBoard;
    private Scanner scanner;
    private static final int BOARD_SIZE = 10;

    public GameEngine() {
        this.playerBoard = new Board(BOARD_SIZE);
        this.cpuBoard = new Board(BOARD_SIZE);
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=== BIENVENIDO A HUNDIR LA FLOTA ===");

        // Inicialización y colocación de barcos
        setupBoards();

        boolean gameOver = false;
        while (!gameOver) {
            // Turno del jugador
            renderStatus();
            playerTurn();
            if (cpuBoard.allShipsSunk()) {
                System.out.println("¡FELICIDADES! Has hundido toda la flota enemiga.");
                gameOver = true;
                break;
            }

            // Turno de la CPU
            cpuTurn();
            if (playerBoard.allShipsSunk()) {
                System.out.println("LO SIENTO. La CPU ha ganado la partida.");
                gameOver = true;
            }
        }
        System.out.println("Fin de la partida.");
    }

    private void setupBoards() {
        // En esta versión, colocamos barcos de forma automática para agilizar
        int[] shipSizes = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};
        playerBoard.placeShipsRandomly(shipSizes);
        cpuBoard.placeShipsRandomly(shipSizes);
        System.out.println("Los barcos han sido desplegados estratégicamente.");
    }

    private void renderStatus() {
        System.out.println("\nTU TABLERO:");
        playerBoard.display(false);
        System.out.println("\nTABLERO ENEMIGO (Radares):");
        cpuBoard.display(true); // Ocultar barcos enemigos
    }

    private void playerTurn() {
        boolean validShot = false;
        while (!validShot) {
            System.out.print("\nIntroduce coordenadas de ataque (Ej: A5 o 0 5): ");
            String input = scanner.nextLine().toUpperCase();

            try {
                int row, col;
                if (input.matches("[A-J][0-9]")) {
                    row = input.charAt(0) - 'A';
                    col = Character.getNumericValue(input.charAt(1));
                } else {
                    String[] parts = input.split(" ");
                    row = Integer.parseInt(parts[0]);
                    col = Integer.parseInt(parts[1]);
                }

                if (cpuBoard.receiveShot(row, col)) {
                    System.out.println(">>> ¡TOCADO!");
                    validShot = true;
                } else {
                    System.out.println(">>> AGUA.");
                    validShot = true;
                }
            } catch (Exception e) {
                System.out.println("Coordenadas inválidas. Inténtalo de nuevo.");
            }
        }
    }

    private void cpuTurn() {
        Random rand = new Random();
        boolean validShot = false;
        while (!validShot) {
            int r = rand.nextInt(BOARD_SIZE);
            int c = rand.nextInt(BOARD_SIZE);
            if (!playerBoard.isAlreadyShot(r, c)) {
                System.out.print("La CPU ataca en (" + r + ", " + c + "): ");
                if (playerBoard.receiveShot(r, c)) {
                    System.out.println("¡TE HAN DADO!");
                } else {
                    System.out.println("Agua para la CPU.");
                }
                validShot = true;
            }
        }
    }
}

/**
 * Representa el tablero de juego.
 */
class Board {
    private char[][] grid;
    private int size;
    private int totalShipParts;
    private int hitsReceived;

    // Constantes de visualización
    private static final char EMPTY = '~';
    private static final char SHIP = 'B';
    private static final char HIT = 'X';
    private static final char MISS = 'O';

    public Board(int size) {
        this.size = size;
        this.grid = new char[size][size];
        this.hitsReceived = 0;
        this.totalShipParts = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = EMPTY;
            }
        }
    }

    public void display(boolean hideShips) {
        System.out.print("  ");
        for (int i = 0; i < size; i++) System.out.print(i + " ");
        System.out.println();

        for (int i = 0; i < size; i++) {
            System.out.print((char)('A' + i) + " ");
            for (int j = 0; j < size; j++) {
                char current = grid[i][j];
                if (hideShips && current == SHIP) {
                    System.out.print(EMPTY + " ");
                } else {
                    System.out.print(current + " ");
                }
            }
            System.out.println();
        }
    }

    public boolean isAlreadyShot(int r, int c) {
        return grid[r][c] == HIT || grid[r][c] == MISS;
    }

    public boolean receiveShot(int r, int c) {
        if (grid[r][c] == SHIP) {
            grid[r][c] = HIT;
            hitsReceived++;
            return true;
        } else if (grid[r][c] == EMPTY) {
            grid[r][c] = MISS;
        }
        return false;
    }

    public boolean allShipsSunk() {
        return hitsReceived >= totalShipParts;
    }

    public void placeShipsRandomly(int[] shipSizes) {
        Random rand = new Random();
        for (int length : shipSizes) {
            boolean placed = false;
            while (!placed) {
                int row = rand.nextInt(size);
                int col = rand.nextInt(size);
                boolean horizontal = rand.nextBoolean();

                if (canPlaceShip(row, col, length, horizontal)) {
                    for (int i = 0; i < length; i++) {
                        if (horizontal) grid[row][col + i] = SHIP;
                        else grid[row + i][col] = SHIP;
                    }
                    totalShipParts += length;
                    placed = true;
                }
            }
        }
    }

    private boolean canPlaceShip(int row, int col, int length, boolean horizontal) {
        if (horizontal) {
            if (col + length > size) return false;
            for (int i = 0; i < length; i++) {
                if (grid[row][col + i] != EMPTY) return false;
            }
        } else {
            if (row + length > size) return false;
            for (int i = 0; i < length; i++) {
                if (grid[row + i][col] != EMPTY) return false;
            }
        }
        return true;
    }
}
