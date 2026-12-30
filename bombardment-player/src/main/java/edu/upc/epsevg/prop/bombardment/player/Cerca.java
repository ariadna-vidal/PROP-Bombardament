package edu.upc.epsevg.prop.bombardment.player;

/**
 * Tria la jugada amb negamax, poda alfa-beta i aprofundiment iteratiu, i una taula de
 * transposicions.
 *
 * <p>Tot es mira des del punt de vista de qui mou, que sempre avança cap amunt (vegeu {@link Tauler}).
 * Una jugada és un enter: origen + 64 * destí. Si origen i destí coincideixen, és una explosió.
 */
final class Cerca {

    // Per als experiments: cada bit desactiva una millora
    static final int SENSE_TAULA = 1;
    static final int SENSE_AVANC = 2;
    static final int SENSE_ORDRE = 4;
    static final int SENSE_KILLERS = 8;
    static final int SENSE_HISTORIAL = 16;
    static final int SENSE_PVS = 32;
    static final int SENSE_LMR = 64;
    static final int SENSE_FILTRE = 128;

    static final int VICTORIA = 30000;
    /** A partir d'aquest valor, el resultat és una victòria demostrada i no una estimació. */
    static final int GUANYADA = VICTORIA - 500;
    private static final int INFINIT = 32000;

    private static final int MAX_PROFUNDITAT = 64;
    private static final int MAX_JUGADES = 64;

    //Punts que atribuim a cada fila (des de la fila 0 fins la 7)
        static final int[][] LLISTES = {
        {0, 0, 2, 10, 24, 40, 70, 0},     // 0: actual
        {0, 0, 14, 28, 42, 56, 70, 0},    // 1: lineal
        {0, 0, 1, 5, 12, 20, 35, 0},      // 2: suau
        {0, 0, 3, 14, 32, 54, 95, 0}      // 3: agressiva
    };
    int[] punts = LLISTES[0];

    // Guardem les dues millors killer moves de cada nivell.
    private final int[][] killerMoves = new int[MAX_PROFUNDITAT + 1][2];
    private final int[][] historial = new int[2][4096];

    /** Es llança quan s'acaba el temps, per sortir de cop de tota la recursió. */
    private static final class TempsEsgotat extends RuntimeException {
        private static final long serialVersionUID = 1L;

        TempsEsgotat() {
            super(null, null, false, false);
        }
    }

    private final TaulaTransposicions taula;
    private final boolean ambTaula;
    private final boolean ambAvanc;
    private final boolean ambOrdre;
    private final boolean ambKillers;
    private final boolean ambHistorial;
    private final boolean ambFiltre;
    private final boolean ambPVS;
    private final boolean ambLMR;

    // Una fila per nivell de l'arbre: així no es creen objectes durant la cerca
    final int[][] jugades = new int[MAX_PROFUNDITAT + 1][MAX_JUGADES];

    // Puntuacions temporals de les jugades, separades per nivell de cerca.
    private final int[][] puntuacionsJugades = new int[MAX_PROFUNDITAT + 1][MAX_JUGADES];

    /** L'activa el fil del motor quan s'acaba el temps. */
    volatile boolean atura;
    /** Límit de nodes, només per generar partides d'entrenament. */
    long maxNodes = Long.MAX_VALUE;
    int maxProfunditat = MAX_PROFUNDITAT;
    // Resultats de la darrera cerca
    long nodes;
    int profunditat;
    int valor;
    private int millorArrel;

    Cerca(int desactivades, int bitsTaula) {
        this.taula = new TaulaTransposicions(bitsTaula);
        ambTaula = (desactivades & SENSE_TAULA) == 0;
        ambAvanc = (desactivades & SENSE_AVANC) == 0;
        ambOrdre = (desactivades & SENSE_ORDRE) == 0;
        ambKillers = (desactivades & SENSE_KILLERS) == 0;
        ambHistorial = (desactivades & SENSE_HISTORIAL) == 0;
        ambFiltre = (desactivades & SENSE_FILTRE) == 0;
        ambPVS = (desactivades & SENSE_PVS) == 0;
        ambLMR = (desactivades & SENSE_LMR) == 0;
    }

    /** Aprofundiment iteratiu: cerca a profunditat 1, 2, 3... fins que s'acaba el temps. */
    int millorJugada(long jo, long rival) {
        nodes = 0;
        profunditat = 0;
        valor = 0;

        // Reiniciem les killer moves al principi de cerca nova.
        for (int nivell = 0; nivell <= MAX_PROFUNDITAT; nivell++) {
            killerMoves[nivell][0] = -1;
            killerMoves[nivell][1] = -1;
        }
        for (int[] h : historial) java.util.Arrays.fill(h, 0);
        int n = generaJugades(jo, rival, 0);
        millorArrel = jugades[0][0];
        for (int i = 0; i < n; i++) {
            if (arribaALaMeta(jugades[0][i])) return jugades[0][i];
        }
        try {
            for (int p = 1; p <= maxProfunditat; p++) {
                valor = cercaArrel(jo, rival, n, p);
                profunditat = p;
                if (Math.abs(valor) >= GUANYADA) break;      // ja sabem com acaba la partida
            }
        } catch (TempsEsgotat e) {
            // Ens quedem amb la millor jugada trobada fins ara
        }
        return millorArrel;
    }

