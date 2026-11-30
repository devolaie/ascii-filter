package ovh.devolaie;

import ovh.devolaie.sketches.UserInterface;
import processing.core.PApplet;

/** Entry point - starts the launcher window. */
public class Main extends PApplet {
    /** Creates the launcher and runs it as a Processing sketch */
    public static void main(String[] args) {
        try{
            UserInterface userInterface = new UserInterface();
            PApplet.runSketch(new String[]{"ovh.devolaie.sketches.UserInterface"}, userInterface);
        } catch (Exception e){
            System.err.println("Main app failed to start.\n" + e.getMessage());
        }
    }
}

