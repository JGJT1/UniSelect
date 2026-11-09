import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class CartaoArredondado extends JPanel {
  public CartaoArredondado() {
    setOpaque(false);
    setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));
    setPreferredSize(new Dimension(340, 220));
    setMinimumSize(new Dimension(280, 220));
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    Graphics2D contexto = (Graphics2D) graphics.create();
    contexto.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    contexto.setColor(new Color(0, 0, 0, 18));
    contexto.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 6, 22, 22);
    contexto.setColor(Color.WHITE);
    contexto.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 7, 22, 22);
    contexto.setColor(new Color(225, 228, 233));
    contexto.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 7, 22, 22);
    contexto.dispose();
    super.paintComponent(graphics);
  }
}
