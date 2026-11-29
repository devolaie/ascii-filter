package ovh.devolaie.sketches;

import ovh.devolaie.gpu.OpenCLAsciiFilter;
import processing.core.PApplet;
import processing.video.Capture;

public class CameraWindow extends PApplet {
    private final UserInterface UI;
    private final int SUCCESS = 0;
    private final int FAIL = 1;
    private final int CAMERA_NUMBER;
    private final int WIDTH;
    private final int HEIGHT;
    private final int isColorful;
    OpenCLAsciiFilter asciiFilter;

    Capture cam;

    public CameraWindow(int cameraNumber, int width, int height, UserInterface ui, int isColorful){
        super();
        this.CAMERA_NUMBER = cameraNumber;
        this.WIDTH = width;
        this.HEIGHT = height;
        this.UI = ui;
        this.isColorful = isColorful;
        PApplet.runSketch(new String[]{this.getClass().getName()}, this);
    }
    public void settings(){
        size(WIDTH,HEIGHT);
    }

    public void setup(){
        asciiFilter = new OpenCLAsciiFilter(WIDTH, HEIGHT, isColorful);
        if(asciiFilter.setupCL() != SUCCESS) throw new RuntimeException("OpenCL processor setup failed.");
        surface.setTitle("Camera");
        background(unhex("383d45"));

        String[] cameras = Capture.list();
        cam = new Capture(this, WIDTH, HEIGHT, cameras[CAMERA_NUMBER], 30);
        cam.start();
    }

    public void draw(){
        if(cam.available()){
            cam.read();
            cam.loadPixels();
            cam.pixels = asciiFilter.runCLKernel(cam.pixels);
            cam.updatePixels();
        }
        image(cam, 0, 0);
        textSize(25);
        fill(255, 238, 0);
        text(String.valueOf(asciiFilter.getLastFrameTimeMs()), 30, 30);
    }

    @Override
    public void exit(){
        try {
            asciiFilter.release();
            UI.exit();
        } catch (Exception e){
            System.err.println("Failed to release resources.\n" + e.getMessage());
        }
    }
}

