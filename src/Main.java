import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Scanner;

// 개인 가계부 프로그램 (콘솔 메뉴)
public class Main {
    // 데이터 파일 경로
    private static final String FILE = "data/ledger.csv";
    // 가계부 객체
    private static Ledger ledger = new Ledger();
    // 파일 입출력 객체
    private static FileManager fileManager = new FileManager(FILE);
    // 키보드 입력
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        // 시작할 때 파일에서 불러오기
        try {
            ledger.setAll(fileManager.load());
            System.out.println("데이터를 불러왔습니다.");
            if (fileManager.getSkipped() > 0) {
                System.out.println("※ 잘못된 " + fileManager.getSkipped() + "줄은 건너뛰었습니다.");
            }
        } catch (IOException e) {
            System.out.println("※ 파일을 읽을 수 없어 빈 가계부로 시작합니다.");
        }

        boolean running = true;
        while (running) {
            System.out.println("\n===== 개인 가계부 =====");
            System.out.println("1.등록  2.전체조회  3.삭제  4.월별합계  0.종료");
            System.out.print("선택> ");
            String menu = sc.hasNextLine() ? sc.nextLine().trim() : "0";
            try {
                if (menu.equals("1")) add();
                else if (menu.equals("2")) list();
                else if (menu.equals("3")) delete();
                else if (menu.equals("4")) monthly();
                else if (menu.equals("0")) running = false;
                else System.out.println("※ 0~4 사이의 번호를 입력하세요.");
            } catch (NumberFormatException e) {
                // 숫자를 입력해야 하는 곳에 문자를 넣은 경우
                System.out.println("※ 오류: 숫자로 입력하세요.");
            } catch (java.time.DateTimeException e) {
                // 날짜/월 형식이 틀린 경우
                System.out.println("※ 오류: 날짜 형식이 잘못되었습니다. 예: 2026-12 또는 2026-12-11");
            } catch (IllegalArgumentException e) {
                // 잘못된 값, 없는 번호 등은 메시지만 보여주고 계속 진행
                System.out.println("※ 오류: " + e.getMessage());
            }
        }

        // 종료할 때 파일에 저장
        try {
            fileManager.save(ledger.getSorted());
            System.out.println("저장 완료. 프로그램을 종료합니다.");
        } catch (IOException e) {
            System.out.println("※ 저장 실패: " + e.getMessage());
        }
    }

    // 1. 거래 등록
    private static void add() {
        System.out.print("날짜(yyyy-MM-dd, 엔터=오늘)> ");
        String d = sc.nextLine().trim();
        LocalDate date = d.isEmpty() ? LocalDate.now() : LocalDate.parse(d);
        System.out.print("종류(수입/지출)> ");
        String type = sc.nextLine().trim();
        System.out.print("카테고리> ");
        String category = sc.nextLine();
        System.out.print("금액> ");
        long amount = Long.parseLong(sc.nextLine().trim());
        System.out.print("메모> ");
        String memo = sc.nextLine();
        // 값 검증은 Transaction 생성자가 함
        Transaction t = new Transaction(ledger.newId(), date, type, category, amount, memo);
        System.out.println("등록 완료: " + ledger.add(t));
    }

    // 2. 전체 조회
    private static void list() {
        if (ledger.getSorted().isEmpty()) {
            System.out.println("(거래 없음)");
            return;
        }
        for (Transaction t : ledger.getSorted()) System.out.println(t);
    }

    // 3. 삭제
    private static void delete() {
        System.out.print("삭제할 거래 번호> ");
        ledger.remove(Integer.parseInt(sc.nextLine().trim()));
        System.out.println("삭제 완료");
    }

    // 4. 월별 합계
    private static void monthly() {
        System.out.print("조회할 월(yyyy-MM)> ");
        YearMonth ym = YearMonth.parse(sc.nextLine().trim());
        long in = ledger.monthSum(ym, "수입");
        long out = ledger.monthSum(ym, "지출");
        System.out.printf("%s 수입 %,d원 / 지출 %,d원 / 잔액 %,d원%n", ym, in, out, in - out);
    }
}
