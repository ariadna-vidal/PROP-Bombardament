package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerMove;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import edu.upc.epsevg.prop.bombardment.SearchType;
import java.util.List;

/**
 * Cerca de la primera versió (v0.3): negamax amb alfa-beta i aprofundiment iteratiu directament sobre
 * {@link GameStatus}, i diferència de pedres com a heurística. Es conserva per als taulers que no són 8x8,
 * que no caben en els bitboards de {@link Cerca}.
 */
final class CercaGenerica {

    /** Es posa a cert des d'un altre fil quan s'acaba el temps: per això és volatile. */
    private volatile boolean timeoutReached;

    private long nodesExplorats;

    //Representa victories i derrotes
    private static final int MATE = 1000000;

    private static final int INF = 2000000;

    PlayerMove move(GameStatus s) {
        timeoutReached = false;
        nodesExplorats=1;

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

                    comprovarTimeout();
                    if (score > alfa) alfa=score;
                    if (score > itBestScore){
                       itBestScore=score; 
                       itBestMove=m; 
                    } 

                }

                comprovarTimeout();
                bestMove=itBestMove;
                completeDepth= depth;

            }

        }catch (SearchTimeout e){
            
        }

        return new PlayerMove(bestMove, nodesExplorats, completeDepth, SearchType.MINIMAX_IDS);
    }

    void timeout() {
        timeoutReached = true;
    }

    private static class SearchTimeout extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public SearchTimeout() {
            super(null, null, false, false);
        }
    }

    private void comprovarTimeout() {
        if (timeoutReached) {
            throw new SearchTimeout();
        }
    }

    /** Heurística des del punt de vista de {@code p}. */
    private double evaluate(GameStatus s, PlayerType p) {
        double difPedres = s.getStoneCount(p) - s.getStoneCount(p.opposite());

        return difPedres;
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
        comprovarTimeout(); 

        nodesExplorats++;

        if (s.isGameOver()){
            return finalScore(s);
        }

        if (depth==0){
            double sc=  evaluate(s, s.getCurrentPlayer());
            comprovarTimeout();
            return sc;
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

        comprovarTimeout();
        return bestScore;
    }

}
