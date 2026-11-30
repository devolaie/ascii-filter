# ASCII Filter
A real-time webcam filter that turns the camera feed into ASCII art using the GPU.
It was written as a university project for the *Advanced Image Processing Methods* course
to try out GPU programming with OpenCL.

![Example #1](/assets/image-1.png)
![Example #2](/assets/image-2.png)

## How it works
1. A small launcher window lets you pick a camera, resolution and color mode.
2. Each camera frame is uploaded to the GPU through OpenCL.
3. The kernel splits the frame into 8x8 pixel cells and runs one work item per cell. It uses a box filter to average RGB values from the cell and converts the average to luminance.
4. Luminance is mapped onto a glyph map stored as an 8x8 bitmap font.
5. Selected glyphs are drawn in white (grayscale mode) or in the cell's average color (color mode).
6. The result is read back and displayed.

## Documentation
This project was originally documented in a report written for the course.
That report is not included here, but parts of it were moved into this README
and the Javadoc comments in the source.

## Requirements
- **JDK 26 or newer:** Used libraries require Foreign Function & Memory API to function properly.
- **OpenCL runtime:** It ships with most currently available AMD, NVIDIA and Intel GPU drivers. If no GPU device is found, the app will attempt to fall back to an OpenCL CPU device.
- **GStreamer:** Used by Processing Video for camera capture. There are two available options:
  - **System-wide install (recommended):** Processing Video should be able to detect it automatically if environment variable is set during installation.
  - **Bundled copy:** Processing Video ships with GStreamer, however some cameras might not be detected. For example, **OBS Virtual Camera** did not show up during testing.

> **Windows 11 and Smart App Control**
> 
> GStreamer may be blocked by Smart App Control and 
> the app cannot start without it working. Console output will display messages
> similar to `blocked by an App Control policy`. Defender exclusions do not help
> and Smart App Control currently has no per-app exceptions.

## Setup
Most dependencies come from Maven Central, however two libraries either are not published
or are outdated there. Those have to be downloaded into a `lib/` folder, which is referenced in Maven dependencies.

| File | Where to get |
|---|---|
| `lib/video.jar` | [Processing Video](https://github.com/processing/processing-video/releases)
| `lib/controlP5.jar` | [ControlP5](https://github.com/sojamo/controlp5/releases)

In the launcher, pick a camera and enter a resolution **your camera supports natively**. The default 1920x1080 only works with Full HD cameras.
See [**Known issues**](#known-issues).

## Built with
- [Processing](https://processing.org/)
- [Processing Video](https://github.com/processing/processing-video)
- [ControlP5](https://github.com/sojamo/controlp5)
- [JOCL](http://www.jocl.org/)
- [GStreamer](https://gstreamer.freedesktop.org/)

## Known issues
- [x] ~~The kernel and GUI font were loaded through `URL.getPath()`, which broke on paths with spaces.~~
- [ ] **Camera resolution mismatch:** if the camera delivers a different size than the one entered in the launcher, the frames no longer fit the OpenCL buffers. Currently there is no guard for it.

## Planned improvements
- **Edge-aware glyphs:** Run edge detection and draw `/ | \ -` along edges for a cleaner image.
- **Keep frames on the GPU:** Every frame goes through this path `camera -> CPU -> GPU -> CPU -> Processing -> Screen`. A compute shader in OpenGL or Vulkan writing straight to a texture would remove readback.
- **Drop Processing:** Processing was used here to learn a few things about it. Switching libraries should remove GStreamer setup that makes this project hard to run.