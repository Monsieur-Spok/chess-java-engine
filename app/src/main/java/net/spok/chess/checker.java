package net.spok.chess;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

public class checker {

    /*
    blanc : positif ++
    noir : neg --
    pion : 10
    pion que je peux en passant : 9
    roi unmove : 10001
    roi : 10000
    cavalier : 31
    fou : 30 mais ca va changer pour evaluer les points
    tour unmove = 51
    tour = 50
    dame = 90
    */
    private int [][] checkerboard = {
        {51   ,10,0,0,0,0,-10,   -51},
        {31   ,10,0,0,0,0,-10,   -31},
        {30   ,10,0,0,0,0,-10,   -30},
        {90   ,10,0,0,0,0,-10,   -90},
        {10001,10,0,0,0,0,-10,-10001},
        {30   ,10,0,0,0,0,-10,   -30},
        {31   ,10,0,0,0,0,-10,   -31},
        {53   ,10,0,0,0,0,-10,   -53},
    };


    private HashMap<Integer, String> output = new HashMap<Integer, String>();       //use to output graphical thing
    {  // filling the hashmap with my bare keyboard cause i don't like "->" this shit       
        output.put(0, " ");
    

        output.put(51, "T");
        output.put(53, "T");
        output.put(50, "T");

        output.put(-51, "t");
        output.put(-53, "t");
        output.put(-50, "t");


        output.put(31, "C");
        output.put(-31, "c");


        output.put(30, "B");
        output.put(-30, "b");


        output.put(90, "Q");
        output.put(-90, "q");


        output.put(10001, "K");
        output.put(10000, "K");

        output.put(-10001, "k");
        output.put(-10000, "k");


        output.put(10, "P");
        output.put(-10, "p");

        output.put(9, "P");
        output.put(-9, "p");


        output.put(123, "X");       //debug to facilitate getting graphical output
        output.put(-123, "O");
    }
    


    checker(){
        //...
    }
    checker(int [][] checkerboard){     //if we want a custom board for example
        for (int i = 0; i < 8; i++) {
            this.checkerboard[i] = checkerboard[i].clone();
        }
    }


    //getter and setter
    public void set(int[][] checkerboard){      //set the hole board
        for (int c = 0; c<8; c++){
            this.checkerboard[c] = checkerboard[c].clone();
        }
    }
    public void set(int x, int y, int value){      //set a case of the board
        this.checkerboard[x][y] = value;
    }
    public int get(int x, int y){   //return a specific case
        return this.checkerboard[x][y];
    }


    //get state of the different pieces such as color or what type
    public boolean side(int x, int y){     //return a boolean for each side true for positive and empty
        return this.checkerboard[x][y] >= 0;        
    }
    public int sideInt(int x, int y){      //return -1 or 1 depending of the side
        return Math.abs(this.checkerboard[x][y])/this.checkerboard[x][y];
    }
    public int piece(int x, int y){        // return the base value of the piece
        return Math.abs(this.checkerboard[x][y]); 
    }


    //decide wether I can eat a piece but output is random if empty cell
    private boolean eat(int x, int y, int tox, int toy){        //return wether we have 2 time the same side of pieces when trying to eat
        return (!(tox < 0 || tox > 7 || toy < 0 || toy > 7) && (this.side(tox, toy) ^ this.side(x, y) || this.checkerboard[tox][toy] == 0)) ;   //lol i used xor had to googled it btw
    }
    private List<int[]> eat(int x, int y, List<int[]> testedMoves) {    //I assume here that I already know that nothing is out of bound and that the move are legal 
        boolean side = this.side(x, y);
        int currentMove;
        for (int i = 0; i < testedMoves.size(); i++) {
            currentMove = this.checkerboard[testedMoves.get(i)[0]][testedMoves.get(i)[1]];      //crazy for nothing
            if ((currentMove != 0 && ((currentMove >= 0) == side))){      
                testedMoves.remove(i);
            }
        }
        return testedMoves;
    }
   

