#define CELL 8
#define FONT_LEVELS 10

__kernel void asciiFilter(
    __global const int *src,      // src ARGB pixels | srcWidth * srcHeight
    __global int *dst,            // dst ARGB pixels | srcWidth * srcHeight
    const int srcWidth,
    const int srcHeight,
    const int dstWidth,           // horizontal srcWidth / CELL
    const int dstHeight,          // vertical srcHeight / CELL
    __global const char *font,    // font glyphs | one bit per pixel
    const int isColorful
) {
    const int cx = get_global_id(0);
    const int cy = get_global_id(1);

    if (cx >= dstWidth || cy >= dstHeight) return;

    const int x0 = cx * CELL;
    const int y0 = cy * CELL;

    // box filter | sum channels
    int sumR = 0, sumG = 0, sumB = 0, count = 0;
    for (int dy = 0; dy < CELL; dy++) {
        const int y = y0 + dy;
        if (y >= srcHeight) break;
        for (int dx = 0; dx < CELL; dx++) {
            const int x = x0 + dx;
            if (x >= srcWidth) break;
            const int pixel = src[y * srcWidth + x];
            sumR += (pixel >> 16) & 0xFF;
            sumG += (pixel >> 8) & 0xFF;
            sumB += pixel & 0xFF;
            count++;
        }
    }

    const int r = sumR / count;
    const int g = sumG / count;
    const int b = sumB / count;
    const int cellColor = 0xFF000000 | (r << 16) | (g << 8) | b;

    // luminance
    const float luminance = 0.299f * r + 0.587f * g + 0.114f * b;

    // map 0..255 onto glyph levels (0..FONT_LEVELS-1)
    const int level = min((int)(luminance * FONT_LEVELS / 256.0f), FONT_LEVELS - 1);
    const int fontIdx = level * 8;

    // draw glyph
    const int onColor = (isColorful == 1) ? cellColor : (int)0xFFFFFFFF;
    const int offColor = (int)0xFF000000;

    for (int dy = 0; dy < CELL; dy++) {
        const int y = y0 + dy;
        if (y >= srcHeight) break;
        const char fontRow = font[fontIdx + dy];
        for (int dx = 0; dx < CELL; dx++) {
            const int x = x0 + dx;
            if (x >= srcWidth) break;
            dst[y * srcWidth + x] = (fontRow & (0x80 >> dx)) ? onColor : offColor;
        }
    }
}
