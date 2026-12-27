package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.IAuto;
import edu.upc.epsevg.prop.bombardment.IPlayer;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerMove;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import edu.upc.epsevg.prop.bombardment.SearchType;
import java.util.List;
import java.awt.Point;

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

    @Override
    public void timeout() {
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

    @Override
    public String getName() {
        return name;
    }

    /** Heurística des del punt de vista de {@code p}. */
    private double evaluate(GameStatus s, PlayerType p) {
        double difPedres = s.getStoneCount(p) - s.getStoneCount(p.opposite());

        /* Balanç d'explosions de moment incorrecte
        int millorExplosioPropia=0;
        int millorExplosioRival=0;

        for ( Point pedra : s.getStones(p)){
            int balanc =s.explosionBalance(pedra.x, pedra.y);

            if (millorExplosioPropia<balanc) millorExplosioPropia=balanc;
        }

        for ( Point pedra : s.getStones(p.opposite())){
            int balanc =s.explosionBalance(pedra.x, pedra.y);

            if (millorExplosioRival<balanc) millorExplosioRival=balanc;
        }

        int balancExplosio = millorExplosioPropia - millorExplosioRival;
        */
       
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
