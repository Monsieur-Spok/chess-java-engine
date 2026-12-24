package net.spok.chess;



public class bestMoveComputation extends checker implements Runnable{       //using inheritance is probably a shit idea but I'll change it
    private volatile int retour;
    private boolean side;
    private short deepness;      //I know it depth but idk

    
    bestMoveComputation(int[][] checkerboard, boolean side, int deepness){
        this.set(checkerboard);
        this.side = side;
        this.deepness = (short)deepness;
    }

    @Override
    public void run(){
        this.retour = bestMoveComputation(side, deepness);
    }



    public int getretour() {
        return retour;
    }
}
