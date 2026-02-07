import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

public class Queens {

    static class Pos {
        int r, c;
        Pos(int r, int c) { this.r = r; this.c = c; }
    }

    static char[][] board;
    static int N;
    static Map<Character, List<Pos>> regionCells = new HashMap<>();
    static List<Character> regions = new ArrayList<>();
    static Map<Character, Color> regionColors = new HashMap<>();


    static long checked = 0;
    static List<Pos> solution = null;
    static long startTime, endTime;
    static boolean inputFromImage = false;

    // cek apakah penempatan ratu aman
    static boolean isSafe(List<Pos> queens) {
    for (int i = 0; i < queens.size(); i++) {
        Pos a = queens.get(i);

        for (int j = i + 1; j < queens.size(); j++) {
            Pos b = queens.get(j);

            // Baris & kolom
            if (a.r == b.r || a.c == b.c)
                return false;

            int dr = Math.abs(a.r - b.r);
            int dc = Math.abs(a.c - b.c);
            // adjacent
            if (dr <= 1 && dc <= 1)
                return false;
        }
    }
    return true;
}

    // brute force penempatan ratu
    static void bruteForce(int idx, List<Pos> current) {
        if (solution != null) return;

        if (idx == regions.size()) {
            checked++;
            if (isSafe(current)) solution = new ArrayList<>(current);
            return;
        }

        char region = regions.get(idx);
        for (Pos p : regionCells.get(region)) {
            current.add(p);
            checked++;

            if (checked % 200 == 0)
                liveUpdate(current);

            if (isSafe(current))
                bruteForce(idx + 1, current);

            current.remove(current.size() - 1);
            if (solution != null) return;
        }
    }

    // live update tampilan di console
    static void liveUpdate(List<Pos> queens) {
        clearConsole();
        char[][] temp = copyBoard(board);
        for (Pos q : queens) temp[q.r][q.c] = '#';

        System.out.println("Iterasi ke-" + checked);
        printBoard(temp);

        try { Thread.sleep(100); } catch (Exception e) {}
    }

