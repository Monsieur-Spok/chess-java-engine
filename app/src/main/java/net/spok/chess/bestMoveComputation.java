package net.spok.chess;

public class bestMoveComputation implements Runnable{
    private volatile int caca;

    bestMoveComputation(int caca){
        this.caca = caca;
    }

    @Override
    public void run(){
        for (int i = 0; i < 5; i++) {
            try {
                Thread.sleep(1000);
                System.out.println(caca);
            } catch (InterruptedException e) {
                System.out.println("no!!");
            }
            caca++;
        }
    }

    public int getCaca() {
        return caca;
    }
}
