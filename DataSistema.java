import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

public final class DataSistema {
  private static final ZoneId FUSO = ZoneId.systemDefault();
  private static volatile Clock clock = Clock.systemDefaultZone();

  private DataSistema() {
  }

  public static LocalDate hoje() {
    return LocalDate.now(clock);
  }

  public static void definirData(LocalDate data) {
    Objects.requireNonNull(data, "A data do sistema não pode ser nula.");
    clock = Clock.fixed(data.atStartOfDay(FUSO).toInstant(), FUSO);
  }

  public static void usarDataReal() {
    clock = Clock.systemDefaultZone();
  }
}
