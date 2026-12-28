package edu.upc.epsevg.prop.bombardment.player;

/**
 * Taula de transposicions: recorda les posicions ja analitzades, perquè sovint s'hi arriba per camins
 * diferents. Té mida fixa i, si dues posicions cauen a la mateixa casella, es queda la més recent.
 */
final class TaulaTransposicions {

    // Què sabem del valor guardat: és exacte, és un mínim (hi ha hagut poda beta) o és un màxim
    static final byte EXACTE = 1;
    static final byte MINIM = 2;
    static final byte MAXIM = 3;

    private final int mascara;
    private final long[] claus;
    final short[] jugades;
    final short[] valors;
    final byte[] profunditats;
    final byte[] tipus;

    /** @param bits la taula tindrà 2^bits entrades (14 bytes cadascuna). */
    TaulaTransposicions(int bits) {
        int mida = 1 << bits;
        mascara = mida - 1;
        claus = new long[mida];
        jugades = new short[mida];
        valors = new short[mida];
        profunditats = new byte[mida];
        tipus = new byte[mida];
    }

    /** Barreja els dos bitboards en una clau de 64 bits (fa la feina d'un hash Zobrist). */
    static long clau(long jo, long rival) {
        long h = jo * 0x9E3779B97F4A7C15L;
        h ^= h >>> 32;
        h = (h + rival) * 0xD6E8FEB86659FD93L;
        return h ^ (h >>> 32);
    }

    /** @return l'índex de la posició dins la taula, o -1 si no hi és. */
    int busca(long clau) {
        int i = (int) clau & mascara;
        return claus[i] == clau && tipus[i] != 0 ? i : -1;
    }

    void desa(long clau, int jugada, int valor, int profunditat, byte tipusValor) {
        int i = (int) clau & mascara;
        claus[i] = clau;
        jugades[i] = (short) jugada;
        valors[i] = (short) valor;
        profunditats[i] = (byte) profunditat;
        tipus[i] = tipusValor;
    }
}
