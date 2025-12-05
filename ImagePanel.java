import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class ImagePanel extends JPanel {
    private BufferedImage image;
    private boolean blur;

    public ImagePanel(String path, boolean blur) {
        this.blur = blur;

        try {
            this.image = ImageIO.read(new URL(path));
            if (blur) {
                this.image = applyBlur(this.image);
            }
        } catch (IOException e) {
            // Create a default background if image loading fails
            this.image = new BufferedImage(1200, 700, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = this.image.createGraphics();
            g2.setPaint(new Color(100, 149, 237));
            g2.fillRect(0, 0, 1200, 700);
            g2.dispose();
        }
    }

    private BufferedImage applyBlur(BufferedImage source) {
        if (source == null) {
            return null;
        }

        int width = source.getWidth();
        int height = source.getHeight();
        BufferedImage destination = new BufferedImage(width, height, source.getType());
        int radius = 3;
        int size = radius * 2 + 1;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = 0, g = 0, b = 0;
                int count = 0;

                for (int j = -radius; j <= radius; j++) {
                    for (int i = -radius; i <= radius; i++) {
                        int newX = x + i;
                        int newY = y + j;
                        if (newX >= 0 && newX < width && newY >= 0 && newY < height) {
                            Color color = new Color(source.getRGB(newX, newY));
                            r += color.getRed();
                            g += color.getGreen();
                            b += color.getBlue();
                            count++;
                        }
                    }
                }

                if (count > 0) {
                    int avgR = r / count;
                    int avgG = g / count;
                    int avgB = b / count;
                    destination.setRGB(x, y, new Color(avgR, avgG, avgB).getRGB());
                }
            }
        }

        return destination;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (this.image != null) {
            g.drawImage(this.image, 0, 0, this.getWidth(), this.getHeight(), null);
        }
    }
}