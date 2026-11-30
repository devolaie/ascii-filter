package ovh.devolaie.gpu;

import org.jocl.*;
import ovh.devolaie.font.Font;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.jocl.CL.*;

/**
 * OpenCL code
 * Sets up the device and runs the ASCII filter kernel on each frame.
 */
public class OpenCLAsciiFilter {
    private static final String KERNEL_FILE = "ascii_filter.cl";
    private static final String KERNEL_NAME = "asciiFilter";
    public static final int SUCCESS = 0;
    public static final int FAIL = 1;
    private boolean shutdown = false;
    private String source;
    private int isColorful;

    private final int width;
    private final int height;
    private final int size;
    private int[] outputArray;

    private final String deviceType = "gpu";
    private int groupSizeX;
    private int groupSizeY;

    private long[] maxWorkGroupSize = new long[1];
    private int[] maxDimensions = new int[1];
    private long[] maxWorkItemsSizes = new long[1];
    private long[] totalLocalMemory = new long[1];
    private long[] usedLocalMemory = new long[1];

    private double lastFrameTimeMs = 0;

    private cl_context context;
    private cl_device_id devices[];

    private cl_mem sourceBuffer;
    private cl_mem outputBuffer;
    private cl_mem fontBuffer;

    private cl_command_queue commandQueue;
    private cl_program program;
    private cl_kernel kernel;

    long[] globalThreads;
    long[] localThreads;

    /** Stores the frame size and color mode.
     * setupCL() should be called before further usage.
     */
    public OpenCLAsciiFilter(int width, int height, int isColorful){
        this.width = width;
        this.height = height;
        this.size = this.width * this.height;
        this.groupSizeX = 8;
        this.groupSizeY = 8;
        this.isColorful = isColorful;
        outputArray = new int[size];
    }

    /**
     * Creates the context, queue, buffers and kernel. Uses the first platform's GPU.
     * Attempts to fall back to CPU if no suitable GPU found.
     * Errors are thrown as CLException.
     */
    public int setupCL(){
        globalThreads = new long[]{(long) width/8, (long) height/8};

        int[] status = new int[1];
        long[] deviceListSize = new long[1];

        long dType;

        if(deviceType.compareTo("cpu") == 0){
            dType = CL_DEVICE_TYPE_CPU;
        }else{
            dType = CL_DEVICE_TYPE_GPU;
        }

        cl_platform_id[] platforms = new cl_platform_id[1];
        clGetPlatformIDs(platforms.length, platforms, null);
        cl_context_properties contextProperties = new cl_context_properties();
        contextProperties.addProperty(CL_CONTEXT_PLATFORM, platforms[0]);

        context = clCreateContextFromType(contextProperties, dType, null, null, status);

        if(status[0] != CL_SUCCESS && dType == CL_DEVICE_TYPE_GPU){
            System.out.println("Unsupported GPU device. Falling back to CPU...");
            context = clCreateContextFromType(contextProperties, CL_DEVICE_TYPE_CPU, null, null, status);
        }

        CL.setExceptionsEnabled(true);

        status[0] = clGetContextInfo(context, CL_CONTEXT_DEVICES, 0, null, deviceListSize);

        devices = new cl_device_id[(int)deviceListSize[0] / Sizeof.cl_device_id];

        status[0] = clGetContextInfo(context, CL_CONTEXT_DEVICES, deviceListSize[0], Pointer.to(devices), null);

        cl_queue_properties properties = new cl_queue_properties();
        commandQueue = clCreateCommandQueueWithProperties(context, devices[0], properties, null);

        // maxWrokGroupSize
        status[0] = clGetDeviceInfo(devices[0], CL_DEVICE_MAX_WORK_GROUP_SIZE, Sizeof.size_t, Pointer.to(maxWorkGroupSize), null);

        status[0] = clGetDeviceInfo(devices[0], CL_DEVICE_MAX_WORK_ITEM_DIMENSIONS, Sizeof.cl_uint, Pointer.to(maxDimensions), null);

        // maxWorkItemsSizes
        maxWorkItemsSizes = new long[maxDimensions[0]];
        status[0] = clGetDeviceInfo(devices[0], CL_DEVICE_MAX_WORK_ITEM_SIZES, (long) Sizeof.size_t * maxDimensions[0], Pointer.to(maxWorkItemsSizes), null);

        findBestWorkGroupSizes((int)width / 8, (int) height / 8, (int) maxWorkGroupSize[0]);
        localThreads = new long[]{groupSizeX, groupSizeY};

        if (groupSizeX > maxWorkItemsSizes[0] || groupSizeY > maxWorkItemsSizes[1] || (long) groupSizeX * groupSizeY > maxWorkGroupSize[0]) {
            throw new RuntimeException("Unsupported: Device does not support requested number of work items.");
        }

        status[0] = clGetDeviceInfo(devices[0], CL_DEVICE_LOCAL_MEM_SIZE, Sizeof.cl_ulong, Pointer.to(totalLocalMemory), null);

        sourceBuffer = clCreateBuffer(context, CL_MEM_READ_ONLY | CL_MEM_ALLOC_HOST_PTR, (long) Sizeof.cl_int * this.size, null, status);

        outputBuffer = clCreateBuffer(context, CL_MEM_WRITE_ONLY | CL_MEM_ALLOC_HOST_PTR, (long) Sizeof.cl_int * this.size, null, status);

        Font f = new Font();
        byte[] font = f.getFlatFont();
        fontBuffer = clCreateBuffer(context, CL_MEM_READ_ONLY | CL_MEM_COPY_HOST_PTR, (long) Sizeof.cl_char * font.length, Pointer.to(font), status);

        source = readKernelSource(KERNEL_FILE);
        program = clCreateProgramWithSource(context, 1, new String[]{source}, new long[]{source.length()}, status);

        status[0] = clBuildProgram(program, 1, devices, null, null, null);

        kernel = clCreateKernel(program, KERNEL_NAME, status);

        status[0] = clSetKernelArg(kernel, 0, Sizeof.cl_mem, Pointer.to(sourceBuffer));
        status[0] = clSetKernelArg(kernel, 1, Sizeof.cl_mem, Pointer.to(outputBuffer));
        status[0] = clSetKernelArg(kernel, 2, Sizeof.cl_int, Pointer.to(new int[]{width}));
        status[0] = clSetKernelArg(kernel, 3, Sizeof.cl_int, Pointer.to(new int[]{height}));
        status[0] = clSetKernelArg(kernel, 4, Sizeof.cl_int, Pointer.to(new int[]{width / 8}));
        status[0] = clSetKernelArg(kernel, 5, Sizeof.cl_int, Pointer.to(new int[]{height / 8}));
        status[0] = clSetKernelArg(kernel, 6, Sizeof.cl_mem, Pointer.to(fontBuffer));
        status[0] = clSetKernelArg(kernel, 7, Sizeof.cl_int, Pointer.to(new int[]{isColorful}));

        clFinish(commandQueue);
        return SUCCESS;
    }