    //well an helper for "getMovePiece"
    private  List<int[]> helperFouDameTour(int[][] direction, int x, int y){    //absolute cinema code simple^zywoo^kennyS prime awp level of code

        List<int[]> coordinates = new ArrayList<>();

        int coeffcient;
        int testedX;
        int testedY;
        int limX;
        int limY;


        for (int[] current : direction) {   //my code doesn't look dumb so I 'll try to explain it : it just get a coefficient that will tell the loop which direction we are itering toward
            coeffcient = 1;
            testedX = x + (current[0] * coeffcient);
            testedY = y + (current[1] * coeffcient);
            limX = current[0] == -1 ? 0 : 7;
            limY = current[1] == -1 ? 0 : 7;
            

            while (!(testedX * current[0] > limX || testedY * current[1] > limY) && this.checkerboard[testedX][testedY] == 0) {       //ca ne va pas marcher du premier coup mais inchallah //this is art
                
                coordinates.add(new int[] {testedX, testedY});

                coeffcient++;
                testedX = x + (current[0] * coeffcient);    //rewriting the same code but i didn't say i was smart (i did but idk) -> writing a function so I am smart
                testedY = y + (current[1] * coeffcient);
            }
            if (eat(x, y, testedX, testedY)){
                coordinates.add(new  int[] {testedX, testedY});
            }
        }
        return coordinates;

    }

