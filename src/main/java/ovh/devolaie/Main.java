package ovh.devolaie;

import ovh.devolaie.sketches.UserInterface;
import processing.core.PApplet;

public class Main extends PApplet {
    public static void main(String[] args) {
        try{
            UserInterface userInterface = new UserInterface();
            PApplet.runSketch(new String[]{"ovh.devolaie.sketches.UserInterface"}, userInterface);
        } catch (Exception e){
            System.err.println("Main app failed to start.\n" + e.getMessage());
        }
    }
}

