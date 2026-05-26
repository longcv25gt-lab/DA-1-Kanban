package com.kanban.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class IconProvider {

    public static Icon getDashboardIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                // Draw 3 columns bar chart
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f));
                
                // Column 1 (Left)
                g2.fill(new RoundRectangle2D.Double(w * 0.15, h * 0.5, w * 0.18, h * 0.35, 3, 3));
                // Column 2 (Center)
                g2.fill(new RoundRectangle2D.Double(w * 0.40, h * 0.25, w * 0.18, h * 0.60, 3, 3));
                // Column 3 (Right)
                g2.fill(new RoundRectangle2D.Double(w * 0.65, h * 0.4, w * 0.18, h * 0.45, 3, 3));
            }
        };
    }

    public static Icon getKanbanIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                // Draw 3 Kanban Columns
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                double colW = w * 0.22;
                double colH = h * 0.75;
                double y = h * 0.125;
                
                // Col 1
                g2.draw(new RoundRectangle2D.Double(w * 0.10, y, colW, colH, 4, 4));
                g2.fillRect((int)(w * 0.14), (int)(y + h * 0.15), (int)(colW - w*0.08), (int)(h * 0.15));
                g2.fillRect((int)(w * 0.14), (int)(y + h * 0.40), (int)(colW - w*0.08), (int)(h * 0.15));

                // Col 2
                g2.draw(new RoundRectangle2D.Double(w * 0.39, y, colW, colH, 4, 4));
                g2.fillRect((int)(w * 0.43), (int)(y + h * 0.25), (int)(colW - w*0.08), (int)(h * 0.15));

                // Col 3
                g2.draw(new RoundRectangle2D.Double(w * 0.68, y, colW, colH, 4, 4));
                g2.fillRect((int)(w * 0.72), (int)(y + h * 0.15), (int)(colW - w*0.08), (int)(h * 0.15));
                g2.fillRect((int)(w * 0.72), (int)(y + h * 0.45), (int)(colW - w*0.08), (int)(h * 0.15));
            }
        };
    }

    public static Icon getCalendarIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Calendar Body
                g2.draw(new RoundRectangle2D.Double(w * 0.15, h * 0.20, w * 0.70, h * 0.65, 5, 5));
                
                // Top header line inside body
                g2.draw(new Line2D.Double(w * 0.15, h * 0.40, w * 0.85, h * 0.40));
                
                // Top Hooks (two tiny lines representing ring binders)
                g2.draw(new Line2D.Double(w * 0.32, h * 0.10, w * 0.32, h * 0.25));
                g2.draw(new Line2D.Double(w * 0.68, h * 0.10, w * 0.68, h * 0.25));
                
                // Grid dots
                g2.fillOval((int)(w * 0.30), (int)(h * 0.52), 3, 3);
                g2.fillOval((int)(w * 0.50), (int)(h * 0.52), 3, 3);
                g2.fillOval((int)(w * 0.70), (int)(h * 0.52), 3, 3);
                g2.fillOval((int)(w * 0.30), (int)(h * 0.70), 3, 3);
                g2.fillOval((int)(w * 0.50), (int)(h * 0.70), 3, 3);
                g2.fillOval((int)(w * 0.70), (int)(h * 0.70), 3, 3);
            }
        };
    }

    public static Icon getSearchIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Magnifying glass lens circle
                double r = w * 0.28;
                double cx = w * 0.42;
                double cy = h * 0.42;
                g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
                
                // Magnifying glass handle
                g2.draw(new Line2D.Double(w * 0.62, h * 0.62, w * 0.85, h * 0.85));
            }
        };
    }

    public static Icon getSettingsIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Gear wheel concentric circles
                double outerR = w * 0.32;
                double innerR = w * 0.12;
                double cx = w * 0.5;
                double cy = h * 0.5;
                
                g2.draw(new Ellipse2D.Double(cx - outerR, cy - outerR, outerR * 2, outerR * 2));
                g2.draw(new Ellipse2D.Double(cx - innerR, cy - innerR, innerR * 2, innerR * 2));
                
                // Gear teeth (8 teeth)
                for (int i = 0; i < 8; i++) {
                    double angle = Math.toRadians(i * 45);
                    double x1 = cx + outerR * Math.cos(angle);
                    double y1 = cy + outerR * Math.sin(angle);
                    double x2 = cx + (outerR + w * 0.08) * Math.cos(angle);
                    double y2 = cy + (outerR + w * 0.08) * Math.sin(angle);
                    g2.draw(new Line2D.Double(x1, y1, x2, y2));
                }
            }
        };
    }

    public static Icon getEditIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Tilted Pencil Body
                Path2D path = new Path2D.Double();
                path.moveTo(w * 0.20, h * 0.70);
                path.lineTo(w * 0.20, h * 0.80);
                path.lineTo(w * 0.30, h * 0.80);
                path.lineTo(w * 0.80, h * 0.30);
                path.lineTo(w * 0.70, h * 0.20);
                path.closePath();
                g2.draw(path);
                
                // Eraser line
                g2.draw(new Line2D.Double(w * 0.65, h * 0.25, w * 0.75, h * 0.35));
                // Pencil tip
                g2.fill(new Polygon(
                        new int[]{(int)(w * 0.20), (int)(w * 0.20), (int)(w * 0.30)},
                        new int[]{(int)(h * 0.70), (int)(h * 0.80), (int)(h * 0.80)},
                        3
                ));
            }
        };
    }

    public static Icon getDeleteIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Trash can lid & handle
                g2.draw(new Line2D.Double(w * 0.15, h * 0.25, w * 0.85, h * 0.25));
                g2.draw(new RoundRectangle2D.Double(w * 0.38, h * 0.15, w * 0.24, h * 0.10, 2, 2));
                
                // Bucket
                g2.draw(new RoundRectangle2D.Double(w * 0.24, h * 0.28, w * 0.52, h * 0.58, 3, 3));
                
                // Vertical lines inside bucket
                g2.draw(new Line2D.Double(w * 0.38, h * 0.38, w * 0.38, h * 0.75));
                g2.draw(new Line2D.Double(w * 0.50, h * 0.38, w * 0.50, h * 0.75));
                g2.draw(new Line2D.Double(w * 0.62, h * 0.38, w * 0.62, h * 0.75));
            }
        };
    }

    public static Icon getPlusIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // Vertical
                g2.draw(new Line2D.Double(w * 0.5, h * 0.20, w * 0.5, h * 0.80));
                // Horizontal
                g2.draw(new Line2D.Double(w * 0.20, h * 0.5, w * 0.80, h * 0.5));
            }
        };
    }

    public static Icon getMoreIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                // Three vertical dots ⋮
                int dotSize = (int)Math.max(3, w * 0.16);
                g2.fillOval((int)(w * 0.5 - dotSize/2.0), (int)(h * 0.25 - dotSize/2.0), dotSize, dotSize);
                g2.fillOval((int)(w * 0.5 - dotSize/2.0), (int)(h * 0.5 - dotSize/2.0), dotSize, dotSize);
                g2.fillOval((int)(w * 0.5 - dotSize/2.0), (int)(h * 0.75 - dotSize/2.0), dotSize, dotSize);
            }
        };
    }

    public static Icon getClockIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Clock boundary circle
                double r = w * 0.36;
                double cx = w * 0.5;
                double cy = h * 0.5;
                g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
                
                // Center point
                g2.fillOval((int)(cx - 2), (int)(cy - 2), 4, 4);
                
                // Hands pointing to 3:00 (horizontal and vertical)
                g2.draw(new Line2D.Double(cx, cy, cx, cy - r * 0.65)); // Minute hand
                g2.draw(new Line2D.Double(cx, cy, cx + r * 0.50, cy)); // Hour hand
            }
        };
    }

    public static Icon getTasksIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new RoundRectangle2D.Double(w * 0.20, h * 0.15, w * 0.60, h * 0.70, 4, 4));
                g2.draw(new Line2D.Double(w * 0.35, h * 0.35, w * 0.65, h * 0.35));
                g2.draw(new Line2D.Double(w * 0.35, h * 0.50, w * 0.65, h * 0.50));
                g2.draw(new Line2D.Double(w * 0.35, h * 0.65, w * 0.55, h * 0.65));
            }
        };
    }

    public static Icon getCheckIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // A clean checkmark
                g2.draw(new Line2D.Double(w * 0.28, h * 0.52, w * 0.45, h * 0.68));
                g2.draw(new Line2D.Double(w * 0.45, h * 0.68, w * 0.72, h * 0.32));
            }
        };
    }

    public static Icon getProgressIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Top & Bottom plates of the hourglass
                g2.draw(new Line2D.Double(w * 0.25, h * 0.18, w * 0.75, h * 0.18));
                g2.draw(new Line2D.Double(w * 0.25, h * 0.82, w * 0.75, h * 0.82));
                
                // Outer glass bulb shape
                Path2D bulb = new Path2D.Double();
                bulb.moveTo(w * 0.28, h * 0.20);
                bulb.curveTo(w * 0.28, h * 0.38, w * 0.44, h * 0.50, w * 0.44, h * 0.50);
                bulb.curveTo(w * 0.44, h * 0.50, w * 0.28, h * 0.62, w * 0.28, h * 0.80);
                bulb.lineTo(w * 0.72, h * 0.80);
                bulb.curveTo(w * 0.72, h * 0.62, w * 0.56, h * 0.50, w * 0.56, h * 0.50);
                bulb.curveTo(w * 0.56, h * 0.50, w * 0.72, h * 0.38, w * 0.72, h * 0.20);
                bulb.closePath();
                g2.draw(bulb);
                
                // Sand in the top bulb (dripping down)
                Path2D topSand = new Path2D.Double();
                topSand.moveTo(w * 0.33, h * 0.24);
                topSand.lineTo(w * 0.67, h * 0.24);
                topSand.curveTo(w * 0.60, h * 0.35, w * 0.50, h * 0.45, w * 0.50, h * 0.45);
                topSand.curveTo(w * 0.50, h * 0.45, w * 0.40, h * 0.35, w * 0.33, h * 0.24);
                topSand.closePath();
                g2.fill(topSand);
                
                // Sand in the bottom bulb (accumulated)
                Path2D bottomSand = new Path2D.Double();
                bottomSand.moveTo(w * 0.50, h * 0.58);
                bottomSand.curveTo(w * 0.50, h * 0.58, w * 0.64, h * 0.68, w * 0.68, h * 0.76);
                bottomSand.lineTo(w * 0.32, h * 0.76);
                bottomSand.curveTo(w * 0.36, h * 0.68, w * 0.50, h * 0.58, w * 0.50, h * 0.58);
                bottomSand.closePath();
                g2.fill(bottomSand);
                
                // Dripping sand line in the middle
                g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{3.0f, 3.0f}, 0));
                g2.draw(new Line2D.Double(w * 0.50, h * 0.45, w * 0.50, h * 0.68));
            }
        };
    }

    public static Icon getWarningIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D tri = new Path2D.Double();
                tri.moveTo(w * 0.50, h * 0.15);
                tri.lineTo(w * 0.88, h * 0.82);
                tri.lineTo(w * 0.12, h * 0.82);
                tri.closePath();
                g2.draw(tri);
                g2.draw(new Line2D.Double(w * 0.50, h * 0.40, w * 0.50, h * 0.60));
                g2.fillOval((int)(w * 0.50 - 1.5), (int)(h * 0.70 - 1.5), 3, 3);
            }
        };
    }

    public static Icon getThemeIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(w * 0.15, h * 0.15, w * 0.70, h * 0.70));
                g2.fill(new Arc2D.Double(w * 0.15, h * 0.15, w * 0.70, h * 0.70, 90, 180, Arc2D.CHORD));
            }
        };
    }

    public static Icon getBellIcon(int size, Color color) {
        return new VectorIcon(size, size) {
            @Override
            protected void paint(Graphics2D g2, int w, int h) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Bell dome and body
                Path2D bell = new Path2D.Double();
                bell.moveTo(w * 0.50, h * 0.15); // Top point
                bell.curveTo(w * 0.35, h * 0.15, w * 0.28, h * 0.40, w * 0.28, h * 0.65);
                bell.lineTo(w * 0.18, h * 0.72);
                bell.lineTo(w * 0.82, h * 0.72);
                bell.lineTo(w * 0.72, h * 0.65);
                bell.curveTo(w * 0.72, h * 0.40, w * 0.65, h * 0.15, w * 0.50, h * 0.15);
                bell.closePath();
                g2.draw(bell);
                
                // Clapper
                g2.fill(new Arc2D.Double(w * 0.42, h * 0.72, w * 0.16, h * 0.12, 180, 180, Arc2D.CHORD));
                
                // Top loop ring
                g2.draw(new Ellipse2D.Double(w * 0.45, h * 0.08, w * 0.10, h * 0.08));
            }
        };
    }

    // Abstract vector base class to draw customizable icons using Java2D Graphics
    private static abstract class VectorIcon implements Icon {
        private final int width;
        private final int height;

        protected VectorIcon(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            paint(g2, width, height);
            g2.dispose();
        }

        protected abstract void paint(Graphics2D g2, int w, int h);

        @Override
        public int getIconWidth() {
            return width;
        }

        @Override
        public int getIconHeight() {
            return height;
        }
    }
}
