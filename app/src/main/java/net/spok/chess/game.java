package net.spok.chess;


import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

public class game {
    private checker checker= new checker();


    private boolean joueur1 = true;
    private boolean joueur2 = false;
    private short deepness = 5;

    
    private HashMap<String, Integer> inputHashMap = new HashMap<String, Integer>(); 
    {
        inputHashMap.put("1", 0);
        inputHashMap.put("2", 1);
        inputHashMap.put("3", 2);
        inputHashMap.put("4", 3);
        inputHashMap.put("5", 4);
        inputHashMap.put("6", 5);
        inputHashMap.put("7", 6);
        inputHashMap.put("8", 7);

        inputHashMap.put("A", 0);
        inputHashMap.put("B", 1);
        inputHashMap.put("C", 2);
        inputHashMap.put("D", 3);
        inputHashMap.put("E", 4);
        inputHashMap.put("F", 5);
        inputHashMap.put("G", 6);
        inputHashMap.put("H", 7);
    }

    game (){
        // ...
    }
    game(boolean J1, boolean J2, int deepness){
        joueur1 = J1;
        joueur2 = J2;
        this.deepness = (short)deepness;
    }
    game(boolean J1, boolean J2, int deepness, int[][] checkerboard){
        joueur1 = J1;
        joueur2 = J2;
        this.deepness = (short)deepness;
        this.checker = new checker(checkerboard);
    }


    public void start(){
    Scanner input = new Scanner(System.in);
    boolean side = true;
    boolean joueur = joueur1;
    checker.print();

        
        while (Math.abs(checker.evaluation(side))<1000) {   // tant que le roi n'est pas capturé
            if (side) {
                joueur = joueur1;
                System.out.println("tour du Joueur 1 : ");
            }else{
                joueur = joueur2;
                System.out.println("tour du Joueur 2 : ");
            }

            
            if (!joueur) {
                checker.bestMove(side, deepness);
            } else{
                String[] coup;
                

                boolean condition = true;      //awfully unreadable codee I'm vomiting at it
                do{     //I feel smart using this       G3 H4   le machin en G3 tu le met en H4 si possible
                    coup = input.nextLine().split("");      //a regex I understand nothing to but idk turns I did care
                    if (coup.length == 5 && this.inputHashMap.get(coup[3]) != null && this.inputHashMap.get(coup[4]) != null && this.inputHashMap.get(coup[1]) != null && this.inputHashMap.get(coup[0]) != null && checker.side(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1])) == side) {
                        List<int[]> coordinates =  checker.getMovePiece(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1]));

                        boolean test = false;
                        for (int[] is : coordinates) {
                            if (this.inputHashMap.get(coup[3]) == is[0] && this.inputHashMap.get(coup[4]) == is[1]){test = true;}
                        }

                        if (test){
                           
                            int guess;
                            switch (checker.piece(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1]))) {      //"what it become"
                                case 10001:
                                    guess = 10000 * checker.sideInt(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1]));
                                    break;
                                
                                case 9:
                                    guess = 10 * checker.sideInt(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1]));
                                    break;

                                case 51:
                                    guess = 50 * checker.sideInt(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1]));
                                    break;

                                default:
                                    guess = checker.piece(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1])) * checker.sideInt(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1]));
                                    break;
                                }
                            checker.makeAMove(this.inputHashMap.get(coup[0]), this.inputHashMap.get(coup[1]), this.inputHashMap.get(coup[3]), this.inputHashMap.get(coup[4]), guess);
                            condition = false;

                        }
                    }
                }while (condition);

                
                checker.print();

            }

            side = !side;
            System.out.println("");


        }

        if(Math.abs(checker.evaluation(side)) > 1000 ){
            System.out.println("La team " + ((!side) ? "blanc" : "noir") + " a gagné.");
        }else{
            System.out.println("égalité");
        }
        input.close();
    }
    

}
