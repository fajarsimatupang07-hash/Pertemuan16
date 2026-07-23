import java.util.ArrayList;
import java.util.List;

public class SecurityLogger {
    private static SecurityLogger instance;
    private List<String> logList;

    // // [UAS] - Bukti Pemahaman: Singleton Constructor privat untuk mencegah instansiasi dari luar class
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
        logList.add(aksi);
        System.out.println("[LOG KEAMANAN]: " + aksi);
    }

    public List<String> getLogList() {
        return logList;
    }
}