import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
// javadoc -private -d javadoc ShapePaint.java

/**
 * A simple graphical shape editor.
 * Allows creating and editing shapes.
 * <p>Supported shapes: circle, rectangle, polygon.</p>
 */
public class ShapePaint extends JFrame {

    /**
     * Program entry point.
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        new ShapePaint().setVisible(true);
    }

    /** Label indicating whether a shape is currently active. */
    private final JLabel activeShapeLabel = new JLabel("NO ACTIVE SHAPE");

    /**
     * Updates the active shape status label.
     * @param active true if a shape is currently active, false otherwise
     */
    public void setActiveShapeLabel(boolean active) {
        if (active) {
            activeShapeLabel.setText("ACTIVE SHAPE");
            activeShapeLabel.setForeground(Color.RED);
        } else {
            activeShapeLabel.setText("NO ACTIVE SHAPE");
            activeShapeLabel.setForeground(Color.BLACK);
        }
    }

    /** Label showing the current layer position of the active shape. */
    private final JLabel layerLabel = new JLabel("|   layer: none");

    /**
     * Updates the layer label for the active shape.
     * @param position current layer index of the active shape
     * @param total    total number of shapes
     */
    public void setLayerLabel(int position, int total) {
        if (total == 0) {
            layerLabel.setText("|   layer: none");
        } else {
            layerLabel.setText("|   layer: " + position + "/" + total);
        }
    }

    /** Label displaying the current drawing mode. */
    private final JLabel modeLabel = new JLabel("|   mode: circle");

    /**
     * Updates the mode label text.
     * @param mode name of the current drawing mode
     */
    public void setModeLabel(String mode) {
        modeLabel.setText("|   mode: " + mode);
    }

    /** The main drawing panel. */
    private final DrawingPanel drawingPanel = new DrawingPanel();

    /**
     * Constructor for the main editor window.
     */
    public ShapePaint() {
        setTitle("Shape Paint");
        setSize(1200, 900);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(drawingPanel);
        buildMenu();
    }

    /**
     * Builds the top menu bar.
     */
    private void buildMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu shapesMenu = new JMenu("Shapes");
        JMenuItem circle = new JMenuItem("Circle");
        JMenuItem rectangle = new JMenuItem("Rectangle");
        JMenuItem polygon = new JMenuItem("Polygon");

        circle.addActionListener(e -> drawingPanel.setMode("circle"));
        rectangle.addActionListener(e -> drawingPanel.setMode("rectangle"));
        polygon.addActionListener(e -> drawingPanel.setMode("polygon"));

        shapesMenu.add(circle);
        shapesMenu.add(rectangle);
        shapesMenu.add(polygon);

        JMenu fileMenu = new JMenu("File");
        JMenuItem save = new JMenuItem("Save");
        JMenuItem load = new JMenuItem("Load");

        save.addActionListener(e -> drawingPanel.saveShapes());
        load.addActionListener(e -> drawingPanel.loadShapes());

        fileMenu.add(save);
        fileMenu.add(load);

