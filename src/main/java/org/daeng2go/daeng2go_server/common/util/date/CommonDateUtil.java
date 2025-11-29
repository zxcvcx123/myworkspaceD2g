package org.daeng2go.daeng2go_server.common.util.date;


import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * 업 무 : CommonDateUtil 클래스
 * 설 명 : 날짜 관련 클래스
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-19   		최초작성
 */
public class CommonDateUtil {

    /**
     * @Method	- getDateNow
     * @Date	- 24.06.18
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 오늘 날짜 가져오기 (yyyy-MM-dd HH:mm:ss) - 날짜 계산용
     * @Return	- LocalDateTime
     */
    public static LocalDateTime getDateNow(){

        // 현재 시간을 LocalDateTime으로 가져오기
        LocalDateTime now = LocalDateTime.now();

        // LocalDateTime을 원하는 형식으로 포맷팅하기
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDateTime = now.format(formatter);

        // String을 LocalDateTime으로 다시 파싱하기
        LocalDateTime parsedDateTime = LocalDateTime.parse(formattedDateTime, formatter);

        return parsedDateTime;
    }

    /**
     * @Method	- getDateNowTimestamp
     * @Date	- 24.07.08
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 오늘 날짜 가져오기 (yyyy-MM-dd HH:mm:ss) - DB 소통용
     * @Return	- Timestamp
     */
    public static Timestamp getDateNowTimestamp(){

        // 현재 시간을 LocalDateTime으로 가져오기
        LocalDateTime now = LocalDateTime.now();

        // LocalDateTime을 원하는 형식으로 포맷팅하기
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDateTime = now.format(formatter);

        // String을 LocalDateTime으로 다시 파싱하기
        LocalDateTime parsedDateTime = LocalDateTime.parse(formattedDateTime, formatter);

        return Timestamp.valueOf(parsedDateTime);
    }

    /**
     * @Method	- getyyyymmddDate
     * @Date	- 24.07.16
     * @Writter	- 어성은
     * @EditHistory	-
     * @Discript	- 오늘 날짜 가져오기 (yyyyMMdd) - S3 디렉토리 path용
     * @Return	- String
     */
    public static String getyyyymmddDate(){

        // 현재 시간을 LocalDateTime으로 가져오기
        LocalDateTime now =  LocalDateTime.now();

        // LocalDateTime을 원하는 형식으로 포맷팅하기
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String formattedDateTime = now.format(formatter);

        return formattedDateTime;
    }
    /**
     * @Method	- getyyyymmddSlashDate
     * @Date	- 24.07.24
     * @Writter	- 이희수
     * @EditHistory	-
     * @Discript	- 오늘 날짜 가져오기 (yyyy-MM-dd) - fine dust 용 --  시간설정 로직추가
     * @Return	- String
     */
    public static String getyyyymmddSlashDate(){

        // 현재 시간을 LocalDateTime으로 가져오기
        LocalDateTime now = LocalDateTime.now();

        if (now.getHour() >= 0 && now.getHour() < 2) {
            now = now.minusDays(1);
        }

        // LocalDateTime을 원하는 형식으로 포맷팅하기
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String formattedDateTime = now.format(formatter);

        return formattedDateTime;
    }



    /**
     * @Method	- daysCompare
     * @Date	- 24.06.19
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 두 날짜 차이 계산 (몇 일 차이나는지)
     * @param date1 검증할 날짜 1
     * @param date2 검증할 날짜 2 (date1 보다 뒷 날짜여야함)
     * @Return	- Long
     */
    public static Long daysCompare(Timestamp date1, Timestamp date2){

        // Timestamp를 LocalDateTime으로 변환
        LocalDateTime dateTime1 = date1.toLocalDateTime();
        LocalDateTime dateTime2 = date2.toLocalDateTime();

        // 두 날짜 사이의 차이 계산
        Long daysBetween = ChronoUnit.DAYS.between(dateTime1, dateTime2);

        return daysBetween;
    }

    /**
     * @Method	- todaysCompare
     * @Date	- 24.06.19
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 비교 대상과 오늘 날짜 까지 몇일 지났는지
     * @param date 비교할 과거 날짜
     * @Return	- Long
     */
    public static Long todaysCompare(Timestamp date){

        // Timestamp를 LocalDateTime으로 변환
        LocalDateTime pastDateTime = date.toLocalDateTime();
        // 오늘날짜
        LocalDateTime currentDateTime = LocalDateTime.now();

        // 두 날짜 사이의 차이 계산
        long todaysBetween = ChronoUnit.DAYS.between(pastDateTime, currentDateTime);

        return todaysBetween;
    }

