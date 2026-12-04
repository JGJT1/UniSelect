import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

public class PainelFluxo extends JPanel implements Scrollable {
  public PainelFluxo() {
    super(new LayoutFluxo(java.awt.FlowLayout.LEFT, 16, 16));
    setBackground(TemaUniSelect.FUNDO);
  }

  @Override
  public Dimension getPreferredScrollableViewportSize() {
    return new Dimension(720, 520);
  }

  @Override
  public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
    return 24;
  }

  @Override
  public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
    return Math.max(visibleRect.height - 24, 24);
  }

  @Override
  public boolean getScrollableTracksViewportWidth() {
    return true;
  }

  @Override
  public boolean getScrollableTracksViewportHeight() {
    return false;
  }
}
