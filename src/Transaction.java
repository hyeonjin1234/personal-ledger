import java.time.LocalDate;

// 거래 한 건(수입 또는 지출)을 나타내는 클래스
public class Transaction {
    // 거래 번호
    private int id;
    // 거래 날짜
    private LocalDate date;
    // 종류 ("수입" 또는 "지출")
    private String type;
    // 카테고리 (식비, 교통 등)
    private String category;
    // 금액 (원)
    private long amount;
    // 메모
    private String memo;

    // 생성자: 값이 잘못되면 IllegalArgumentException 발생
    public Transaction(int id, LocalDate date, String type, String category, long amount, String memo) {
        // 종류는 수입/지출만 허용
        if (!type.equals("수입") && !type.equals("지출")) {
            throw new IllegalArgumentException("종류는 수입 또는 지출이어야 합니다.");
        }
        // 카테고리는 비어 있으면 안 됨
        if (category.trim().isEmpty()) {
            throw new IllegalArgumentException("카테고리가 비어 있습니다.");
        }
        // 금액은 1원 이상
        if (amount <= 0) {
            throw new IllegalArgumentException("금액은 1원 이상이어야 합니다.");
        }
        this.id = id;
        this.date = date;
        this.type = type;
        // 쉼표는 CSV 구분자라서 공백으로 바꿔 저장
        this.category = category.trim().replace(",", " ");
        this.amount = amount;
        this.memo = memo.trim().replace(",", " ");
    }

    // 번호 반환
    public int getId() { return id; }
    // 날짜 반환
    public LocalDate getDate() { return date; }
    // 종류 반환
    public String getType() { return type; }
    // 카테고리 반환
    public String getCategory() { return category; }
    // 금액 반환
    public long getAmount() { return amount; }

    // CSV 한 줄로 변환
    public String toCsv() {
        return id + "," + date + "," + type + "," + category + "," + amount + "," + memo;
    }

    // CSV 한 줄을 객체로 변환 (형식이 틀리면 예외 발생)
    public static Transaction fromCsv(String line) {
        // 메모가 비어 있어도 6칸이 나오도록 -1 사용
        String[] p = line.split(",", -1);
        if (p.length != 6) {
            throw new IllegalArgumentException("CSV 형식 오류: " + line);
        }
        return new Transaction(Integer.parseInt(p[0]), LocalDate.parse(p[1]), p[2], p[3],
                Long.parseLong(p[4]), p[5]);
    }

    // 화면 출력용 문자열
    @Override
    public String toString() {
        return String.format("[%d] %s %s %s %,d원 %s", id, date, type, category, amount, memo);
    }
}
