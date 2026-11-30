package ovh.devolaie.sketches;

import ovh.devolaie.gpu.OpenCLAsciiFilter;
import processing.core.PApplet;
import processing.video.Capture;

/**
 * Live view
 * Captures frames, runs them through the ASCII filter and draws the result.
 */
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

    /** Stores the settings and opens the window */
    public CameraWindow(int cameraNumber, int width, int height, UserInterface ui, int isColorful){
        super();
        this.CAMERA_NUMBER = cameraNumber;
        this.WIDTH = width;
        this.HEIGHT = height;
        this.UI = ui;
        this.isColorful = isColorful;
        PApplet.runSketch(new String[]{this.getClass().getName()}, this);
    }

    /** Sets the window size to the capture resolution */
    public void settings(){
        size(WIDTH,HEIGHT);
    }

    /** Initialises OpenCL and starts the camera at 30 fps. */
    public void setup(){
        asciiFilter = new OpenCLAsciiFilter(WIDTH, HEIGHT, isColorful);
        if(asciiFilter.setupCL() != SUCCESS) throw new RuntimeException("OpenCL processor setup failed.");
        surface.setTitle("Camera");
        background(unhex("383d45"));

        String[] cameras = Capture.list();
        cam = new Capture(this, WIDTH, HEIGHT, cameras[CAMERA_NUMBER], 30);
        cam.start();
    }

    /** Filters each new camera frame and draws it with the frame time overlay. */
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

    /** Releases OpenCL resources and closes the launcher. */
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

