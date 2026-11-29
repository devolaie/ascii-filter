package ovh.devolaie.sketches;

import ovh.devolaie.gpu.IntegerGPUprocessor;
import processing.core.PApplet;
import processing.video.Capture;

public class CameraWindow extends PApplet {
    private final UserInterface UI;
    private double timePerFrame = 0;
    private final int SUCCESS = 0;
    private final int FAIL = 1;
    private final int CAMERA_NUMBER;
    private final int WIDTH;
    private final int HEIGHT;
    private final int isColorful;
    IntegerGPUprocessor gpuProcessor;

    Capture cam;

    public CameraWindow(int cameraNumber, int width, int height, UserInterface ui, int isColorful){
        super();
        this.CAMERA_NUMBER = cameraNumber;
        this.WIDTH = width;
        this.HEIGHT = height;
        PApplet.runSketch(new String[]{this.getClass().getName()}, this);
        this.UI = ui;
        this.isColorful = isColorful;
    }
    public void settings(){
        size(WIDTH,HEIGHT);
    }

    public void setup(){
        gpuProcessor = new IntegerGPUprocessor(WIDTH, HEIGHT, isColorful, this);
        if(gpuProcessor.setupCL() != SUCCESS) throw new RuntimeException("OpenCL processor setup failed.");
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
            cam.pixels = gpuProcessor.runCLKernel(cam.pixels);
            cam.updatePixels();
        }
        image(cam, 0, 0);
        textSize(25);
        fill(255, 238, 0);
        text(String.valueOf(timePerFrame), 30, 30);
    }

    public void setTimePerFrame(double time){
        this.timePerFrame = time;
    }

    @Override
    public void exit(){
        try {
            gpuProcessor.release();
            UI.exit();
        } catch (Exception e){
            System.err.println("Failed to release resources.\n" + e.getMessage());
        }
    }
}

