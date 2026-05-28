# ShapePaint

A lightweight Java Swing application for drawing, editing, and saving geometric shapes.

## Features

- Draw **circles**, **rectangles**, and arbitrary **polygons**
- Move shapes by dragging
- Scale shapes with the scroll wheel
- Rotate shapes with the arrow keys
- Change a shape's color via right-click
- Reorder shapes (change layer) with the arrow keys
- Save and load your work to/from a binary file (`save.dat`)

## Requirements

| Requirement | Version |
|---|---|
| Java (JDK/JRE) | 17 or newer |

No external libraries are needed — the project uses only the Java standard library (`javax.swing`, `java.awt`).

## Building & Running

### Compile

```bash
javac ShapePaint.java
```

### Run

```bash
java ShapePaint
```

### Generate Javadoc

```bash
javadoc -private -d javadoc ShapePaint.java
```

The HTML documentation will be written to the `javadoc/` folder.

## Controls

| Action | Input |
|---|---|
| Draw a circle | Drag the mouse (no shape selected) in **Circle** mode |
| Draw a rectangle | Drag the mouse (no shape selected) in **Rectangle** mode |
| Add a polygon vertex | Left-click in **Polygon** mode |
| Finish a polygon | Click within **10 px** of the first vertex |
| Select / activate a shape | Left-click on it |
| Deselect | Left-click on empty canvas |
| Move a shape | Drag while the shape is selected |
| Scale a shape | Scroll wheel (up = enlarge, down = shrink) |
| Rotate a shape | ← / → arrow keys (±0.1 rad per press) |
| Change layer order | ↑ / ↓ arrow keys |
| Change color | Right-click → *Change color* |
| Delete a shape | Delete key |

## File Persistence

- **Save** — *File → Save* — serialises all shapes to `save.dat` in the working directory.
- **Load** — *File → Load* — deserialises shapes from `save.dat`.

> **Note:** `save.dat` is a Java serialisation file. It is not human-readable and is tied to the class structure of `ShapePaint`. If you rename or restructure the inner shape classes, existing save files will become incompatible.

## Project Structure

All code lives in a single file, `ShapePaint.java`, organised into the following inner classes:

```
ShapePaint          – JFrame, menu bar, status labels
├── Shape           – abstract base class (Serializable)
│   ├── Circle
│   ├── Rectangle
│   └── Polygon
└── DrawingPanel    – JPanel handling all rendering and input
```

## Application Preview

<img width="1150" height="621" alt="Screenshot From 2026-05-28 09-31-18" src="https://github.com/user-attachments/assets/5d61a32d-967d-4503-9e32-0b6cfc24fe8b" />

<img width="1150" height="621" alt="Screenshot From 2026-05-28 09-32-56" src="https://github.com/user-attachments/assets/7b0ac787-17e0-40a4-b193-f56438a5d104" />
