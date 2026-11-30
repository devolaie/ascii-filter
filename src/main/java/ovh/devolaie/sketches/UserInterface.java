package ovh.devolaie.sketches;

import controlP5.*;
import processing.core.PApplet;
import processing.core.PFont;
import processing.video.Capture;

import java.net.URL;
import java.util.Arrays;
import java.util.List;

import static javax.swing.JOptionPane.showMessageDialog;

/** Launcher window for choosing a camera, resolution and color mode. */
public class UserInterface extends PApplet {
    private final int WIDTH = 900;
    private final int HEIGHT = 400;
    private static final String FONT_NAME = "SansSerif";
    private PFont font;
    private ControlP5 cp5;

    public UserInterface(){

    }

    /** Sets the window size. */
    public void settings(){
        size(WIDTH,HEIGHT);
    }

    /** Sets the title, background and builds the GUI. */
    public void setup(){
        surface.setTitle("ASCII Filter");
        background(unhex("383d45"));
        guiSetup();
    }

    /** Redraws the background every frame */
    public void draw(){
        drawPanels();
    }

    /** Draws the background panels. */
    private void drawPanels(){
        noStroke();
        fill(0xff272e38);
        rect(10, 50, 280, 340, 20, 20, 20, 20); // w280 x h280
        rect(310, 50, 280, 340, 20, 20, 20, 20);
        rect(610, 50, 280, 340, 20, 20, 20, 20);
    }

    /** Creates the ControlP5 instance, labels and all panels. */
    private void guiSetup(){
        cp5 = new ControlP5(this);
        cp5.begin();
        cp5.addTextlabel("title")
                .setText("Filtr ASCII")
                .setPosition(375, 0)
                .setColor(0xfff0f6ff)
                .setFont(font(32));
        cp5.addTextlabel("authorTitle")
                .setText("Author")
                .setPosition(110, 55)
                .setColor(0xfff0f6ff)
                .setFont(font(20));
        cp5.addTextlabel("settings")
                .setText("Settings")
                .setPosition(405, 55)
                .setColor(0xfff0f6ff)
                .setFont(font(20));
        cp5.addTextlabel("camera")
                .setText("Camera")
                .setPosition(700, 55)
                .setColor(0xfff0f6ff)
                .setFont(font(20));
        author();
        settingsGUI();
        cameraGUI();
        cp5.end();
    }

    public void author(){
        cp5.addTextlabel("author")
                .setText("devolaie")
                .setPosition(50, 110)
                .setColor(0xfff0f6ff)
                .setFont(font(14));
    }

    /** Builds the color mode selection. */
    public void settingsGUI(){
        cp5.addTextlabel("colorTitle")
                .setText("Color scale")
                .setPosition(325, 80)
                .setColor(0xfff0f6ff)
                .setFont(font(18));

        RadioButton colorRadio = cp5.addRadioButton("colorRadio")
                .setPosition(325, 110)
                .setSize(40, 20)
                .setColorForeground(color(120))
                .setColorActive(color(107, 174, 232))
                .setColorLabel(color(255))
                .setItemsPerRow(1)
                .addItem("Gray scale", 0)
                .addItem("Color", 1)
                .setItemWidth(20)
                .activate(0);

        for(Toggle t:colorRadio.getItems()){
            t.getCaptionLabel().setFont(font(16));
        }
    }

    /** Builds the camera list, resolution fields and start button. */
    public void cameraGUI(){
        cp5.addTextlabel("cameraTitle")
                .setText("Select camera")
                .setPosition(625, 80)
                .setColor(0xfff0f6ff)
                .setFont(font(18));

        String[] cameras = Capture.list();

        if(cameras != null && cameras.length != 0){
            for(int i = 0; i < cameras.length; i++){
                if(cameras[i].length() > 24){
                    cameras[i] = cameras[i].substring(0, 24) + "...";
                }
            }
            List<String> cameraList = Arrays.asList(cameras);
            cp5.addScrollableList("cameraList")
                    .setPosition(625, 110)
                    .setSize(250, 200)
                    .setBarHeight(40)
                    .setItemHeight(25)
                    .addItems(cameraList)
                    .setFont(font(14));

            cp5.addBang("startCamera")
                    .setPosition(725, 350)
                    .setSize(60, 25)
                    .setFont(font(16))
                    .getCaptionLabel()
                    .align(ControlP5.CENTER, ControlP5.CENTER)
                    .setText("Start");

            cp5.addTextfield("cameraX")
                    .setAutoClear(false)
                    .setPosition(625, 300)
                    .setFocus(true)
                    .setSize(100, 25)
                    .setFont(font(16))
                    .setText("1920")
                    .getCaptionLabel()
                    .setText("");

            cp5.addTextfield("cameraY")
                    .setAutoClear(false)
                    .setPosition(780, 300)
                    .setFocus(true)
                    .setSize(100, 25)
                    .setFont(font(16))
                    .setText("1080")
                    .getCaptionLabel()
                    .setText("");

            cp5.addTextlabel("cameraResolution")
                    .setText("X")
                    .setPosition(745, 297)
                    .setColor(0xfff0f6ff)
                    .setFont(font(16));
        }
        else{
            cp5.addTextlabel("noCameraTitle")
                    .setText("No cameras found")
                    .setPosition(625, 110)
                    .setColor(0xfff0f6ff)
                    .setFont(font(14));
        }
    }

    /**
     * DO NOT RENAME
     * Called by ControlP5 with Start button press - linked by name.
     *
     * Reads the settings, rounds the resolution to multiples of 8 and opens the camera window.
     */
    public void startCamera(){
        try{
            System.out.println((int)(cp5.get(RadioButton.class, "colorRadio").getValue()));
            CameraWindow cameraWindow =
                    new CameraWindow(
                            (int) cp5.get(ScrollableList.class, "cameraList").getValue(),
                            Math.round(Integer.parseInt(cp5.get(Textfield.class, "cameraX").getText()) / 8.0f) * 8,
                            Math.round(Integer.parseInt(cp5.get(Textfield.class, "cameraY").getText()) / 8.0f) * 8,
                            this,
                            (int)(cp5.get(RadioButton.class, "colorRadio").getValue())
                    );
        } catch(Exception e){
            showMessageDialog(null, "Could not start camera.");
        }
    }

    private PFont font(int size){
        return createFont(FONT_NAME, size);
    }
}
