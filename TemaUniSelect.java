import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicButtonUI;

final class TemaUniSelect {
  static final Color ROXO = new Color(0x65, 0x57, 0xD9);
  static final Color ROXO_CLARO = new Color(0xEF, 0xED, 0xFF);
  static final Color FUNDO = new Color(0xF7, 0xF8, 0xFB);
  static final Color BRANCO = Color.WHITE;
  static final Color TEXTO = new Color(0x20, 0x29, 0x3A);
  static final Color TEXTO_SECUNDARIO = new Color(0x7D, 0x87, 0x98);
  static final Color BORDA = new Color(0xE6, 0xE9, 0xEF);

  private TemaUniSelect() {
  }

  static void estilizarBotaoNavegacao(JButton botao, boolean selecionado) {
    botao.setUI(new BasicButtonUI());
    botao.setHorizontalAlignment(JButton.LEFT);
    botao.setFocusPainted(false);
    botao.setOpaque(true);
    botao.setContentAreaFilled(true);
    botao.setBorderPainted(false);
    botao.setBackground(selecionado ? ROXO_CLARO : BRANCO);
    botao.setForeground(selecionado ? ROXO : TEXTO_SECUNDARIO);
    botao.setFont(botao.getFont().deriveFont(
      selecionado ? Font.BOLD : Font.PLAIN, 13f
    ));
    botao.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
    botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    botao.setAlignmentX(JButton.LEFT_ALIGNMENT);
  }

  static void estilizarBotaoPrimario(JButton botao) {
    botao.setUI(new BasicButtonUI());
    botao.setFocusPainted(false);
    botao.setOpaque(true);
    botao.setContentAreaFilled(true);
    botao.setBorderPainted(false);
    botao.setBackground(ROXO);
    botao.setForeground(BRANCO);
    botao.setFont(botao.getFont().deriveFont(Font.BOLD, 12f));
    botao.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
    botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
  }

  static void estilizarTitulo(JLabel label) {
    label.setForeground(TEXTO);
    label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
  }

  static JLabel criarRotuloStatusProcesso(ProcessoSeletivo.StatusProcesso status) {
    JLabel label = new JLabel("Status: " + status);
    label.setFont(label.getFont().deriveFont(Font.BOLD));
    if (status == ProcessoSeletivo.StatusProcesso.ABERTO) {
      label.setForeground(new Color(0x18, 0x7A, 0x4B));
    } else if (status == ProcessoSeletivo.StatusProcesso.AGENDADO) {
      label.setForeground(new Color(0x9A, 0x67, 0x00));
    } else if (status == ProcessoSeletivo.StatusProcesso.EM_ANDAMENTO) {
      label.setForeground(ROXO);
    } else {
      label.setForeground(TEXTO_SECUNDARIO);
    }
    return label;
  }
}
