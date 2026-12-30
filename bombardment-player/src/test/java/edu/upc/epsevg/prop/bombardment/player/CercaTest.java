package edu.upc.epsevg.prop.bombardment.player;

import static org.junit.jupiter.api.Assertions.*;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Comprova la cerca amb bitboards contra l'API oficial (GameStatus). */
class CercaTest {

    private static Cerca cerca(int off) {
        return new Cerca(off, 16);
    }

    private static Move aMove(int m, boolean blanques) {
        int gir = blanques ? 0 : 56, o = (m % 64) ^ gir, d = (m / 64) ^ gir;
        return o == d ? Move.explosion(o % 8, o / 8) : Move.step(o % 8, o / 8, d % 8, d / 8);
    }

    /** {jo, rival} des del punt de vista de qui mou. */
    private static long[] bitboards(GameStatus s) {
        long b = Tauler.pedres(s, 1), n = Tauler.pedres(s, -1);
        return s.getCurrentPlayer() == PlayerType.PLAYER1 ? new long[]{b, n}
                : new long[]{Tauler.gira(n), Tauler.gira(b)};
    }

    private static List<long[]> posicionsAtzar(int quantes) {
        Random rnd = new Random(5);
        List<long[]> posicions = new ArrayList<>();
        while (posicions.size() < quantes) {
            GameStatus s = new GameStatus(8);
            for (int i = 0; i < 20 && !s.isGameOver(); i++) {
                List<Move> moves = s.getMoves();
                s.movePiece(moves.get(rnd.nextInt(moves.size())));
            }
            if (!s.isGameOver()) posicions.add(bitboards(s));
        }
        return posicions;
    }

    @Test
    void generaLesMateixesJugadesQueLApi() {
        Random rnd = new Random(1);
        Cerca c = cerca(0);
        for (int partida = 0; partida < 300; partida++) {
            GameStatus s = new GameStatus(8);
            while (!s.isGameOver()) {
                long[] t = bitboards(s);
                int n = c.generaJugades(t[0], t[1], 0);
                Set<Move> meves = new HashSet<>();
                for (int i = 0; i < n; i++) {
                    meves.add(aMove(c.jugades[0][i], s.getCurrentPlayer() == PlayerType.PLAYER1));
                }
                List<Move> api = s.getMoves();
                assertEquals(n, meves.size());
                assertTrue(api.containsAll(meves));
                // Només hi poden faltar explosions que no toquen cap pedra rival
                for (Move m : api) {
                    if (meves.contains(m)) continue;
                    assertTrue(m.isExplosion());
                    assertEquals(0, Tauler.ZONA[m.getFromX() + 8 * m.getFromY()]
                            & Tauler.pedres(s, -s.getCurrentPlayer().getColor()));
                }
                boolean guanya = api.stream().anyMatch(m -> !m.isExplosion()
                        && m.getToY() == s.getGoalRow(s.getCurrentPlayer()));
                assertEquals(guanya, Tauler.potArribarALaMeta(t[0], t[1]));
                s.movePiece(api.get(rnd.nextInt(api.size())));
            }
        }
    }

    /** Resultat exacte per a qui mou (1, 0, -1) per força bruta amb l'API. */
    private static int resol(GameStatus s, Map<String, Integer> memo) {
        if (s.isGameOver()) return s.isDraw() ? 0 : s.getWinner() == s.getCurrentPlayer() ? 1 : -1;
        String k = s.toFen();
        Integer r = memo.get(k);
        if (r != null) return r;
        int millor = -1;
        for (Move m : s.getMoves()) {
            GameStatus f = new GameStatus(s);
            f.movePiece(m);
            millor = Math.max(millor, -resol(f, memo));
            if (millor == 1) break;
        }
        memo.put(k, millor);
        return millor;
    }

    @Test
    void encertaElResultatExacteDelsFinals() {
        Random rnd = new Random(3);
        for (int off : new int[]{0, Cerca.SENSE_TAULA}) {
            Cerca c = cerca(off);
            int decidides = 0;
            for (int i = 0; i < 60; i++) {
                byte[][] t = new byte[8][8];
                for (int j = 0; j < 2; j++) {
                    t[2 + rnd.nextInt(3)][rnd.nextInt(8)] = 1;
                    t[3 + rnd.nextInt(3)][rnd.nextInt(8)] = -1;
                }
                GameStatus s = new GameStatus(t, rnd.nextBoolean() ? PlayerType.PLAYER1 : PlayerType.PLAYER2);
                if (s.isGameOver()) continue;
                int exacte = resol(s, new HashMap<>());
                long[] b = bitboards(s);
                c.maxNodes = 5_000_000;
                Move m = aMove(c.millorJugada(b[0], b[1]), s.getCurrentPlayer() == PlayerType.PLAYER1);
                GameStatus f = new GameStatus(s);
                f.movePiece(m);
                assertEquals(exacte, -resol(f, new HashMap<>()), s.toFen() + " " + m + " off=" + off);
                decidides++;
            }
            assertTrue(decidides > 30);
        }
    }

    @Test
    void jugaPartidesSenceresEnQualsevolMida() throws Exception {
        for (int mida : new int[]{8, 6}) {
            MyPlayer a = new MyPlayer();
            GameStatus s = new GameStatus(mida);
            while (!s.isGameOver()) {
                Thread t = new Thread(() -> {
                    try { Thread.sleep(10); } catch (InterruptedException e) { return; }
                    a.timeout();
                });
                t.start();
                Move m = a.move(new GameStatus(s)).getMove();
                t.interrupt();
                t.join();
                assertTrue(s.isLegal(m));
                s.movePiece(m);
            }
        }
    }

    @Test
    void avaluaEsSimetrica() {
        Cerca c = cerca(0);
        for (long[] p : posicionsAtzar(300)) {
            long jo = p[0], rival = p[1];
            assertEquals(c.avalua(jo, rival), -c.avalua(Tauler.gira(rival), Tauler.gira(jo)));
        }
    }

    @Test
    void ordenarNoCanviaElValor() {
        Cerca amb = cerca(Cerca.SENSE_TAULA + Cerca.SENSE_LMR);
        Cerca sense = cerca(Cerca.SENSE_TAULA + Cerca.SENSE_ORDRE + Cerca.SENSE_PVS);
        amb.maxProfunditat = 5;
        sense.maxProfunditat = 5;
        long nodesAmb = 0, nodesSense = 0;
        for (long[] p : posicionsAtzar(30)) {
            amb.millorJugada(p[0], p[1]);
            sense.millorJugada(p[0], p[1]);
            assertEquals(sense.valor, amb.valor);
            nodesAmb += amb.nodes;
            nodesSense += sense.nodes;
        }
        System.out.println("Nodes amb ordre: " + nodesAmb + ", sense ordre: " + nodesSense);
        assertTrue(nodesAmb < nodesSense);
    }
}
