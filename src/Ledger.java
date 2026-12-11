import java.time.YearMonth;
import java.util.*;

// 거래 목록을 관리하는 클래스 (추가, 삭제, 정렬, 월별 합계)
public class Ledger {
    // 거래 목록 (ArrayList)
    private ArrayList<Transaction> list = new ArrayList<>();
    // 다음 거래 번호
    private int nextId = 1;

    // 거래 추가
    public Transaction add(Transaction t) {
        list.add(t);
        return t;
    }

    // 새 거래에 쓸 번호를 알려 줌
    public int newId() {
        return nextId++;
    }

    // 전체 거래를 날짜순으로 반환
    public ArrayList<Transaction> getSorted() {
        ArrayList<Transaction> copy = new ArrayList<>(list);
        copy.sort(Comparator.comparing(Transaction::getDate).thenComparingInt(Transaction::getId));
        return copy;
    }

    // 번호로 거래 삭제 (없으면 예외 발생)
    public void remove(int id) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                list.remove(i);
                return;
            }
        }
        throw new IllegalArgumentException(id + "번 거래가 존재하지 않습니다.");
    }

    // 특정 월의 종류별(수입/지출) 합계
    public long monthSum(YearMonth ym, String type) {
        long sum = 0;
        for (Transaction t : list) {
            if (YearMonth.from(t.getDate()).equals(ym) && t.getType().equals(type)) {
                sum += t.getAmount();
            }
        }
        return sum;
    }

    // 불러온 거래들로 목록을 채움
    public void setAll(List<Transaction> loaded) {
        list.clear();
        list.addAll(loaded);
        // 가장 큰 번호 + 1 이 다음 번호
        nextId = 1;
        for (Transaction t : list) {
            if (t.getId() >= nextId) nextId = t.getId() + 1;
        }
    }
}
