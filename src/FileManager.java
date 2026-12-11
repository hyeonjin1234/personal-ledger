import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// 거래 목록을 CSV 파일에 저장하고 불러오는 클래스
public class FileManager {
    // 데이터 파일 경로
    private String path;
    // 불러올 때 건너뛴 잘못된 줄의 개수
    private int skipped = 0;

    // 생성자: 파일 경로를 받음
    public FileManager(String path) {
        this.path = path;
    }

    // 건너뛴 줄 수 반환
    public int getSkipped() {
        return skipped;
    }

    // 거래 목록을 파일에 저장
    public void save(List<Transaction> list) throws IOException {
        // 폴더가 없으면 만들기
        File dir = new File(path).getParentFile();
        if (dir != null) dir.mkdirs();
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(path), StandardCharsets.UTF_8))) {
            // 첫 줄은 머리글
            w.println("id,date,type,category,amount,memo");
            for (Transaction t : list) {
                w.println(t.toCsv());
            }
        }
    }

    // 파일에서 거래 목록을 불러오기
    public ArrayList<Transaction> load() throws IOException {
        ArrayList<Transaction> result = new ArrayList<>();
        skipped = 0;
        File f = new File(path);
        // 파일이 없으면 첫 실행이므로 빈 목록 반환
        if (!f.exists()) return result;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new FileInputStream(f), StandardCharsets.UTF_8))) {
            // 머리글 줄 버리기
            String line = r.readLine();
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    result.add(Transaction.fromCsv(line));
                } catch (RuntimeException e) {
                    // 잘못된 줄은 건너뛰고 개수만 센다
                    skipped++;
                }
            }
        }
        return result;
    }
}