    /**
     * Primer nivell de l'arbre. La millor jugada de la iteració anterior es prova primer; per tant, si el
     * temps s'acaba a mitja iteració, millorArrel és aquella mateixa o una que l'ha superada.
     */
    private int cercaArrel(long jo, long rival, int n, int prof) {
        if (ambOrdre) ordenaJugades(jo, rival, 0, n, millorArrel);
        else posaPrimera(jugades[0], n, millorArrel);
        int alfa = -INFINIT;
        for (int i = 0; i < n; i++) {
            int jugada = jugades[0][i];
            int v = cercaFill(jo, rival, jugada, prof, 0, alfa, INFINIT);
            if (v > alfa) {
                alfa = v;
                millorArrel = jugada;
            }
        }
        return alfa;
    }

    /**
     * Negamax amb poda alfa-beta.
     *
     * @param prof  nivells que queden per explorar
     * @param nivell distància fins a l'arrel
     * @return valor de la posició per a qui mou
     */
    private int negamax(long jo, long rival, int prof, int nivell, int alfa, int beta) {
        if (atura || nodes >= maxNodes) throw new TempsEsgotat();
        nodes++;

        // Final de partida. Es resta el nivell per preferir guanyar aviat i perdre tard.
        if (jo == 0 && rival == 0) return 0;
        if (jo == 0) return -(VICTORIA - nivell);
        if (rival == 0) return VICTORIA - nivell;
        if (Tauler.potArribarALaMeta(jo, rival)) return VICTORIA - nivell - 1;
        if (prof <= 0) return avalua(jo, rival);

        // 1. Taula de transposicions
        long clau = TaulaTransposicions.clau(jo, rival);
        int jugadaTaula = -1;
        int t = ambTaula ? taula.busca(clau) : -1;
        if (t >= 0) {
            jugadaTaula = taula.jugades[t];
            if (taula.profunditats[t] >= prof) {
                int v = valorDesDeTaula(taula.valors[t], nivell);
                byte tipus = taula.tipus[t];
                if (tipus == TaulaTransposicions.EXACTE
                        || tipus == TaulaTransposicions.MINIM && v >= beta
                        || tipus == TaulaTransposicions.MAXIM && v <= alfa) return v;
            }
        }

        // 2. Exploració de les jugades: primer, la de la taula
        int n = generaJugades(jo, rival, nivell);
        // Prioritza la jugada de la taula i ordena la resta.
        if (ambOrdre) ordenaJugades(jo, rival, nivell, n, jugadaTaula);
        else if (jugadaTaula >= 0) posaPrimera(jugades[nivell], n, jugadaTaula);

        int alfaInicial = alfa;
        int millorValor = -INFINIT, millorJugada = 0;
        for (int i = 0; i < n; i++) {
            int jugada = jugades[nivell][i];
            int v;
            if (!ambPVS || i == 0) {
                v = cercaFill(jo, rival, jugada, prof, nivell, alfa, beta);
            } else {
                int r = reduccio(prof, i, jugada);
                v = cercaFill(jo, rival, jugada, prof - r, nivell, alfa, alfa + 1);
                if (r > 0 && v > alfa) v = cercaFill(jo, rival, jugada, prof, nivell, alfa, alfa + 1);
                if (v > alfa && v < beta) v = cercaFill(jo, rival, jugada, prof, nivell, alfa, beta);
            }
            if (v > millorValor) {
                millorValor = v;
                millorJugada = jugada;
            }
            if (v > alfa) alfa = v;
            if (alfa >= beta){
                if (ambKillers) registraKiller(nivell, jugada);
                if (ambHistorial && !esExplosio(jugada)) historial[nivell & 1][jugada] += prof * prof;
                break;
            }
        }

        if (ambTaula) {
            byte tipus = millorValor >= beta ? TaulaTransposicions.MINIM
                    : millorValor > alfaInicial ? TaulaTransposicions.EXACTE : TaulaTransposicions.MAXIM;
            taula.desa(clau, millorJugada, valorPerATaula(millorValor, nivell), prof, tipus);
        }
        return millorValor;
    }

    private int reduccio(int prof, int i, int jugada) {
        if (!ambLMR || prof < 3 || i < 4) return 0;
        if (esExplosio(jugada) || jugada / 64 >= 40) return 0;
        return i >= 12 ? 2 : 1;
    }

    /** Fa la jugada i retorna el valor de la posició resultant, des del punt de vista de qui l'ha feta. */
    private int cercaFill(long jo, long rival, int jugada, int prof, int nivell, int alfa, int beta) {
        int origen = jugada % 64, desti = jugada / 64;
        if (origen == desti) {
            jo &= ~Tauler.ZONA[origen];
            rival &= ~Tauler.ZONA[origen];
        } else {
            jo ^= 1L << origen | 1L << desti;
        }
        // Canvi de torn: es gira el tauler i s'intercanvien els papers
        long nouJo = Tauler.gira(rival), nouRival = Tauler.gira(jo);
        return -negamax(nouJo, nouRival, prof - 1, nivell + 1, -beta, -alfa);
    }

