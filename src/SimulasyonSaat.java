import java.time.Duration;
import java.time.LocalDateTime;


public class SimulasyonSaat {
    private static Duration offset = Duration.ZERO;

 public static LocalDateTime now() {
     return LocalDateTime.now().plus(offset);
 }
 public static void fastForwardOneHour(){
     offset = offset.plusHours(1);
 }
 public static void reset() {
     offset = Duration.ZERO;
 }
 public static Duration getOffset() {
     return offset;
 }
}
