package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.IAuto;
import edu.upc.epsevg.prop.bombardment.IPlayer;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerMove;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import edu.upc.epsevg.prop.bombardment.SearchType;
import java.util.List;

/**
 * EL VOSTRE JUGADOR. Esquelet de partida: canvieu-li el nom i implementeu la cerca.
 *
 * <p>Requisits:
 * <ul>
 * <li>Minimax amb poda alfa-beta i aprofundiment iteratiu, limitat pel temps (vegeu {@link #timeout()}).</li>
 * <li>Una heurística pròpia, documentada i justificada amb experiments.</li>
 * </ul>
 *
 * @author (el vostre equip)
 */
public class MyPlayer implements IPlayer, IAuto {

    private static final java.util.Random RANDOM = new java.util.Random();
    private final String name;
    /** Es posa a cert des d'un altre fil quan s'acaba el temps: per això és volatile. */
    private volatile boolean timeoutReached;

    private long nodesExplorats;

    //Representa victories i derrotes
    private static final int MATE = 1000000;

    private static final int INF = 2000000;

    public MyPlayer() {
        this("MyPlayer");
    }

    public MyPlayer(String name) {
        this.name = name;
    }

    @Override
    public PlayerMove move(GameStatus s) {
        timeoutReached = false;
        nodesExplorats=1;
        System.out.println("[POSICIO] plies=" + s.getPlies()
        + " torn=" + s.getCurrentPlayer()
        + " fen=" + s.toFen());

        List<Move> jugades = s.getMoves();
        Move bestMove = jugades.get(0);
        
        int completeDepth=0;

        try{

            for (int depth = 1; depth <= 64 && !timeoutReached; depth++) {

                double itBestScore=-INF;
                double alfa=-INF;
                double beta=INF;
                Move itBestMove = bestMove;

                for (Move m: jugades){

                    GameStatus fill = new GameStatus(s);
                    fill.movePiece(m);

                    double score = - negamax (fill, depth-1, -beta, -alfa);

                    if (timeoutReached) {
                        throw new SearchTimeout();  
                    }

                    if (score > alfa) alfa=score;
                    if (score > itBestScore){
                       itBestScore=score; 
                       itBestMove=m; 
                    } 

                }

                if (timeoutReached) {
                    throw new SearchTimeout();
                }
                bestMove=itBestMove;
                completeDepth= depth;

            }

        }catch (SearchTimeout e){
            
        }

        System.out.println("[JUGADA] plies=" + s.getPlies()
        + " jugada=" + bestMove
        + " profunditat=" + completeDepth
        + " nodes=" + nodesExplorats);
        return new PlayerMove(bestMove, nodesExplorats, completeDepth, SearchType.MINIMAX_IDS);
    }
    private void analitzarJugades(GameStatus posicio, int depth) {

    System.out.println("===== ANALISI DE JUGADES =====");
    System.out.println("Posicio: " + posicio.toFen());

    for (Move m : posicio.getMoves()) {

        GameStatus fill = new GameStatus(posicio);
        fill.movePiece(m);

        timeoutReached = false;
        nodesExplorats = 0;

        double score = -negamax(fill, depth - 1, -INF, INF);

        System.out.println("[ANALISI] " + m
                + " -> " + score
                + " | nodes: " + nodesExplorats);
    }
}

    @Override
    public void timeout() {
        timeoutReached = true;
    }

    @Override
    public String getName() {
        return name;
    }

    /** Heurística des del punt de vista de {@code p}. */
    private double evaluate(GameStatus s, PlayerType p) {
        // TODO: la vostra heurística. Exemple trivial: diferència de pedres.
        return s.getStoneCount(p) - s.getStoneCount(p.opposite());
    }

    //Determinar si una partida ha acabat en victoria, derrota o empat respecte el jugador que té el torn
    private int finalScore(GameStatus s){

        if (s.isDraw()) return 0;

        int mateScore= MATE - s.getPlies();

        if (s.getWinner()==s.getCurrentPlayer()) return mateScore;

        return -mateScore;
    }

    //Valora les jugades i es queda amb la millor puntuació respecte el jugador que té el torn 
    private double negamax(GameStatus s, int depth, double alfa, double beta) {

        if (timeoutReached) {
            throw new SearchTimeout();
        } 

        nodesExplorats++;

        if (s.isGameOver()){
            return finalScore(s);
        }

        if (depth==0){
            return evaluate(s, s.getCurrentPlayer());
        }

        List<Move> jugades = s.getMoves();

        //Qualsevol jugada tindrà més puntuació o igual que aquesta
        double bestScore = -INF;
         
        for (Move m : jugades){
            GameStatus fill = new GameStatus(s);
            fill.movePiece(m);

            //Canviem signe perqué ara serà el torn de l'altre (alfa i beta invertits pel mateix)
            double score= -negamax(fill, depth-1, -beta, -alfa);

            if (score>bestScore) bestScore=score;

            if (score > alfa) alfa=score;

            if (alfa >= beta) break;
        }

        return bestScore;
    }

    private static class SearchTimeout extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

}