        JButton infoButton = new JButton("Info");
        infoButton.setFocusable(false);
        infoButton.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Simple graphical shape editor\n" +
                "Drag the mouse to define the size of a shape\n" +
                "For a circle, drag from one side to set the diameter\n" +
                "Scroll wheel — scale the active shape\n" +
                "Arrow keys — rotate (left/right) or change layer (up/down)\n" +
                "Right-click — change color of the active shape\n" +
                "Left-click — select/activate a shape\n" +
                "Delete — remove the active shape\n" +
                "Click outside all shapes — deselect\n" +
                "To finish a polygon, click within 10px of the starting point",
                "Info", JOptionPane.INFORMATION_MESSAGE));

        menuBar.add(shapesMenu);
        menuBar.add(fileMenu);
        menuBar.add(Box.createHorizontalStrut(5));
        menuBar.add(infoButton);
        menuBar.add(Box.createHorizontalStrut(10));
        menuBar.add(activeShapeLabel);
        menuBar.add(Box.createHorizontalStrut(10));
        menuBar.add(layerLabel);
        menuBar.add(Box.createHorizontalStrut(10));
        menuBar.add(modeLabel);

        setJMenuBar(menuBar);
    }

    // -------------------------------------------------------------------------
    // Shape classes
    // -------------------------------------------------------------------------

    /**
     * Abstract base class for all shapes.
     */
    abstract class Shape implements Serializable {
        Color color = Color.RED;
        double rotation = 0.0;

        /** Draws this shape using the provided Graphics2D context. */
        abstract void draw(Graphics2D g);

        /**
         * Returns true if this shape contains the given point.
         * @param p point to test
         */
        abstract boolean contains(Point p);

        /**
         * Moves this shape by (dx, dy).
         * @param dx horizontal offset
         * @param dy vertical offset
         */
        abstract void move(int dx, int dy);

        /**
         * Scales this shape by factor f.
         * @param f scaling factor
         */
        abstract void scale(double f);

        /**
         * Rotates this shape by the given angle.
         * @param angle angle in radians
         */
        abstract void rotate(double angle);
    }

    /**
     * A filled circle.
     */
    class Circle extends Shape {
        int x, y, r;

        /**
         * Creates a new circle.
         * @param x center X
         * @param y center Y
         * @param r radius
         */
        Circle(int x, int y, int r) {
            this.x = x;
            this.y = y;
            this.r = r;
        }

        @Override
        void draw(Graphics2D g) {
            g.setColor(color);
            AffineTransform saved = g.getTransform();
            g.rotate(rotation, x, y);
            g.fillOval(x - r, y - r, 2 * r, 2 * r);
            g.setTransform(saved);
        }

        @Override
        boolean contains(Point p) {
            return new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r).contains(p);
        }

        @Override
        void move(int dx, int dy) { x += dx; y += dy; }
        @Override
        void scale(double f) { r = (int) (r * f); }
        @Override
        void rotate(double a) { rotation += a; }
    }

    /**
     * A filled rectangle.
     */
    class Rectangle extends Shape {
        int x, y, w, h;

        /**
         * Creates a new rectangle.
         * @param x top-left corner X
         * @param y top-left corner Y
         * @param w width
         * @param h height
         */
        Rectangle(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }

        @Override
        void draw(Graphics2D g) {
            g.setColor(color);
            AffineTransform saved = g.getTransform();
            g.rotate(rotation, x + w / 2, y + h / 2);
            g.fillRect(x, y, w, h);
            g.setTransform(saved);
        }

        @Override
        boolean contains(Point p) {
            // Reverse-rotate the point into the rectangle's local coordinate space
            AffineTransform inverseRotation = new AffineTransform();
            inverseRotation.rotate(-rotation, x + w / 2, y + h / 2);
            Point2D localPoint = inverseRotation.transform(p, null);
            return new java.awt.Rectangle(x, y, w, h).contains(localPoint);
        }

        @Override
        void move(int dx, int dy) { x += dx; y += dy; }
        @Override
        void scale(double f) { w *= f; h *= f; }
        @Override
        void rotate(double a) { rotation += a; }
    }

    /**
     * A filled polygon defined by an arbitrary list of vertices.
     */
    class Polygon extends Shape {
        int[] xs, ys;
        int n;

        /**
         * Creates a polygon from the given list of points.
         * @param points list of vertices
         */
        Polygon(List<Point> points) {
            n = points.size();
            xs = new int[n];
            ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = points.get(i).x;
                ys[i] = points.get(i).y;
            }
        }

        @Override
        void draw(Graphics2D g) {
            g.setColor(color);
            AffineTransform saved = g.getTransform();
            java.awt.Rectangle bounds = new java.awt.Polygon(xs, ys, n).getBounds();
            g.rotate(rotation, bounds.getCenterX(), bounds.getCenterY());
            g.fillPolygon(xs, ys, n);
            g.setTransform(saved);
        }

        @Override
        boolean contains(Point p) {
            java.awt.Rectangle bounds = new java.awt.Polygon(xs, ys, n).getBounds();
            // Reverse-rotate the point into the polygon's local coordinate space
            AffineTransform inverseRotation = new AffineTransform();
            inverseRotation.rotate(-rotation, bounds.getCenterX(), bounds.getCenterY());
            Point2D localPoint = inverseRotation.transform(p, null);
            return new java.awt.Polygon(xs, ys, n).contains(localPoint);
        }

        @Override
        void move(int dx, int dy) {
            for (int i = 0; i < n; i++) {
                xs[i] += dx;
                ys[i] += dy;
            }
        }

        @Override
        void scale(double f) {
            // Scale vertices relative to the bounding-box center
            java.awt.Rectangle bounds = new java.awt.Polygon(xs, ys, n).getBounds();
            int cx = bounds.x + bounds.width / 2;
            int cy = bounds.y + bounds.height / 2;
            for (int i = 0; i < n; i++) {
                xs[i] = (int) (cx + (xs[i] - cx) * f);
                ys[i] = (int) (cy + (ys[i] - cy) * f);
            }
        }

        @Override
        void rotate(double a) { rotation += a; }
    }

    // -------------------------------------------------------------------------
    // Drawing panel
    // -------------------------------------------------------------------------

    /**
     * Panel responsible for rendering shapes and handling all user interactions.
     */
    class DrawingPanel extends JPanel {
        List<Shape> shapes = new ArrayList<>();
        Shape activeShape = null;
        String currentMode = "circle";
        Point dragStart;
        List<Point> polygonVertices = new ArrayList<>();

        /**
         * Constructs the drawing panel and registers all input listeners.
         */
        DrawingPanel() {
            setBackground(Color.WHITE);

            addMouseListener(new MouseAdapter() {
                /**
                 * Handles mouse-press events: starts shape creation or polygon vertex placement.
                 */
                @Override
                public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();

                    if (SwingUtilities.isRightMouseButton(e)) {
                        if (activeShape != null) showColorPopup(e);
                        return;
                    }

                    // Block new shape creation while a shape is selected
                    if (activeShape != null) return;

                    dragStart = e.getPoint();

                    if (currentMode.equals("polygon")) {
                        polygonVertices.add(dragStart);
                        // Close the polygon when clicking within 10 px of the first vertex
                        if (polygonVertices.size() >= 3 &&
                                dragStart.distance(polygonVertices.get(0)) < 10) {
                            polygonVertices.set(polygonVertices.size() - 1, polygonVertices.get(0));
                            shapes.add(new Polygon(polygonVertices));
                            polygonVertices.clear();
                        }
                        repaint();
                    }
                }

                /**
                 * Handles mouse-release events: finalises circle and rectangle creation.
                 */
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (activeShape != null || currentMode.equals("polygon")) return;

                    Point end = e.getPoint();

                    if (currentMode.equals("circle")) {
                        int r = (int) dragStart.distance(end) / 2;
                        if (r > 5) {
                            shapes.add(new Circle(
                                    (dragStart.x + end.x) / 2,
                                    (dragStart.y + end.y) / 2,
                                    r));
                        }
                    } else if (currentMode.equals("rectangle")) {
                        int x = Math.min(dragStart.x, end.x);
                        int y = Math.min(dragStart.y, end.y);
                        int w = Math.abs(end.x - dragStart.x);
                        int h = Math.abs(end.y - dragStart.y);
                        if (w > 5 && h > 5) {
                            shapes.add(new Rectangle(x, y, w, h));
                        }
                    }
                    repaint();
                }

                /**
                 * Handles click events: selects the topmost shape under the cursor,
                 * or deselects if clicking on empty space.
                 */
                @Override
                public void mouseClicked(MouseEvent e) {
                    // Iterate from the top layer downward
                    for (int i = shapes.size() - 1; i >= 0; i--) {
                        Shape s = shapes.get(i);
                        if (s.contains(e.getPoint())) {
                            activeShape = s;
                            polygonVertices.clear();
                            repaint();
                            return;
                        }
                    }
                    activeShape = null;
                    repaint();
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                /** Drags the active shape when the mouse is moved with a button held. */
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (activeShape != null) {
                        int dx = e.getX() - dragStart.x;
                        int dy = e.getY() - dragStart.y;
                        activeShape.move(dx, dy);
                        dragStart = e.getPoint();
                        repaint();
                    }
                }
            });

            addMouseWheelListener(e -> {
                if (activeShape != null) {
                    double factor = e.getWheelRotation() < 0 ? 1.1 : 0.9;
                    activeShape.scale(factor);
                    repaint();
                }
            });

            addKeyListener(new KeyAdapter() {
                /**
                 * Handles keyboard input:
                 * Left/Right arrows rotate the active shape;
                 * Up/Down arrows change its layer order;
                 * Delete removes it.
                 */
                @Override
                public void keyPressed(KeyEvent e) {
                    if (activeShape != null) {
                        switch (e.getKeyCode()) {
                            case KeyEvent.VK_LEFT  -> activeShape.rotate(-0.1);
                            case KeyEvent.VK_RIGHT -> activeShape.rotate(0.1);
                            case KeyEvent.VK_DELETE -> {
                                shapes.remove(activeShape);
                                activeShape = null;
                            }
                            case KeyEvent.VK_DOWN -> {
                                int idx = shapes.indexOf(activeShape);
                                if (idx > 0) Collections.swap(shapes, idx, idx - 1);
                            }
                            case KeyEvent.VK_UP -> {
                                int idx = shapes.indexOf(activeShape);
                                if (idx < shapes.size() - 1) Collections.swap(shapes, idx, idx + 1);
                            }
                            default -> {}
                        }
                        repaint();
                    }
                }
            });

            setFocusable(true);
        }

        /**
         * Displays a right-click popup menu for changing the active shape's color.
         * @param e the triggering mouse event
         */
        private void showColorPopup(MouseEvent e) {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem changeColor = new JMenuItem("Change color");
            changeColor.addActionListener(ee -> {
                Color c = JColorChooser.showDialog(this, "Choose color", activeShape.color);
                if (c != null) {
                    activeShape.color = c;
                    repaint();
                }
            });
            menu.add(changeColor);
            menu.show(this, e.getX(), e.getY());
        }

        /**
         * Sets the current drawing mode and clears any in-progress polygon.
         * @param mode one of "circle", "rectangle", or "polygon"
         */
        void setMode(String mode) {
            currentMode = mode;
            setModeLabel(mode);
            polygonVertices.clear();
            repaint();
        }

        /**
         * Paints all shapes and the polygon guide lines onto the panel.
         * Also keeps the menu-bar status labels in sync.
         * @param g the graphics context provided by Swing
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            for (Shape s : shapes) s.draw(g2);

            // Draw polygon guide lines while the user is placing vertices
            if (currentMode.equals("polygon") && !polygonVertices.isEmpty()) {
                g2.setColor(Color.BLACK);
                Point first = polygonVertices.get(0);
                g2.fillOval(first.x - 3, first.y - 3, 6, 6); // mark the starting vertex
                for (int i = 0; i < polygonVertices.size() - 1; i++) {
                    Point p1 = polygonVertices.get(i);
                    Point p2 = polygonVertices.get(i + 1);
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }

            // Sync status-bar labels
            if (activeShape != null) {
                setActiveShapeLabel(true);
                setLayerLabel(shapes.indexOf(activeShape) + 1, shapes.size());
            } else {
                setActiveShapeLabel(false);
                setLayerLabel(0, 0);
            }
        }

        /**
         * Serialises all shapes to {@code save.dat}.
         */
        void saveShapes() {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("save.dat"))) {
                out.writeObject(shapes);
                JOptionPane.showMessageDialog(null, "Shapes saved to save.dat", "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to save save.dat", "Save error", JOptionPane.ERROR_MESSAGE);
            }
        }

        /**
         * Deserialises shapes from {@code save.dat}.
         */
        @SuppressWarnings("unchecked")
        void loadShapes() {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("save.dat"))) {
                shapes = (List<Shape>) in.readObject();
                activeShape = null;
                repaint();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to load save.dat", "Load error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}