    //the function that give the possible moves for a piece / all the piece of a player
    public List<int[]> getMovePiece(int x, int y){   //return a list of all the possible cases depending of the starting position of the piece studied 
        
        List<int[]> coordinates = new ArrayList<>();
        
        //I will use a case because it 'll be easier to read
        int piece = this.piece(x, y);


        switch (piece) {

            case 9: //le pion que je peux en passant
            case 10:        //le pion

                //pawn move following the y axis in either + or - depending on this thing below
                short sens = (short)(this.side(x, y) ? 1 : -1);

                if (y!=((sens+1)*7)/2) {   //condition check out of bound with weird math
                    if (this.checkerboard[x][y+sens] == 0){
                        coordinates.add(new int[] {x, y+sens});   //just going forward if empty
                        if (((y == 1 && sens == 1)  || (y == 6 && sens == -1)) && this.checkerboard[x][y+(sens*2)] == 0){coordinates.add(new int[]{x, y+(sens*2)});} // going forward 2 step
                    }
                    if (x<7 && eat(x, y, x+1, y+sens) && checkerboard[x+1][y+sens]!=0) { //taking
                        coordinates.add(new int[] {x+1, y+sens});   
                    }
                    if (x>0 && eat(x, y, x-1, y+sens) && checkerboard[x-1][y+sens]!=0) {
                        coordinates.add(new int[] {x-1, y+sens});
                    }
                    if (x<7 && piece(x+1, y) == 9 && this.checkerboard[x+1][y+sens] == 0) { // en passant
                        coordinates.add(new int[] {x+1, y+sens});
                    }else if (x>0 && piece(x-1, y) == 9 && this.checkerboard[x-1][y+sens] == 0) {
                        coordinates.add(new int[] {x-1, y+sens});   //I did bad copy paste and found out only days later that I had put "+" instead of "-"
                    }
                }
                break;



            //le roi
            case 10001:     //je crois ca marche de mettre deux cas comme ca
            if (this.checkerboard[0][y] == 51 && this.checkerboard[1][y] == 0 && this.checkerboard[2][y] == 0 && this.checkerboard[3][y] == 0){     //grand rock 
                coordinates.add(new int[] {2, y});
            }
            if (this.checkerboard[7][y] == 51 && this.checkerboard[6][y] == 0 && this.checkerboard[5][y] == 0){     //petit rock 
                coordinates.add(new int[] {6, y});
            }
            case 10000:     //le roi si il a bouge ou pas

                boolean limxPlus = x<7;   //check wether it is on bound
                boolean limxMoins = x>0;
                boolean limyPlus = y<7;
                boolean limyMoins = y>0;

                
                    
                

                if (limxPlus) {
                    if (limyPlus){
                        coordinates.add(new int[] {x+1, y+1});      //bad code but idk it's fast (and painful to write)
                    }
                    coordinates.add(new int[] {x+1, y  });
                    if (limyMoins){
                        coordinates.add(new int[] {x+1, y-1});
                    }
                }
                if (limyPlus) {
                    coordinates.add(new int[] {x  , y+1});
                }
                if (limxMoins){
                    if (limyPlus){
                        coordinates.add(new int[] {x-1, y+1});
                    }
                    if (limyMoins){
                        coordinates.add(new int[] {x-1, y-1});
                    }
                    coordinates.add(new int[] {x-1, y  });
                }
                if (limyMoins){
                    coordinates.add(new int[] {x  , y-1});
                }

                

                eat(x, y, coordinates);
                break;
            
            
            case 31:    //le cavalier
                
                //same bad code as last one ig
                if (x<6){
                    if (y<7){ coordinates.add(new int[] {x+2, y+1}); } 
                    if (y>0){coordinates.add(new int[] {x+2, y-1}); }     
                }
                if (x<7){
                    if (y<6){coordinates.add(new int[] {x+1, y+2});}
                    if (y>1){coordinates.add(new int[] {x+1, y-2});}
                }
                if (x>0){
                    if (y<6){coordinates.add(new int[] {x-1, y+2});}
                    if (y>1){coordinates.add(new int[] {x-1, y-2});}
                }
                if (x> 1){
                    if (y<7){coordinates.add(new int[] {x-2, y+1});}
                    if (y>0){coordinates.add(new int[] {x-2, y-1});}
                }

                eat(x,y, coordinates);
                break;


            case 50:    //la tour
            case 51:        //  MAYBE MY SMARTEST PIECE OF CODE (I'm proud of it because I overcomplicated it so bad for it to run fast) // moved to helperFouDameTour
                int[][] direction = {{+1, 0}, {-1, 0}, {0, +1}, {0, -1}};   //seems clever to me
                coordinates = helperFouDameTour(direction, x, y);
                break;
            
            case 30:    //le fou
                direction = new int[][] {{+1, +1}, {-1, -1}, {-1, +1}, {+1, -1}};
                coordinates = helperFouDameTour(direction, x, y);
                break;

            case 90:    //la dame
                direction = new int[][] {{+1, 0}, {-1, 0}, {0, +1}, {0, -1}, {+1, +1}, {-1, -1}, {-1, +1}, {+1, -1}};
                coordinates = helperFouDameTour(direction, x, y);
                break;

            default:
                break;
        }


        return coordinates;
    }
    public ArrayList<int[][]> getAllMove(boolean side){    //syntax : [[[piece that is moving, what it become],[startx, starty], spot1, spot2, ..., spotn], ..., [[piecen, what it become], spot1, ..., spotn]]     btw spot refers to the coordinate so int[2]
        //to anyone reading this I wanna say this is a decent piece of code
        ArrayList<int[][]> everyPieces = new ArrayList<>();
        for (int i = 0; i < 8; i++) {       //got stuck for about half an hour because I've put a 7 instead of a 8.
            for (int j = 0; j < 8; j++) {
                if (this.side(i, j) == side && this.checkerboard[i][j] != 0){

                    List<int[]> coordinates = getMovePiece(i, j);
                    everyPieces.add(new int[2+coordinates.size()][2]);

                    everyPieces.getLast()[0][0] = this.checkerboard[i][j];      //we set "the piece that is moving"
                    everyPieces.getLast()[1][0] = i;           //"startx"
                    everyPieces.getLast()[1][1] = j;           //"starty"
                    //we need to change this later to control wether we can rock (tower + king) or en passant I was thinking about a switch for this 
                    switch (piece(i, j)) {      //"what it become"
                        case 10001:
                            everyPieces.getLast()[0][1] = 10000 * sideInt(i, j);
                            break;
                        
                        case 9:
                            everyPieces.getLast()[0][1] = 10 * sideInt(i, j);
                            break;

                        case 51:
                            everyPieces.getLast()[0][1] = 50 * sideInt(i, j);
                            break;

                        default:
                            everyPieces.getLast()[0][1] = this.checkerboard[i][j];
                            break;
                    }



                    for (int k = 2; k < everyPieces.getLast().length; k++) {
                        everyPieces.getLast()[k] = coordinates.get(k-2);
                    }

                }
            }
        }
        return everyPieces;
    }


