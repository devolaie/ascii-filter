float4 cubicPolynomial(float4 v0, float4 v1, float4 v2, float4 v3, float t) {
    float4 a0 = v3 - v2 - v0 + v1;
    float4 a1 = v0 - v1 - a0;
    float4 a2 = v2 - v0;
    float4 a3 = v1;

    return a0 * t * t * t + a1 * t * t + a2 * t + a3;
}

float4 bicubicInterpolate(float4 neighborhood[4][4], float x, float y) {
    float4 xValues[4];

    // x
    for (int i = 0; i < 4; i++) {
        xValues[i] = cubicPolynomial(
            neighborhood[i][0],
            neighborhood[i][1],
            neighborhood[i][2],
            neighborhood[i][3],
            x
        );
    }

    // y
    float4 result = cubicPolynomial(
        xValues[0],
        xValues[1],
        xValues[2],
        xValues[3],
        y
    );

    return result;
}

__kernel void gpuKernel(
    __global const int *src,
    __global int *dst,
    const int srcWidth,
    const int srcHeight,
    const int dstWidth,
    const int dstHeight,
    __global const char *font,
    const int isColorful
) {
    int x = get_global_id(0);
    int y = get_global_id(1);

    if (x >= dstWidth || y >= dstHeight) return;

    float xScale = (float)srcWidth / dstWidth;
    float yScale = (float)srcHeight / dstHeight;

    float ox = x * xScale;
    float oy = y * yScale;

    int xBase = (int)floor(ox) - 1;
    int yBase = (int)floor(oy) - 1;

    float4 neighborhood[4][4];

    for (int i = 0; i < 4; i++) {
        for (int j = 0; j < 4; j++) {
            int xi = xBase + i;
            int yj = yBase + j;

            xi = max(0, min(srcWidth - 1, xi));
            yj = max(0, min(srcHeight - 1, yj));

            int pixel = src[xi + yj * srcWidth];
            neighborhood[i][j] = (float4)(
                (pixel >> 16) & 0xFF, // R
                (pixel >> 8) & 0xFF,  // G
                pixel & 0xFF,         // B
                (pixel >> 24) & 0xFF // A
            );
        }
    }

    float tx = ox - floor(ox);
    float ty = oy - floor(oy);

    float4 interpolatedValue = bicubicInterpolate(neighborhood, tx, ty);

    interpolatedValue = clamp(interpolatedValue, 0.0f, 255.0f);

    int result = ((int)interpolatedValue.w << 24) | // A
                 ((int)interpolatedValue.x << 16) | // R
                 ((int)interpolatedValue.y << 8)  | // G
                 (int)interpolatedValue.z;          // B

    float luminance = 0.299f * interpolatedValue.x + 0.587 * interpolatedValue.y + 0.114f * interpolatedValue.z;

    int lumi = (int)(luminance / 255.0f * 9.0f);
    lumi = max(0, min(9, lumi));

    int fontIdx = lumi * 8;
    for(int dy = 0; dy <= 7; dy++){
        char fontRow = font[fontIdx + dy];
        for(int dx = 0; dx <= 7; dx++){
            int dstX = x * 8 + dx;
            int dstY = y * 8 + dy;
            int dstIdx = (y * 8 + dy) * srcWidth + (x * 8 + dx);

            if(fontRow & (0x80 >> dx)){
                if(isColorful == 1){
                    dst[dstIdx] = result;
                } else{
                    dst[dstIdx] = 0xFFFFFFFF;
                }
            } else{
                dst[dstIdx] = 0x00000000;
            }
        }
    }
}