    //Avalua una posició tenint en compte el material i l'avançament. Sempre des del punt de vista de qui mou.
    int avalua(long jo, long rival) {

        int material = 100 * (Long.bitCount(jo) - Long.bitCount(rival));
        if (!ambAvanc) return material;
        int avancJo = avaluaAvanc(jo);
        int avancRival = avaluaAvanc(Tauler.gira(rival));

        return material + avancJo - avancRival;
    }

    //Calcula els punts d'avançament de les pedres segons la fila.
    private int avaluaAvanc(long pedres) {

        int total = 0;

        for (int fila = 2; fila <= 6; fila++) {

            int quantitat = Long.bitCount((pedres >>> (fila * 8)) & 0xFFL);

            total += quantitat * punts[fila];
        }

        return total;
    }

    // Desa una jugada que ha provocat una poda, sempre que sigui un pas.
    private void registraKiller(int nivell, int jugada){

        if (esExplosio(jugada)) return;

        if (killerMoves[nivell][0] != jugada) {
            killerMoves[nivell][1] = killerMoves[nivell][0];
            killerMoves[nivell][0] = jugada;
        }
    }


    // ------------------------------------------------------------------ jugades

    private static boolean esExplosio(int jugada) {
        return jugada % 64 == jugada / 64;
    }

    private static boolean arribaALaMeta(int jugada) {
        return !esExplosio(jugada) && jugada / 64 >= 56;
    }

    /** Escriu les jugades legals a jugades[nivell]. @return quantes n'hi ha. */
    int generaJugades(long jo, long rival, int nivell) {
        int[] llista = jugades[nivell];
        int n = 0;
        long buides = ~(jo | rival);
        for (long pedres = jo; pedres != 0; pedres &= pedres - 1) {
            int c = Long.numberOfTrailingZeros(pedres);
            for (long d = Tauler.PASSOS[c] & buides; d != 0; d &= d - 1) {
                llista[n++] = c + 64 * Long.numberOfTrailingZeros(d);
            }
            //Hem de tenir en compte totes les explosions
           if (!ambFiltre || (Tauler.ZONA[c] & rival) != 0) llista[n++] = c + 64 * c;
        }
        if (n == 0) {
            for (long pedres = jo; pedres != 0; pedres &= pedres - 1) {
                int c = Long.numberOfTrailingZeros(pedres);
                llista[n++] = c + 64 * c;
            }
        }
        return n;
    }

    private static void posaPrimera(int[] llista, int n, int jugada) {
        int i = 0;
        while (i < n && llista[i] != jugada) i++;
        System.arraycopy(llista, 0, llista, 1, i);
        llista[0] = jugada;
    }

    // Una victòria "d'aquí a k jugades" es guarda comptant des de la posició i no des de l'arrel
    private static int valorPerATaula(int v, int nivell) {
        return v >= GUANYADA ? v + nivell : v <= -GUANYADA ? v - nivell : v;
    }

    private static int valorDesDeTaula(int v, int nivell) {
        return v >= GUANYADA ? v - nivell : v <= -GUANYADA ? v + nivell : v;
    }

    //Ordena les jugades -> jugada prioritària, explosions favorables, passos i explosions desfavorables
    private void ordenaJugades(long jo, long rival, int nivell, int n, int jugadaPrioritaria) {
        int[] llista = jugades[nivell];
        int[] puntuacions = puntuacionsJugades[nivell];
        // Puntuació de cada jugada.
        for (int i = 0; i < n; i++) {
            int jugada = llista[i];
            int origen = jugada % 64;
            int desti = jugada / 64;

            if (jugada == jugadaPrioritaria) {
                puntuacions[i] = 2_000_000_000;
            } else if (origen == desti) {
                long zona = Tauler.ZONA[origen];
                int balanc = Long.bitCount(rival & zona) - Long.bitCount(jo & zona);

                if (balanc >= 0) {
                    puntuacions[i] = 1_000_000_000 + balanc;
                } else {
                    puntuacions[i] = -10000 + balanc;
                }
            } else if (jugada == killerMoves[nivell][0]){
                puntuacions[i]= 900_000_001;
            } else if (jugada == killerMoves[nivell][1]){
                puntuacions[i]= 900_000_000;
            }else {
                puntuacions[i] = Math.min(800_000_000, historial[nivell & 1][jugada]);
            }
        }
        // Ordenació per inserció, de major a menor puntuació.
        for (int i = 1; i < n; i++) {
            int jugada = llista[i];
            int puntuacio = puntuacions[i];
            int j = i - 1;

            while (j >= 0 && puntuacions[j] < puntuacio) {
                llista[j + 1] = llista[j];
                puntuacions[j + 1] = puntuacions[j];
                j--;
            }
            llista[j + 1] = jugada;
            puntuacions[j + 1] = puntuacio;
        }
    }
}