    //the function that are used to get an estimation of how much a team is winning at an instants
    public int evaluation(boolean side){

        int score = 0;  //here we just somme all the pieces to see who is winning 
        for (int[] is : this.checkerboard) {
            for (int element : is) {
                score  = score + element;
            }
        }

        int[][] middle = new int[][] {{3,4},{4,4},{4,3},{3,3}};     //on rajoute des points si on a des trucs au milieu     Dedicace a Mr Le Souef pour la liste de coordonées
        for (int[] coordinate : middle) {
            if(this.checkerboard[coordinate[0]][coordinate[1]]!=0){
                score = score + (side(coordinate[0], coordinate[1])? 3 : -3);
            }
        }

        for (int i = 0; i < 8; i++) {       //on lui fait developper ses pieces a ce fdp
            if(this.checkerboard[i][0] != 0 && side(i, 0)){
                score--;
            }
            if (side(i,7)) {
                score++;
            }
        }


        return score * (side ? 1:-1);
    }

    //make a move (nice music btw) basically handle the weird move and edge cases
    public void makeAMove(int x, int y, int tox, int toy, int guess){
        switch (piece(x, y)) {
            case 10001:     //les tours si on rock
                if (x == 2) {
                    this.checkerboard[0][y] = 0;
                    this.checkerboard[3][y] = 50 * sideInt(x, y);
                }else if(x == 6){
                    this.checkerboard[7][y] = 0;
                    this.checkerboard[5][y] = 0;
                }
                break;


            case 9: //le pion que je peux en passant
            case 10:        //le pion
                if (Math.abs(y-toy) == 2){      //je set le pion pour qu'on puisse le prendre en en passant si il avance de 2
                    guess = 9*sideInt(x, y);
                }else if(tox != x && this.checkerboard[tox][toy] == 0){   //en passant
                    this.checkerboard[tox][y] = 0;
                }else if (toy == 0 || toy == 7){     //promote
                    guess = 90 * sideInt(x, y);
                }
                break;
        }

        this.checkerboard[x][y] = 0;
        this.checkerboard[tox][toy] = guess;
        
    }