    // import papan dari image
    static char[][] boardFromImage(String path, int N) throws Exception {
        inputFromImage = true;
        BufferedImage img = ImageIO.read(new File(path));

        int cellW = img.getWidth() / N;
        int cellH = img.getHeight() / N;

        char[][] board = new char[N][N];
        Map<Integer, Character> colorToChar = new HashMap<>();
        char nextChar = 'A';

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                int x = c * cellW + cellW / 2;
                int y = r * cellH + cellH / 2;

                int rgb = img.getRGB(x, y);

                if (!colorToChar.containsKey(rgb)) {
                    char region = nextChar++;
                    colorToChar.put(rgb, region);
                    regionColors.put(region, new Color(rgb));
                }

                board[r][c] = colorToChar.get(rgb);
            }
        }
        return board;
    }

    // export solusi ke image
    static void saveSolutionImage(
            char[][] board,
            List<Pos> queens,
            String path
    ) throws Exception {

        int cell = 60;
        int size = board.length * cell;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        for (int r = 0; r < board.length; r++) {
            for (int c = 0; c < board.length; c++) {
                g.setColor(regionColors.get(board[r][c]));
                g.fillRect(c * cell, r * cell, cell, cell);

                g.setColor(Color.BLACK);
                g.drawRect(c * cell, r * cell, cell, cell);
            }
        }
        g.setColor(Color.BLACK);
        g.setFont(new Font("Serif", Font.BOLD, cell - 10));

        for (Pos q : queens) {
            g.drawString(
                "♕", 
                q.c * cell + cell / 8,
                q.r * cell + (int)(cell * 0.8)
            );
        }

        g.dispose();
        ImageIO.write(img, "png", new File(path));
    }
    // export solusi ke txt
    static void saveSolutionTxt(char[][] board, String path, List<Pos> queens) throws Exception {
        char[][] temp = copyBoard(board);
        for (Pos p : queens)
            temp[p.r][p.c] = '#';

        BufferedWriter bw = new BufferedWriter(new FileWriter(path));
        for (char[] row : temp) {
            bw.write(new String(row));
            bw.newLine();
        }
        bw.close();
    }

    static void printBoard(char[][] b) {
        for (char[] row : b)
            System.out.println(new String(row));
        System.out.println();
    }

    static char[][] copyBoard(char[][] src) {
        char[][] dst = new char[N][N];
        for (int i = 0; i < N; i++)
            dst[i] = src[i].clone();
        return dst;
    }

    static void clearConsole() {
        try {
            if (System.getProperty("os.name").contains("Windows"))
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            else
                System.out.print("\033[H\033[2J");
        } catch (Exception e) {}
    }


    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Pilih mode input:\n1. File TXT\n2. File Image\nPilihan: ");
        int mode = sc.nextInt();
        sc.nextLine();

        if (mode == 1) {
            inputFromImage = false; 
            regionColors.clear();

            
            System.out.print("Nama file txt: ");
            String f = sc.nextLine();
            List<String> lines = new ArrayList<>();
            BufferedReader br = new BufferedReader(new FileReader(f));
            String line;
            while ((line = br.readLine()) != null)
                lines.add(line.trim());
            br.close();

            N = lines.size();
            board = new char[N][N];
            for (int i = 0; i < N; i++)
                board[i] = lines.get(i).toCharArray();
            Random rnd = new Random();
            for (char[] row : board) {
                for (char c : row) {
                    regionColors.putIfAbsent(c,
                        new Color(
                            100 + rnd.nextInt(155),
                            100 + rnd.nextInt(155),
                            100 + rnd.nextInt(155)
                        )
                    );
                }
            }

        } else if (mode == 2) {
            System.out.print("Nama file image: ");
            String img = sc.nextLine();
            System.out.print("Ukuran papan (N): ");
            N = sc.nextInt();
            sc.nextLine();
            board = boardFromImage(img, N);
        } else {
            System.out.println("Pilihan tidak valid.");
            return;
        }

        for (int r = 0; r < N; r++)
            for (int c = 0; c < N; c++) {
                regionCells.putIfAbsent(board[r][c], new ArrayList<>());
                regionCells.get(board[r][c]).add(new Pos(r, c));
            }

        regions.addAll(regionCells.keySet());

        startTime = System.nanoTime();
        bruteForce(0, new ArrayList<>());
        endTime = System.nanoTime();

        clearConsole();

        if (solution == null) {
            System.out.println("Tidak ada solusi.");
            return;
        }

        char[][] temp = copyBoard(board);
        for (Pos p : solution)
            temp[p.r][p.c] = '#';

        printBoard(temp);
        System.out.println("Waktu pencarian: " + ((endTime - startTime) / 1_000_000) + " ms");
        System.out.println("Banyak kasus ditinjau: " + checked);

        String outputName = "output";
        System.out.print("Masukkan nama file output (tanpa ekstensi): ");
        String input = sc.nextLine();
        if (!input.isEmpty()) {
            outputName = input;
        }

        System.out.println("\nPilih format penyimpanan:");
        System.out.println("1. TXT");
        System.out.println("2. IMAGE");
        System.out.println("3. Keduanya");
        System.out.print("Pilihan: ");

        int choice = sc.nextInt();


        switch (choice) {
            case 1:
                saveSolutionTxt(board, outputName + ".txt", solution);
                System.out.println("Solusi disimpan sebagai " + outputName + ".txt");
                break;

            case 2:
                saveSolutionImage(board, solution, outputName + ".png");
                System.out.println("Solusi disimpan sebagai " + outputName + ".png");
                break;

            case 3:
                saveSolutionTxt(board, outputName + ".txt", solution);
                saveSolutionImage(board, solution, outputName + ".png");
                System.out.println("Solusi disimpan sebagai " + outputName + ".txt dan " + outputName + ".png");
                break;

            default:
                System.out.println("Pilihan tidak valid, solusi tidak disimpan.");
        }
    }
}
