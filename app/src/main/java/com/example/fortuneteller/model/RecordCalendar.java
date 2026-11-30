package com.example.fortuneteller.model;

public class RecordCalendar {
    private long id;
    private long recordId;
    private String localDatetime;
    private String timezoneId;
    private Integer yearStemId;
    private Integer yearBranchId;
    private Integer monthStemId;
    private Integer monthBranchId;
    private Integer dayStemId;
    private Integer dayBranchId;
    private Integer hourStemId;
    private Integer hourBranchId;
    private Integer solarTermId;
    private Double solarLongitude;
    private String calendarRuleVersion;

    // Display strings
    private String yearGanzhi;
    private String monthGanzhi;
    private String dayGanzhi;
    private String hourGanzhi;
    private String solarTermName;

    public RecordCalendar() {
        this.calendarRuleVersion = "1.0";
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getRecordId() { return recordId; }
    public void setRecordId(long recordId) { this.recordId = recordId; }

    public String getLocalDatetime() { return localDatetime; }
    public void setLocalDatetime(String localDatetime) { this.localDatetime = localDatetime; }

    public String getTimezoneId() { return timezoneId; }
    public void setTimezoneId(String timezoneId) { this.timezoneId = timezoneId; }

    public Integer getYearStemId() { return yearStemId; }
    public void setYearStemId(Integer yearStemId) { this.yearStemId = yearStemId; }

    public Integer getYearBranchId() { return yearBranchId; }
    public void setYearBranchId(Integer yearBranchId) { this.yearBranchId = yearBranchId; }

    public Integer getMonthStemId() { return monthStemId; }
    public void setMonthStemId(Integer monthStemId) { this.monthStemId = monthStemId; }

    public Integer getMonthBranchId() { return monthBranchId; }
    public void setMonthBranchId(Integer monthBranchId) { this.monthBranchId = monthBranchId; }

    public Integer getDayStemId() { return dayStemId; }
    public void setDayStemId(Integer dayStemId) { this.dayStemId = dayStemId; }

    public Integer getDayBranchId() { return dayBranchId; }
    public void setDayBranchId(Integer dayBranchId) { this.dayBranchId = dayBranchId; }

    public Integer getHourStemId() { return hourStemId; }
    public void setHourStemId(Integer hourStemId) { this.hourStemId = hourStemId; }

    public Integer getHourBranchId() { return hourBranchId; }
    public void setHourBranchId(Integer hourBranchId) { this.hourBranchId = hourBranchId; }

    public Integer getSolarTermId() { return solarTermId; }
    public void setSolarTermId(Integer solarTermId) { this.solarTermId = solarTermId; }

    public Double getSolarLongitude() { return solarLongitude; }
    public void setSolarLongitude(Double solarLongitude) { this.solarLongitude = solarLongitude; }

    public String getCalendarRuleVersion() { return calendarRuleVersion; }
    public void setCalendarRuleVersion(String calendarRuleVersion) { this.calendarRuleVersion = calendarRuleVersion; }

    public String getYearGanzhi() { return yearGanzhi; }
    public void setYearGanzhi(String yearGanzhi) { this.yearGanzhi = yearGanzhi; }

    public String getMonthGanzhi() { return monthGanzhi; }
    public void setMonthGanzhi(String monthGanzhi) { this.monthGanzhi = monthGanzhi; }

    public String getDayGanzhi() { return dayGanzhi; }
    public void setDayGanzhi(String dayGanzhi) { this.dayGanzhi = dayGanzhi; }

    public String getHourGanzhi() { return hourGanzhi; }
    public void setHourGanzhi(String hourGanzhi) { this.hourGanzhi = hourGanzhi; }

    public String getSolarTermName() { return solarTermName; }
    public void setSolarTermName(String solarTermName) { this.solarTermName = solarTermName; }

    public String getFullGanzhiDisplay() {
        return (yearGanzhi != null ? yearGanzhi : "") + "年 " +
               (monthGanzhi != null ? monthGanzhi : "") + "月 " +
               (dayGanzhi != null ? dayGanzhi : "") + "日 " +
               (hourGanzhi != null ? hourGanzhi : "") + "時 (" +
               (solarTermName != null ? solarTermName : "") + ")";
    }
}
