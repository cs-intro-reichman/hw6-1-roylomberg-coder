import java.awt.Color;

/** A library of image processing functions. */
public class Runigram {

    public static void main(String[] args) {
		

        //// Hide / change / add to the testing code below, as needed.

        // Tests the reading and printing of an image:
        Color[][] tinypic = read("tinypic.ppm");
        print(tinypic);

        // Creates an image which will be the result of various
        // image processing operations:
        Color[][] image;

        // Tests the horizontal flipping of an image:
        image = flippedHorizontally(tinypic);
        System.out.println();
        print(image);

        //// Write here whatever code you need in order to test your work.
        //// You can continue using the image array.
    }

    /** Returns a 2D array of Color values, representing the image data
     * stored in the given PPM file. */
    public static Color[][] read(String fileName) {
        In in = new In(fileName);

        // Reads the file header, ignoring the first and the third lines.
        in.readString();           // P3
        int numCols = in.readInt();
        int numRows = in.readInt();
        in.readInt();              // max value (e.g., 255)

        // Creates the image array
        Color[][] image = new Color[numRows][numCols];

        // Reads the RGB values from the file into the image array.
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numCols; j++) {
                int r = in.readInt();
                int g = in.readInt();
                int b = in.readInt();
                image[i][j] = new Color(r, g, b);
            }
        }
        return image;
    }

    // Prints the RGB values of a given color.
    private static void print(Color c) {
        System.out.print("(");
        System.out.printf("%3s,", c.getRed());
        System.out.printf("%3s,", c.getGreen());
        System.out.printf("%3s",  c.getBlue());
        System.out.print(")  ");
    }

    // Prints the pixels of the given image (for debugging).
    private static void print(Color[][] image) {
        int height = image.length;
        int width = image[0].length;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                print(image[i][j]);
            }
            System.out.println();
        }
    }

    /** Returns an image which is the horizontally flipped version of the given image. */
    public static Color[][] flippedHorizontally(Color[][] image) {
        int height = image.length;
        int width = image[0].length;
        Color[][] out = new Color[height][width];

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                out[i][j] = image[i][width - 1 - j];
            }
        }
        return out;
    }

    /** Returns an image which is the vertically flipped version of the given image. */
    public static Color[][] flippedVertically(Color[][] image) {
        int height = image.length;
        int width = image[0].length;
        Color[][] out = new Color[height][width];

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                out[i][j] = image[height - 1 - i][j];
            }
        }
        return out;
    }

    // Computes luminance and returns a grayscale Color (v,v,v).
   private static Color luminance(Color pixel) {
    double lum = 0.299 * pixel.getRed() + 0.587 * pixel.getGreen() + 0.114 * pixel.getBlue();
    int v = clamp((int) lum);   // בלי Math.round
    return new Color(v, v, v);
}
    // Clamps an integer to the valid RGB range [0,255].
    private static int clamp(int v) {
        if (v < 0) return 0;
        if (v > 255) return 255;
        return v;
    }

    /** Returns an image which is the grayscaled version of the given image. (American spelling) */
    public static Color[][] grayScaled(Color[][] image) {
        int height = image.length;
        int width = image[0].length;
        Color[][] out = new Color[height][width];

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                out[i][j] = luminance(image[i][j]);
            }
        }
        return out;
    }

    /** Returns an image which is the greyscaled version of the given image. (HW compatibility) */
    public static Color[][] greyScaled(Color[][] image) {
        return grayScaled(image);
    }

    /**
     * Returns an image which is the scaled version of the given image.
     * The image is scaled (resized) to have the given width and height.
     */
    public static Color[][] scaled(Color[][] image, int width, int height) {
        int srcH = image.length;
        int srcW = image[0].length;
        Color[][] out = new Color[height][width];

        for (int i = 0; i < height; i++) {
            int srcI = (int) ((double) i * srcH / height);
            if (srcI >= srcH) srcI = srcH - 1;

            for (int j = 0; j < width; j++) {
                int srcJ = (int) ((double) j * srcW / width);
                if (srcJ >= srcW) srcJ = srcW - 1;

                out[i][j] = image[srcI][srcJ];
            }
        }
        return out;
    }

    /**
     * Computes and returns a blended color which is a linear combination of the two given colors:
     * v = alpha*v1 + (1-alpha)*v2
     */
    public static Color blend(Color c1, Color c2, double alpha) {
        double beta = 1.0 - alpha;
       	int r = clamp((int) (alpha * c1.getRed() + (1-alpha) * c2.getRed()));
 		int g = clamp((int) (alpha * c1.getGreen() + (1-alpha) * c2.getGreen()));
		int b = clamp((int) (alpha * c1.getBlue() + (1-alpha) * c2.getBlue()));
        return new Color(r, g, b);
    }

    /** Blends two images of the same dimensions. */
    public static Color[][] blend(Color[][] image1, Color[][] image2, double alpha) {
        int height = image1.length;
        int width = image1[0].length;
        Color[][] out = new Color[height][width];

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                out[i][j] = blend(image1[i][j], image2[i][j], alpha);
            }
        }
        return out;
    }

    /**
     * Morphs the source image into the target image, gradually, in n steps.
     * NOTE: Does NOT set the canvas here (Editor should do that).
     */
    public static void morph(Color[][] source, Color[][] target, int n) {
        Color[][] targetScaled = scaled(target, source[0].length, source.length);

        for (int k = 0; k <= n; k++) {
            // לפי התרגיל: alpha = (n - k) / n
            double alpha = (n == 0) ? 1.0 : (double) (n - k) / n;

            Color[][] frame = blend(source, targetScaled, alpha);
            display(frame);
            StdDraw.pause(500);
        }
    }

    /** Creates a canvas for the given image. */
    public static void setCanvas(Color[][] image) {
        StdDraw.setTitle("Runigram 2023");
        int height = image.length;
        int width = image[0].length;

        // width first, then height
        StdDraw.setCanvasSize(width, height);
        StdDraw.setXscale(0, width);
        StdDraw.setYscale(0, height);

        StdDraw.enableDoubleBuffering();
    }

    /** Displays the given image on the current canvas. */
    public static void display(Color[][] image) {
        int height = image.length;
        int width = image[0].length;

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                StdDraw.setPenColor(image[i][j].getRed(),
                                    image[i][j].getGreen(),
                                    image[i][j].getBlue());
                StdDraw.filledSquare(j + 0.5, height - i - 0.5, 0.5);
            }
        }
        StdDraw.show();
    }
}