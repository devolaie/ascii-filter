package ovh.devolaie.font;

/** 8x8 bitmap glyphs used by the kernel
 * Ordered from darkest to brightest.
 */
public class Font {
    /** Returns all glyphs in one array. Glyph n starts at index n*8. */
    public byte[] getFlatFont(){
        byte[][] font = getFont();
        int totalSize = font.length * font[0].length;
        byte[] flatFont = new byte[totalSize];
        int index = 0;

        for (int i = 0; i < font.length; i++) {
            for (int j = 0; j < font[i].length; j++) {
                flatFont[index++] = font[i][j];
            }
        }
        return flatFont;
    }

    /** Returns the glyphs as [glyph][row]. */
    public byte[][] getFont(){
        byte[][] f = new byte[10][8];

        byte[] space = {
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000
        };

        byte[] dot = {
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00110000,
                (byte)0b00110000,
                (byte)0b00000000
        };

        byte[] colon = {
                (byte)0b00000000,
                (byte)0b00110000,
                (byte)0b00110000,
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b00110000,
                (byte)0b00110000,
                (byte)0b00000000
        };

        byte[] c = {
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b01111000,
                (byte)0b11001100,
                (byte)0b11000000,
                (byte)0b11001100,
                (byte)0b01111000,
                (byte)0b00000000
        };

        byte[] o = {
                (byte)0b00000000,
                (byte)0b00000000,
                (byte)0b01111000,
                (byte)0b11001100,
                (byte)0b11001100,
                (byte)0b11001100,
                (byte)0b01111000,
                (byte)0b00000000
        };

        byte[] question = {
                (byte)0b01111000,
                (byte)0b11001100,
                (byte)0b00001100,
                (byte)0b00011000,
                (byte)0b00110000,
                (byte)0b00000000,
                (byte)0b00110000,
                (byte)0b00000000
        };

        byte[] P = {
                (byte)0b11111100,
                (byte)0b01100110,
                (byte)0b01100110,
                (byte)0b01111100,
                (byte)0b01100000,
                (byte)0b01100000,
                (byte)0b11110000,
                (byte)0b00000000
        };

        byte[] R = {
                (byte)0b11111100,
                (byte)0b01100110,
                (byte)0b01100110,
                (byte)0b01111100,
                (byte)0b01101100,
                (byte)0b01100110,
                (byte)0b11100110,
                (byte)0b00000000
        };

        byte[] M = {
                (byte)0b11000110,
                (byte)0b11101110,
                (byte)0b11111110,
                (byte)0b11111110,
                (byte)0b11010110,
                (byte)0b11000110,
                (byte)0b11000110,
                (byte)0b00000000
        };

        byte[] blank = {
                (byte)0b00000000,
                (byte)0b01111110,
                (byte)0b01111110,
                (byte)0b01111110,
                (byte)0b01111110,
                (byte)0b01111110,
                (byte)0b01111110,
                (byte)0b00000000
        };

        f[0] = space;
        f[1] = dot;
        f[2] = colon;
        f[3] = c;
        f[4] = o;
        f[5] = question;
        f[6] = P;
        f[7] = R;
        f[8] = M;
        f[9] = blank;

        return f;
    }

}
