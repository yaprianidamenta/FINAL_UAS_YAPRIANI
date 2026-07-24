import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SecurityLogger {

    // 1. Instance tunggal, static, dan private
    private static SecurityLogger instance;

    // Tempat penyimpanan log di memori
    private List<String> logList;

    // Formatter untuk timestamp log
    private SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // [UAS] - Bukti Pemahaman
    // Constructor PRIVATE -> inti dari Singleton Pattern.
    // Dengan constructor private, class lain TIDAK BISA melakukan
    // "new SecurityLogger()" dari luar. Satu-satunya cara mendapatkan
    // objek ini adalah lewat getInstance(), sehingga di seluruh aplikasi
    // hanya akan ada TEPAT SATU instance SecurityLogger.
    private SecurityLogger() {
        logList = new ArrayList<>();
    }

    public static synchronized SecurityLogger getInstance() {
        if (instance == null) {
            instance = new SecurityLogger();
        }
        return instance;
    }

    public synchronized void catatLog(String aksi) {
        String waktu = formatter.format(new Date());
        String entry = "[" + waktu + "] " + aksi;
        logList.add(entry);
        System.out.println("SECURITY LOG => " + entry);
    }

    public synchronized List<String> getLogList() {
        return new ArrayList<>(logList);
    }
}