    /**
     * @Method	- todaysCompareDate
     * @Date	- 24.08.16
     * @Writter	- 이희수
     * @EditHistory	-
     * @Discript	- 생일로부터 날짜 몇일 지났는지
     * @param birthString 비교할 생일
     * @Return	- Long
     */
    public static Long todaysCompareDate(String birthString) {

        // 문자열을 LocalDate로 변환
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate pastDate = LocalDate.parse(birthString, formatter);

        // 오늘 날짜의 LocalDate 가져오기
        LocalDate currentDate = LocalDate.now();

        // 두 날짜 사이의 차이 계산 (00시 기준)
        long daysBetween = ChronoUnit.DAYS.between(pastDate, currentDate);

        return daysBetween;
    }

    /**
     * @Method	- converToBirthdate
     * @Date	- 2024.06.25
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 문자열 타입의 yyyyMMdd 포맷 -> Date 타입의 yyyy-MM-dd 포맷으로 변환
     * @param birthdate yyyyMMdd 형식 (예: 19960611)
     * @Return	- Date
     * @throws ParseException
     */
    public static java.sql.Date converToBirthdate(String birthdate) throws Exception {


        // null 값 처리
        if(birthdate == null){
            return null;
        }

        // 생년월일 포맷변환

        // 문자열을 "yyyy-MM-dd" 형식으로 변환
        SimpleDateFormat originalFormat = new SimpleDateFormat("yyyyMMdd");
        java.util.Date date = originalFormat.parse(birthdate);

        // java.util.Date를 java.sql.Date로 변환
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());

        return sqlDate;
    }

    /**
     * @Method	- converToBirthdate
     * @Date	- 2024.06.25
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- DB에 저장된 Date 타입을 domain 객체에 Date 타입으로 변환 예) Wed Dec 06 00:00:00 KST 1995 => 1995-12-06
     * @param birthday 예) Wed Dec 06 00:00:00 KST 1995
     * @Return	- String
     * @throws ParseException
     */
    public static String converToBirthdate(Date birthday) throws Exception {

        // null 값 처리
        if(birthday == null){
            return null;
        }

        // 생년월일 포맷변환

        // 문자열을 "yyyy-MM-dd" 형식으로 변환
        SimpleDateFormat originalFormat = new SimpleDateFormat("yyyyMMdd");
        String date = originalFormat.format(birthday);

        return date;
    }

    /**
     * @Method	- getyyyymmddTimeStamp
     * @Date	- 24.08.05
     * @Writter	- 이희수
     * @EditHistory	-
     * @Discript	- String yyyymmdd -> sql.Date yyyy-MM-dd
     * @Return	- String
     */
    public static java.sql.Date getyyyymmddTimeStamp(String dateStr) throws Exception {

        // 입력 형식 지정
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyyMMdd");
        // 목표 형식 지정
        SimpleDateFormat targetFormat = new SimpleDateFormat("yyyy-MM-dd");

        // 입력 문자열을 Date 객체로 변환
        java.util.Date date = inputFormat.parse(dateStr);

        // Date 객체를 yyyy-MM-dd 형식의 문자열로 변환
        String formattedStartDt = targetFormat.format(date);

        // yyyy-MM-dd 형식의 문자열을 java.sql.Date로 변환
        return java.sql.Date.valueOf(formattedStartDt);
    }

    /**
     * @Method	- parseDate
     * @Date	- 2024.07.25
     * @Writter	- 어성은
     * @EditHistory	-
     * @Discript	- 날짜 데이터 파싱용 메서드 : 클라이언트 요청에 하이픈(-) 있을시 제거
     * @param dateStr String
     * @Return	- LocalDate
     */
    public static LocalDate parseDate(String dateStr) {
        DateTimeFormatter dateFormatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter dateFormatter2 = DateTimeFormatter.ofPattern("yyyyMMdd");

        try {
            if (dateStr.contains("-")) {
                return LocalDate.parse(dateStr, dateFormatter1);
            } else {
                return LocalDate.parse(dateStr, dateFormatter2);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format: " + dateStr, e);
        }
    }



}
