import java.nio.charset.StandardCharsets;

/**
 * Draws a QR code as SVG without any library.
 * Always uses QR version 6 (41x41), error correction M, mask 0,
 * which holds up to 106 bytes: enough for a check-in link.
 */
public final class QrCode {

    private static final int SIZE = 41, DATA = 108, BLOCKS = 4, ECC = 16;
    public static final int MAX_BYTES = 106;

    private final boolean[][] dark = new boolean[SIZE][SIZE];
    private final boolean[][] fixed = new boolean[SIZE][SIZE];

    private QrCode(byte[] text) {
        drawFixedPatterns();
        drawData(addErrorCorrection(toCodewords(text)));
    }

    public static String svg(String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("Text too long for QR code");
        }
        QrCode qr = new QrCode(bytes);
        StringBuilder path = new StringBuilder();
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (qr.dark[y][x]) {
                    path.append('M').append(x + 4).append(',').append(y + 4)
                        .append("h1v1h-1z");
                }
            }
        }
        return "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 49 49' "
            + "width='260' height='260' shape-rendering='crispEdges' "
            + "role='img' aria-label='Ticket QR code'>"
            + "<rect width='49' height='49' fill='#fff'/><path d='"
            + path + "'/></svg>";
    }

    /** Mode (4 bits) + length (8 bits) + text + padding. */
    private static byte[] toCodewords(byte[] text) {
        StringBuilder bits = new StringBuilder("0100");
        appendBits(bits, text.length);
        for (byte b : text) appendBits(bits, b & 255);
        bits.append("0000");
        byte[] out = new byte[DATA];
        for (int i = 0; i < DATA; i++) {
            out[i] = i * 8 < bits.length()
                ? (byte) Integer.parseInt(bits.substring(i * 8, i * 8 + 8), 2)
                : (byte) ((i - bits.length() / 8) % 2 == 0 ? 0xEC : 0x11);
        }
        return out;
    }

    private static void appendBits(StringBuilder sb, int value) {
        for (int i = 7; i >= 0; i--) sb.append((value >> i) & 1);
    }

    /** Reed-Solomon: lets a scanner read a smudged or scratched code. */
    private static byte[] addErrorCorrection(byte[] data) {
        int per = DATA / BLOCKS;
        byte[] out = new byte[DATA + BLOCKS * ECC];
        int[] divisor = new int[ECC];
        divisor[ECC - 1] = 1;
        int root = 1;
        for (int i = 0; i < ECC; i++) {
            for (int j = 0; j < ECC; j++) {
                divisor[j] = multiply(divisor[j], root);
                if (j + 1 < ECC) divisor[j] ^= divisor[j + 1];
            }
            root = multiply(root, 2);
        }
        for (int b = 0; b < BLOCKS; b++) {
            int[] rem = new int[ECC];
            for (int i = 0; i < per; i++) {
                byte value = data[b * per + i];
                out[i * BLOCKS + b] = value;
                int factor = (value & 255) ^ rem[0];
                System.arraycopy(rem, 1, rem, 0, ECC - 1);
                rem[ECC - 1] = 0;
                for (int j = 0; j < ECC; j++) {
                    rem[j] ^= multiply(divisor[j], factor);
                }
            }
            for (int i = 0; i < ECC; i++) {
                out[DATA + i * BLOCKS + b] = (byte) rem[i];
            }
        }
        return out;
    }

    /** Multiplication in the field GF(256) that QR codes use. */
    private static int multiply(int x, int y) {
        int z = 0;
        for (int i = 7; i >= 0; i--) {
            z = (z << 1) ^ ((z >>> 7) * 0x11D);
            z ^= ((y >>> i) & 1) * x;
        }
        return z;
    }

    private void set(int x, int y, boolean on) {
        dark[y][x] = on;
        fixed[y][x] = true;
    }

    private void drawFixedPatterns() {
        for (int i = 0; i < SIZE; i++) {
            set(6, i, i % 2 == 0);
            set(i, 6, i % 2 == 0);
        }
        int[][] corners = {{3, 3}, {SIZE - 4, 3}, {3, SIZE - 4}};
        for (int[] c : corners) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dx = -4; dx <= 4; dx++) {
                    int x = c[0] + dx, y = c[1] + dy;
                    if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) {
                        int d = Math.max(Math.abs(dx), Math.abs(dy));
                        set(x, y, d != 2 && d != 4);
                    }
                }
            }
        }
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                set(34 + dx, 34 + dy,
                    Math.max(Math.abs(dx), Math.abs(dy)) != 1);
            }
        }
        int format = 0x5412;   // "error correction M, mask 0"
        for (int i = 0; i < 15; i++) {
            boolean on = ((format >>> i) & 1) == 1;
            if (i < 6) set(8, i, on);
            else if (i < 8) set(8, i + 1, on);
            else if (i == 8) set(7, 8, on);
            else set(14 - i, 8, on);
            if (i < 8) set(SIZE - 1 - i, 8, on);
            else set(8, SIZE - 15 + i, on);
        }
        set(8, SIZE - 8, true);
    }

    private void drawData(byte[] data) {
        int i = 0;
        for (int right = SIZE - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int v = 0; v < SIZE; v++) {
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    boolean up = ((right + 1) & 2) == 0;
                    int y = up ? SIZE - 1 - v : v;
                    if (fixed[y][x]) continue;
                    boolean on = i < data.length * 8
                        && ((data[i >> 3] >> (7 - (i & 7))) & 1) == 1;
                    i++;
                    dark[y][x] = on ^ ((x + y) % 2 == 0);
                }
            }
        }
    }
}
