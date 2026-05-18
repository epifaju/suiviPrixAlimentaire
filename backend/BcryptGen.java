import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
public class BcryptGen {
  public static void main(String[] args) {
    var e = new BCryptPasswordEncoder(12);
    System.out.println(e.encode("Password123!"));
  }
}
