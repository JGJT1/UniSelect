import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.Container;

public class LayoutFluxo extends FlowLayout {
  public LayoutFluxo(int alinhamento, int espacoHorizontal, int espacoVertical) {
    super(alinhamento, espacoHorizontal, espacoVertical);
  }

  @Override
  public Dimension preferredLayoutSize(Container alvo) {
    return tamanhoComQuebra(alvo, true);
  }

  @Override
  public Dimension minimumLayoutSize(Container alvo) {
    return tamanhoComQuebra(alvo, false);
  }

  private Dimension tamanhoComQuebra(Container alvo, boolean preferido) {
    synchronized (alvo.getTreeLock()) {
      int larguraDisponivel = alvo.getWidth();
      if (larguraDisponivel <= 0) {
        Container pai = alvo.getParent();
        larguraDisponivel = pai == null ? 640 : pai.getWidth();
        if (larguraDisponivel <= 0) {
          larguraDisponivel = 640;
        }
      }

      Insets margens = alvo.getInsets();
      int larguraLinha = 0;
      int alturaLinha = 0;
      int larguraTotal = 0;
      int alturaTotal = margens.top + margens.bottom + getVgap();
      int componentes = 0;

      for (int i = 0; i < alvo.getComponentCount(); i++) {
        if (!alvo.getComponent(i).isVisible()) {
          continue;
        }
        Dimension tamanho = preferido
          ? alvo.getComponent(i).getPreferredSize()
          : alvo.getComponent(i).getMinimumSize();
        int larguraComEspaco = larguraLinha == 0 ? tamanho.width : larguraLinha + getHgap() + tamanho.width;

        if (larguraComEspaco > larguraDisponivel - margens.left - margens.right && larguraLinha > 0) {
          larguraTotal = Math.max(larguraTotal, larguraLinha);
          alturaTotal += alturaLinha + getVgap();
          larguraLinha = tamanho.width;
          alturaLinha = tamanho.height;
        } else {
          larguraLinha = larguraComEspaco;
          alturaLinha = Math.max(alturaLinha, tamanho.height);
        }
        componentes++;
      }

      if (componentes > 0) {
        larguraTotal = Math.max(larguraTotal, larguraLinha);
        alturaTotal += alturaLinha;
      }
      return new Dimension(
        Math.max(larguraTotal + margens.left + margens.right, larguraDisponivel),
        alturaTotal
      );
    }
  }
}
