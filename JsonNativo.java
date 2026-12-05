import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class JsonNativo {
  private JsonNativo() {
  }

  static Object analisar(String json) throws IOException {
    return new Analisador(json).analisar();
  }

  static <T> T converter(Object valor, Class<T> tipo) throws IOException {
    Object convertido = converter(valor, (Type) tipo);
    if (convertido == null || !tipo.isInstance(convertido)) {
      throw new IOException("O conteúdo JSON não corresponde ao tipo esperado.");
    }
    return tipo.cast(convertido);
  }

  static String serializar(Object valor) throws IOException {
    StringBuilder resultado = new StringBuilder();
    escrever(valor, resultado);
    return resultado.toString();
  }

  private static void escrever(Object valor, StringBuilder resultado) throws IOException {
    if (valor == null) {
      resultado.append("null");
    } else if (valor instanceof String || valor instanceof Character) {
      escreverTexto(valor.toString(), resultado);
    } else if (valor instanceof Number) {
      escreverNumero((Number) valor, resultado);
    } else if (valor instanceof Boolean) {
      resultado.append(valor);
    } else if (valor instanceof Map<?, ?>) {
      escreverMapa((Map<?, ?>) valor, resultado);
    } else if (valor instanceof Iterable<?>) {
      escreverColecao((Iterable<?>) valor, resultado);
    } else if (valor.getClass().isArray()) {
      escreverArray(valor, resultado);
    } else if (valor.getClass().isEnum()) {
      escreverTexto(((Enum<?>) valor).name(), resultado);
    } else {
      escreverObjeto(valor, resultado);
    }
  }

  private static void escreverNumero(Number numero, StringBuilder resultado) throws IOException {
    if ((numero instanceof Double && !Double.isFinite(numero.doubleValue()))
        || (numero instanceof Float && !Float.isFinite(numero.floatValue()))) {
      throw new IOException("O JSON não aceita números infinitos ou inválidos.");
    }
    resultado.append(numero);
  }

  private static void escreverTexto(String texto, StringBuilder resultado) {
    resultado.append('"');
    for (int indice = 0; indice < texto.length(); indice++) {
      char caractere = texto.charAt(indice);
      switch (caractere) {
        case '"':
          resultado.append("\\\"");
          break;
        case '\\':
          resultado.append("\\\\");
          break;
        case '\b':
          resultado.append("\\b");
          break;
        case '\f':
          resultado.append("\\f");
          break;
        case '\n':
          resultado.append("\\n");
          break;
        case '\r':
          resultado.append("\\r");
          break;
        case '\t':
          resultado.append("\\t");
          break;
        default:
          if (caractere < 0x20) {
            resultado.append("\\u");
            String hexadecimal = Integer.toHexString(caractere);
            for (int zeros = hexadecimal.length(); zeros < 4; zeros++) {
              resultado.append('0');
            }
            resultado.append(hexadecimal);
          } else {
            resultado.append(caractere);
          }
      }
    }
    resultado.append('"');
  }

  private static void escreverMapa(Map<?, ?> mapa, StringBuilder resultado) throws IOException {
    resultado.append('{');
    boolean primeiro = true;
    for (Map.Entry<?, ?> entrada : mapa.entrySet()) {
      if (!primeiro) {
        resultado.append(',');
      }
      escreverTexto(String.valueOf(entrada.getKey()), resultado);
      resultado.append(':');
      escrever(entrada.getValue(), resultado);
      primeiro = false;
    }
    resultado.append('}');
  }

  private static void escreverColecao(Iterable<?> colecao, StringBuilder resultado)
      throws IOException {
    resultado.append('[');
    boolean primeiro = true;
    for (Object elemento : colecao) {
      if (!primeiro) {
        resultado.append(',');
      }
      escrever(elemento, resultado);
      primeiro = false;
    }
    resultado.append(']');
  }

  private static void escreverArray(Object array, StringBuilder resultado) throws IOException {
    resultado.append('[');
    for (int indice = 0; indice < Array.getLength(array); indice++) {
      if (indice > 0) {
        resultado.append(',');
      }
      escrever(Array.get(array, indice), resultado);
    }
    resultado.append(']');
  }

  private static void escreverObjeto(Object objeto, StringBuilder resultado) throws IOException {
    resultado.append('{');
    boolean primeiro = true;
    for (Class<?> classe = objeto.getClass(); classe != null && classe != Object.class;
        classe = classe.getSuperclass()) {
      for (Field campo : classe.getDeclaredFields()) {
        if (Modifier.isStatic(campo.getModifiers()) || campo.isSynthetic()) {
          continue;
        }
        try {
          campo.setAccessible(true);
          if (!primeiro) {
            resultado.append(',');
          }
          escreverTexto(campo.getName(), resultado);
          resultado.append(':');
          escrever(campo.get(objeto), resultado);
          primeiro = false;
        } catch (IllegalAccessException | SecurityException erro) {
          throw new IOException("Não foi possível serializar o estado do UniSelect.", erro);
        }
      }
    }
    resultado.append('}');
  }

  private static Object converter(Object valor, Type tipo) throws IOException {
    if (tipo instanceof ParameterizedType) {
      ParameterizedType parametrizado = (ParameterizedType) tipo;
      Type bruto = parametrizado.getRawType();
      if (!(bruto instanceof Class<?>)) {
        throw new IOException("Tipo JSON parametrizado não suportado.");
      }
      Class<?> classeBruta = (Class<?>) bruto;
      Type[] argumentos = parametrizado.getActualTypeArguments();
      if (List.class.isAssignableFrom(classeBruta)) {
        if (!(valor instanceof List<?>)) {
          throw new IOException("O valor JSON esperado deve ser uma lista.");
        }
        List<Object> convertido = new ArrayList<>();
        for (Object elemento : (List<?>) valor) {
          convertido.add(converter(elemento, argumentos[0]));
        }
        return convertido;
      }
      if (Map.class.isAssignableFrom(classeBruta)) {
        if (!(valor instanceof Map<?, ?>)) {
          throw new IOException("O valor JSON esperado deve ser um objeto.");
        }
        Map<Object, Object> convertido = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entrada : ((Map<?, ?>) valor).entrySet()) {
          Object chave = converter(entrada.getKey(), argumentos[0]);
          Object item = converter(entrada.getValue(), argumentos[1]);
          convertido.put(chave, item);
        }
        return convertido;
      }
      return converter(valor, (Type) classeBruta);
    }

    if (!(tipo instanceof Class<?>)) {
      throw new IOException("Tipo de dado não suportado no JSON.");
    }
    Class<?> classe = (Class<?>) tipo;
    if (valor == null) {
      if (classe.isPrimitive()) {
        throw new IOException("Um valor obrigatório do JSON está nulo.");
      }
      return null;
    }
    if (classe == Object.class) {
      return valor;
    }
    if (classe == String.class) {
      if (!(valor instanceof String)) {
        throw new IOException("O valor JSON esperado deve ser texto.");
      }
      return valor;
    }
    if (classe == boolean.class || classe == Boolean.class) {
      if (!(valor instanceof Boolean)) {
        throw new IOException("O valor JSON esperado deve ser verdadeiro ou falso.");
      }
      return valor;
    }
    if (classe == int.class || classe == Integer.class) {
      try {
        return numero(valor).intValueExact();
      } catch (ArithmeticException erro) {
        throw new IOException("Número inteiro fora do intervalo permitido no JSON.", erro);
      }
    }
    if (classe == long.class || classe == Long.class) {
      try {
        return numero(valor).longValueExact();
      } catch (ArithmeticException erro) {
        throw new IOException("Número inteiro fora do intervalo permitido no JSON.", erro);
      }
    }
    if (classe == double.class || classe == Double.class) {
      double convertido = numero(valor).doubleValue();
      if (!Double.isFinite(convertido)) {
        throw new IOException("Número fora do intervalo permitido no JSON.");
      }
      return convertido;
    }
    if (classe == float.class || classe == Float.class) {
      float convertido = numero(valor).floatValue();
      if (!Float.isFinite(convertido)) {
        throw new IOException("Número fora do intervalo permitido no JSON.");
      }
      return convertido;
    }
    if (classe.isArray()) {
      if (!(valor instanceof List<?>)) {
        throw new IOException("O valor JSON esperado deve ser uma lista.");
      }
      List<?> itens = (List<?>) valor;
      Class<?> componente = classe.getComponentType();
      Object array = Array.newInstance(componente, itens.size());
      for (int indice = 0; indice < itens.size(); indice++) {
        Array.set(array, indice, converter(itens.get(indice), (Type) componente));
      }
      return array;
    }
    if (classe.isEnum()) {
      if (!(valor instanceof String)) {
        throw new IOException("O valor JSON esperado deve ser texto.");
      }
      try {
        @SuppressWarnings({"rawtypes", "unchecked"})
        Object constante = Enum.valueOf((Class<? extends Enum>) classe, (String) valor);
        return constante;
      } catch (IllegalArgumentException erro) {
        throw new IOException("Valor de enumeração inválido no JSON.", erro);
      }
    }
    if (!(valor instanceof Map<?, ?>)) {
      throw new IOException("O valor JSON esperado deve ser um objeto.");
    }
    return converterObjeto((Map<?, ?>) valor, classe);
  }

  private static BigDecimal numero(Object valor) throws IOException {
    if (!(valor instanceof Number)) {
      throw new IOException("O valor JSON esperado deve ser numérico.");
    }
    try {
      return new BigDecimal(valor.toString());
    } catch (NumberFormatException erro) {
      throw new IOException("Número inválido no JSON.", erro);
    }
  }

  private static Object converterObjeto(Map<?, ?> valores, Class<?> classe) throws IOException {
    Object objeto;
    try {
      Constructor<?> construtor = classe.getDeclaredConstructor();
      construtor.setAccessible(true);
      objeto = construtor.newInstance();
    } catch (NoSuchMethodException | InstantiationException | IllegalAccessException
        | InvocationTargetException | SecurityException erro) {
      throw new IOException("Não foi possível reconstruir o estado do UniSelect.", erro);
    }

    for (Class<?> atual = classe; atual != null && atual != Object.class;
        atual = atual.getSuperclass()) {
      for (Field campo : atual.getDeclaredFields()) {
        if (Modifier.isStatic(campo.getModifiers()) || campo.isSynthetic()
            || !valores.containsKey(campo.getName())) {
          continue;
        }
        try {
          campo.setAccessible(true);
          campo.set(objeto, converter(valores.get(campo.getName()), campo.getGenericType()));
        } catch (IllegalAccessException | IllegalArgumentException | SecurityException erro) {
          throw new IOException("Não foi possível restaurar um campo do JSON.", erro);
        }
      }
    }
    return objeto;
  }

  private static final class Analisador {
    private final String json;
    private int indice;

    private Analisador(String json) throws IOException {
      if (json == null) {
        throw new IOException("O conteúdo JSON é obrigatório.");
      }
      this.json = json;
    }

    private Object analisar() throws IOException {
      Object valor = lerValor();
      ignorarEspacos();
      if (indice != json.length()) {
        falhar("Há conteúdo extra após o JSON.");
      }
      return valor;
    }

    private Object lerValor() throws IOException {
      ignorarEspacos();
      if (indice >= json.length()) {
        falhar("O conteúdo JSON está incompleto.");
      }
      char caractere = json.charAt(indice);
      if (caractere == '"') {
        return lerTexto();
      }
      if (caractere == '{') {
        return lerObjeto();
      }
      if (caractere == '[') {
        return lerLista();
      }
      if (caractere == 't') {
        lerLiteral("true");
        return Boolean.TRUE;
      }
      if (caractere == 'f') {
        lerLiteral("false");
        return Boolean.FALSE;
      }
      if (caractere == 'n') {
        lerLiteral("null");
        return null;
      }
      if (caractere == '-' || (caractere >= '0' && caractere <= '9')) {
        return lerNumero();
      }
      falhar("Valor JSON inválido.");
      return null;
    }

    private Map<String, Object> lerObjeto() throws IOException {
      indice++;
      Map<String, Object> objeto = new LinkedHashMap<>();
      ignorarEspacos();
      if (consumir('}')) {
        return objeto;
      }
      while (true) {
        ignorarEspacos();
        if (indice >= json.length() || json.charAt(indice) != '"') {
          falhar("A chave de um objeto JSON deve ser texto.");
        }
        String chave = lerTexto();
        ignorarEspacos();
        exigir(':');
        if (objeto.containsKey(chave)) {
          falhar("O objeto JSON contém uma chave duplicada.");
        }
        objeto.put(chave, lerValor());
        ignorarEspacos();
        if (consumir('}')) {
          return objeto;
        }
        exigir(',');
      }
    }

    private List<Object> lerLista() throws IOException {
      indice++;
      List<Object> lista = new ArrayList<>();
      ignorarEspacos();
      if (consumir(']')) {
        return lista;
      }
      while (true) {
        lista.add(lerValor());
        ignorarEspacos();
        if (consumir(']')) {
          return lista;
        }
        exigir(',');
      }
    }

    private String lerTexto() throws IOException {
      exigir('"');
      StringBuilder texto = new StringBuilder();
      while (indice < json.length()) {
        char caractere = json.charAt(indice++);
        if (caractere == '"') {
          return texto.toString();
        }
        if (caractere < 0x20) {
          falhar("Texto JSON contém um caractere de controle inválido.");
        }
        if (caractere != '\\') {
          texto.append(caractere);
          continue;
        }
        if (indice >= json.length()) {
          falhar("Texto JSON contém uma sequência de escape incompleta.");
        }
        char escape = json.charAt(indice++);
        switch (escape) {
          case '"':
          case '\\':
          case '/':
            texto.append(escape);
            break;
          case 'b':
            texto.append('\b');
            break;
          case 'f':
            texto.append('\f');
            break;
          case 'n':
            texto.append('\n');
            break;
          case 'r':
            texto.append('\r');
            break;
          case 't':
            texto.append('\t');
            break;
          case 'u':
            texto.append(lerUnicode());
            break;
          default:
            falhar("Sequência de escape JSON inválida.");
        }
      }
      falhar("Texto JSON não foi finalizado.");
      return null;
    }

    private char lerUnicode() throws IOException {
      if (indice + 4 > json.length()) {
        falhar("Sequência Unicode incompleta no JSON.");
      }
      int valor = 0;
      for (int posicao = 0; posicao < 4; posicao++) {
        int digito = Character.digit(json.charAt(indice++), 16);
        if (digito < 0) {
          falhar("Sequência Unicode inválida no JSON.");
        }
        valor = valor * 16 + digito;
      }
      return (char) valor;
    }

    private BigDecimal lerNumero() throws IOException {
      int inicio = indice;
      consumir('-');
      if (consumir('0')) {
        if (indice < json.length() && Character.isDigit(json.charAt(indice))) {
          falhar("Número JSON não pode iniciar com zero.");
        }
      } else {
        exigirDigitos();
      }
      if (consumir('.')) {
        exigirDigitos();
      }
      if (consumir('e') || consumir('E')) {
        if (!consumir('+')) {
          consumir('-');
        }
        exigirDigitos();
      }
      try {
        return new BigDecimal(json.substring(inicio, indice));
      } catch (NumberFormatException erro) {
        throw new IOException("Número inválido no JSON.", erro);
      }
    }

    private void exigirDigitos() throws IOException {
      int inicio = indice;
      while (indice < json.length() && Character.isDigit(json.charAt(indice))) {
        indice++;
      }
      if (inicio == indice) {
        falhar("Número JSON inválido.");
      }
    }

    private void lerLiteral(String literal) throws IOException {
      if (!json.regionMatches(indice, literal, 0, literal.length())) {
        falhar("Literal JSON inválido.");
      }
      indice += literal.length();
    }

    private void exigir(char esperado) throws IOException {
      if (!consumir(esperado)) {
        falhar("Esperado '" + esperado + "' no conteúdo JSON.");
      }
    }

    private boolean consumir(char esperado) {
      if (indice < json.length() && json.charAt(indice) == esperado) {
        indice++;
        return true;
      }
      return false;
    }

    private void ignorarEspacos() {
      while (indice < json.length()) {
        char caractere = json.charAt(indice);
        if (caractere != ' ' && caractere != '\t' && caractere != '\r' && caractere != '\n') {
          return;
        }
        indice++;
      }
    }

    private void falhar(String mensagem) throws IOException {
      throw new IOException(mensagem + " Posição: " + indice + ".");
    }
  }
}
