package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;

/**
 * Tauler 8x8 amb bitboards: cada jugador és un {@code long}, on el bit fila * 8 + columna val 1 si hi té
 * una pedra. Així moltes operacions sobre tot el tauler es fan amb una sola instrucció.
 *
 * <p>Sempre es mira des del punt de vista de qui mou, que avança cap a files més altes. En canviar de torn
 * es gira el tauler ({@link #gira}), de manera que només cal programar les regles per a un color.
 */
final class Tauler {

    static final long COLUMNA_A = 0x0101010101010101L;
    static final long COLUMNA_H = COLUMNA_A << 7;

    /** Caselles que buida l'explosió de cada casella (inclosa ella mateixa). */
    static final long[] ZONA = new long[64];
    /** Caselles on pot avançar una pedra des de cada casella, si són buides. */
    static final long[] PASSOS = new long[64];

    static {
        for (int c = 0; c < 64; c++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    int x = c % 8 + dx, y = c / 8 + dy;
                    if (x < 0 || x > 7 || y < 0 || y > 7) continue;
                    ZONA[c] |= 1L << (y * 8 + x);
                    if (dy == 1) PASSOS[c] |= 1L << (y * 8 + x);
                }
            }
        }
    }

    private Tauler() {
    }

    /** Passa el tauler oficial a bitboard. @param color 1 (blanques) o -1 (negres) */
    static long pedres(GameStatus s, int color) {
        long b = 0;
        for (int c = 0; c < 64; c++) {
            if (s.getPos(c % 8, c / 8) == color) b |= 1L << c;
        }
        return b;
    }

    /** Gira el tauler verticalment: la fila 0 passa a ser la 7 (cada fila és un byte). */
    static long gira(long b) {
        return Long.reverseBytes(b);
    }

    /** Cert si qui mou té una pedra a la penúltima fila amb una casella de meta buida al davant. */
    static boolean potArribarALaMeta(long jo, long rival) {
        long penultima = jo & (0xFFL << 48);
        if (penultima == 0) return false;
        long davant = penultima << 8 | (penultima & ~COLUMNA_A) << 7 | (penultima & ~COLUMNA_H) << 9;
        return (davant & ~(jo | rival)) != 0;
    }
}