    //the start of the madness of the computation of the best move lol I'm trying to copy what I've wrote for my tic tac toe
    public void bestMove(boolean side, short deepness){     //deepness control how far in the future we see wih the code (really big impact probably shouldn't go above 5 on my pc so 7 is probably the max)

        ArrayList<int[][]> moves = this.getAllMove(side);       // la liste des coups possibles
        ArrayList<int[]> score = new ArrayList<int[]>();                                 //la liste des valeurs pour chaque coups
        ArrayList<Thread[]> threads = new ArrayList<Thread[]>();       //les differents thread pour que je puisse faire du multithreading et utiliser tout les coeurs du cpu
        ArrayList<bestMoveComputation[]> listBestMoveComputations = new ArrayList<bestMoveComputation[]>();     //je stosk la class que je vais utiliser pour mes thread
        checker computation = new checker(this.checkerboard);   // une nouvelle planche de jeu pour pas avoir de pbm avec les addresses memoires 


        //on itere sur tout les coups
        int[] startingPiece;
        int[] arrivingPiece;
        for (int i = 0; i < moves.size(); i++) {
            startingPiece = moves.get(i)[0];
            arrivingPiece = moves.get(i)[1];

            score.add(new int[moves.get(i).length-2]);    //just store shit
            threads.add(new Thread[moves.get(i).length-2]);
            listBestMoveComputations.add(new bestMoveComputation[moves.get(i).length-2]);

            for (int j = 2; j < moves.get(i).length; j++) {

                computation.set(this.checkerboard);     //on joue le coup dans une copie de l'échéquier
                computation.makeAMove(moves.get(i)[1][0], moves.get(i)[1][1], moves.get(i)[j][0], moves.get(i)[j][1], moves.get(i)[0][1]);      //x, y, tox, toy, guess         hopefully no mistake here

                score.get(i)[j-2] = computation.evaluation(side)*(deepness+1);      //on set la premiere value et on va rajouter petit a petit les truc obtenu avec de la recursivite

                listBestMoveComputations.get(i)[j-2] = new bestMoveComputation(computation.checkerboard, !side, (short)deepness);
                
                threads.get(i)[j-2] = new Thread(listBestMoveComputations.get(i)[j-2]);
                threads.get(i)[j-2].start();//    //RECURSIVITY HERE    
                
            }
        }

        for (Thread[] litsT : threads) {        //on fait en sorte que le programme attende que tout les thread soient terminés
            for (Thread t : litsT) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    //basically praying for this not to happen
                    System.out.println("well we're fucked");
                }
            }
        }

        for (int i = 0; i < listBestMoveComputations.size(); i++) {
            for (int j = 0; j < listBestMoveComputations.get(i).length; j++) {
                score.get(i)[j] = score.get(i)[j] + listBestMoveComputations.get(i)[j].getretour();     //on rajoute les truc obtenu recursivement
            }
        }


        // on itere sur la liste de scores pour trouver le meilleur
        ArrayList<int[]> bestIndex = new ArrayList<int[]>();
        for (int i = 0; i < score.size(); i++) {
            for (int j = 0; j < score.get(i).length; j++) {
                if (bestIndex.size() == 0 || score.get(bestIndex.getFirst()[0])[bestIndex.getFirst()[1]] < score.get(i)[j]) {
                    bestIndex = new ArrayList<int[]>();
                    bestIndex.add(new int[] {i,j});
                }else if(score.get(bestIndex.getFirst()[0])[bestIndex.getFirst()[1]] == score.get(i)[j]){
                    bestIndex.add(new int[] {i,j});
                }
            }
        }

        int[] randBestIndex = bestIndex.get((int)(Math.random()*bestIndex.size()));     //we just make sure to add a bit of randomness for the option that have the same rating

        randBestIndex[1] = randBestIndex[1]+2;
        
        this.makeAMove(moves.get(randBestIndex[0])[1][0], moves.get(randBestIndex[0])[1][1], moves.get(randBestIndex[0])[randBestIndex[1]][0], moves.get(randBestIndex[0])[randBestIndex[1]][1], moves.get(randBestIndex[0])[0][1]);
        this.print();

    }



    public int bestMoveComputation (boolean side, short deepness){
        if (deepness == 0){
            return 0;
        }

        ArrayList<int[][]> moves = this.getAllMove(side);
        ArrayList<Integer> movesValue = new ArrayList<Integer>();
        checker checkerCopy = new checker();

        //on itere sur tout les coups
        int[] startingPiece;
        int[] arrivingPiece;
        for (int i = 0; i < moves.size(); i++) {
            startingPiece = moves.get(i)[0];
            arrivingPiece = moves.get(i)[1];
            for (int j = 2; j < moves.get(i).length; j++) {
                checkerCopy.set(this.checkerboard);     //on joue le coup dans une copie de l'échéquier
                checkerCopy.makeAMove(moves.get(i)[1][0], moves.get(i)[1][1], moves.get(i)[j][0], moves.get(i)[j][1], moves.get(i)[0][1]);      //x, y, tox, toy, guess 

                movesValue.add(checkerCopy.bestMoveComputation(!side, (short)(deepness-1))+(checkerCopy.evaluation(side)*deepness));     // we make a coefficient for every deepness end we add the current score to the past one.
            }
        }
        int result = -1000;
        if (movesValue.size() != 0){
            result = movesValue.getFirst();
            for (int i = 1; i < movesValue.size(); i++) {
                if (result < movesValue.get(i)) {
                    result  = movesValue.get(i);
                }
            }
        }

        return -result;
    }

    //output
    public void print(){        //print the board, i should add a way to decide which pov later


        System.out.println("  A B C D E F G H");
        for (int y = 7; y >= 0; y--) {
            System.out.print((y+1)+" ");
            for (int x = 0; x <= 6; x++) {
                System.out.print(this.output.get(this.checkerboard[x][y])+"|");
            }
            System.out.println(this.output.get(this.checkerboard[7][y]));
            if (y!=0){  System.out.println("  -+-+-+-+-+-+-+-");  }
        }
    }

}