    /**
     * Uploads a frame, runs the kernel and returns the filtered pixels.
     * The returned array is reused on every call.
     */
    public int[] runCLKernel(int[] input) throws RuntimeException{
        long startTime = System.nanoTime();
        if(shutdown){
            System.out.println("Prevent execution during shutdown");
            return new int[this.size];
        }

        int[] status = new int[1];
        cl_event[] events = new cl_event[]{new cl_event()};
        status[0] = clEnqueueWriteBuffer(commandQueue, sourceBuffer, CL_TRUE, 0, (long) Sizeof.cl_int * this.size, Pointer.to(input), 0, null, events[0]);
        status[0] = clWaitForEvents(1, events);
        clReleaseEvent(events[0]);

        status[0] = clGetKernelWorkGroupInfo(kernel, devices[0], CL_KERNEL_LOCAL_MEM_SIZE, Sizeof.cl_ulong, Pointer.to(usedLocalMemory), null);
        if(usedLocalMemory[0] > totalLocalMemory[0]){
            throw new RuntimeException("Insufficient local memory on device.");
        }

        status[0] = clEnqueueNDRangeKernel(commandQueue, kernel, 2, null, globalThreads, localThreads, 0, null, events[0]);
        status[0] = clWaitForEvents(1, events);
        clReleaseEvent(events[0]);

        status[0] = clEnqueueReadBuffer(commandQueue, outputBuffer, CL_TRUE, 0, (long) Sizeof.cl_int * this.size, Pointer.to(outputArray), 0, null, events[0]);

        status[0] = clWaitForEvents(1, events);
        clReleaseEvent(events[0]);

        clFinish(commandQueue);

        long endTime = System.nanoTime();
        lastFrameTimeMs = (endTime - startTime) / 1_000_000.0;
        return outputArray;
    }

    /** Time of the last runCLKernel call in ms.
     * Counts upload, kernel and readback.
     */
    public double getLastFrameTimeMs(){
        return lastFrameTimeMs;
    }

    /** Releases all OpenCL objects. */
    public int release(){
        System.out.println("Releasing buffers...");

        clFinish(commandQueue);
        shutdown = true;
        clReleaseMemObject(sourceBuffer);
        clReleaseMemObject(outputBuffer);
        clReleaseMemObject(fontBuffer);
        clReleaseKernel(kernel);
        clReleaseProgram(program);
        clReleaseCommandQueue(commandQueue);
        clReleaseContext(context);

        System.out.println("Release finished");
        return SUCCESS;
    }

    /** Reads a kernel source file from the classpath. */
    private String readKernelSource(String name){
        try (InputStream in = OpenCLAsciiFilter.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException("Kernel not found on classpath: " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read kernel " + name, e);
        }
    }

    /** Picks a work-group size that divides the cell grid and fits the device limit. */
    private void findBestWorkGroupSizes(int width, int height, int maxMultiplied){
        int sqrtMax = (int) Math.sqrt(maxMultiplied);
        int bestX = 1, bestY = 1;

        for (int x = sqrtMax; x > 0; x--) {
            if (width % x == 0) {
                int y = Math.min(maxMultiplied / x, height);
                while (y > 0 && height % y != 0) {
                    y--;
                }
                if (y > 0 && x * y <= maxMultiplied) {
                    bestX = x;
                    bestY = y;
                    break;
                }
            }
        }

        groupSizeX = bestX;
        groupSizeY = bestY;

    }
}
