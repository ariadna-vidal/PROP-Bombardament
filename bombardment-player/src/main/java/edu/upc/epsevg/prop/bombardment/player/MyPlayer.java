package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.IAuto;
import edu.upc.epsevg.prop.bombardment.IPlayer;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerMove;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import edu.upc.epsevg.prop.bombardment.SearchType;

/**
 * Jugador de l'equip G_592 (Ariadna Vidal i Pablo De Vicente-tutor).
 *
 * <p>Aquesta classe només tradueix entre l'API del joc i la cerca: el tauler es passa a bitboards des del
 * punt de vista de qui mou ({@link Tauler}) i {@link Cerca} tria la jugada.
 */
public class MyPlayer implements IPlayer, IAuto {

    /** 2^22 entrades de 14 bytes = 59 MB, molt per sota del límit d'1 GB. */
    private static final int BITS_TT = 22;

    private final String name;
    private final Cerca cerca;
    /** Només es crea si es juga en un tauler que no és 8x8. */
    private volatile CercaGenerica generica;

    public MyPlayer() {
        this("MyPlayer");
    }

    public MyPlayer(String name) {
        this(name, 0);
    }

    /**
     * Constructor per als experiments.
     *
     * @param cercaOff millores de la cerca desactivades (bits {@code Cerca.SENSE_*})
     */
    public MyPlayer(String name, int cercaOff) {
        this.name = name;
        this.cerca = new Cerca(cercaOff, BITS_TT);
    }

    public MyPlayer(String name, int cercaOff, int llista) {
        this(name, cercaOff);
        cerca.punts = Cerca.LLISTES[llista];
    }

    @Override
    public PlayerMove move(GameStatus s) {
        if (s.getSize() != 8) {
            generica = new CercaGenerica();
            return generica.move(s);
        }
        cerca.atura = false;
        boolean blanques = s.getCurrentPlayer() == PlayerType.PLAYER1;
        long b = Tauler.pedres(s, 1), n = Tauler.pedres(s, -1);
        int m = blanques ? cerca.millorJugada(b, n) : cerca.millorJugada(Tauler.gira(n), Tauler.gira(b));
        // Si movem negres, la cerca ha vist el tauler girat: x ^ 56 desfà el gir d'una casella
        int gir = blanques ? 0 : 56;
        int o = (m % 64) ^ gir, d = (m / 64) ^ gir;
        Move jugada = o == d ? Move.explosion(o % 8, o / 8) : Move.step(o % 8, o / 8, d % 8, d / 8);
        PlayerMove res = new PlayerMove(jugada, cerca.nodes, cerca.profunditat, SearchType.MINIMAX_IDS);
        res.setHeuristic(cerca.valor);
        return res;
    }

    @Override
    public void timeout() {
        cerca.atura = true;
        CercaGenerica g = generica;
        if (g != null) g.timeout();
    }

    @Override
    public String getName() {
        return name;
    }
}
