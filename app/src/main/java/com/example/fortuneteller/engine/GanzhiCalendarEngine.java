package com.example.fortuneteller.engine;

import com.example.fortuneteller.model.RecordCalendar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class GanzhiCalendarEngine {

    public static final String[] STEMS = {"甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸"};
    public static final String[] BRANCHES = {"子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥"};
    public static final String[] SOLAR_TERMS = {
        "立春", "雨水", "驚蟄", "春分", "清明", "穀雨",
        "立夏", "小滿", "芒種", "夏至", "小暑", "大暑",
        "立秋", "處暑", "白露", "秋分", "寒露", "霜降",
        "立冬", "小雪", "大雪", "冬至", "小寒", "大寒"
    };

    /**
     * Calculate RecordCalendar snapshot for a given Date.
     */
    public static RecordCalendar calculateCalendar(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);

        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1; // 1-12
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int hour = cal.get(Calendar.HOUR_OF_DAY);

        // 1. Solar Term Estimation (Approximate by month/day for display)
        int solarTermIndex = getApproximateSolarTermIndex(month, day);
        String solarTermName = SOLAR_TERMS[solarTermIndex];

        // 2. Year Ganzhi (Year Stem / Branch)
        // Adjust year if before Lichun (approx Feb 4)
        int GanzhiYear = year;
        if (month < 2 || (month == 2 && day < 4)) {
            GanzhiYear -= 1;
        }
        int yearStemIdx = Math.floorMod(GanzhiYear - 4, 10); // 0 = 甲
        int yearBranchIdx = Math.floorMod(GanzhiYear - 4, 12); // 0 = 子

        // 3. Month Ganzhi
        // Month Branch: 寅月(2), 卯月(3)... 丑月(1)
        int monthBranchIdx = Math.floorMod(solarTermIndex / 2 + 2, 12); // 2 = 寅
        // Month Stem from Year Stem: 甲己->丙寅, 乙庚->戊寅, 丙辛->庚寅, 丁壬->壬寅, 戊癸->甲寅
        int monthStemBase = (yearStemIdx % 5) * 2 + 2; // 2=丙, 4=戊, 6=庚, 8=壬, 0=甲
        int monthStemIdx = (monthStemBase + (monthBranchIdx - 2 + 12) % 12) % 10;

        // 4. Day Ganzhi (using Julian Day Number)
        long jdn = getJulianDayNumber(year, month, day);
        int dayStemIdx = (int) Math.floorMod(jdn - 1, 10);
        int dayBranchIdx = (int) Math.floorMod(jdn + 1, 12);

        // 5. Hour Ganzhi
        int hourBranchIdx = (hour + 1) / 2 % 12; // 23-1=子(0), 1-3=丑(1)...
        // Hour Stem from Day Stem: 甲己->甲子, 乙庚->丙子, 丙辛->戊子, 丁壬->庚子, 戊癸->壬子
        int hourStemBase = (dayStemIdx % 5) * 2;
        int hourStemIdx = (hourStemBase + hourBranchIdx) % 10;

        RecordCalendar recordCal = new RecordCalendar();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        recordCal.setLocalDatetime(sdf.format(date));
        recordCal.setTimezoneId(cal.getTimeZone().getID());

        recordCal.setYearStemId(yearStemIdx + 1);
        recordCal.setYearBranchId(yearBranchIdx + 1);
        recordCal.setMonthStemId(monthStemIdx + 1);
        recordCal.setMonthBranchId(monthBranchIdx + 1);
        recordCal.setDayStemId(dayStemIdx + 1);
        recordCal.setDayBranchId(dayBranchIdx + 1);
        recordCal.setHourStemId(hourStemIdx + 1);
        recordCal.setHourBranchId(hourBranchIdx + 1);

        recordCal.setSolarTermId(solarTermIndex + 1);
        recordCal.setSolarLongitude((double) ((315 + solarTermIndex * 15) % 360));

        recordCal.setYearGanzhi(STEMS[yearStemIdx] + BRANCHES[yearBranchIdx]);
        recordCal.setMonthGanzhi(STEMS[monthStemIdx] + BRANCHES[monthBranchIdx]);
        recordCal.setDayGanzhi(STEMS[dayStemIdx] + BRANCHES[dayBranchIdx]);
        recordCal.setHourGanzhi(STEMS[hourStemIdx] + BRANCHES[hourBranchIdx]);
        recordCal.setSolarTermName(solarTermName);

        return recordCal;
    }

    private static int getApproximateSolarTermIndex(int month, int day) {
        // 24 Solar terms mapped approximately to month/day
        int baseIndex = (month - 1) * 2;
        if (day >= 20) {
            return (baseIndex + 1) % 24;
        } else if (day >= 5) {
            return baseIndex % 24;
        } else {
            return (baseIndex + 23) % 24;
        }
    }

    private static long getJulianDayNumber(int year, int month, int day) {
        int a = (14 - month) / 12;
        int y = year + 4800 - a;
        int m = month + 12 * a - 3;
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045;
    }
}
