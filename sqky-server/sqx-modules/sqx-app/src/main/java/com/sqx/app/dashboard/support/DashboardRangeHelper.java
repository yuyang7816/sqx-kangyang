package com.sqx.app.dashboard.support;

import com.sqx.app.dashboard.domain.bo.DashboardRangeBo;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 统一解析统计时间窗与趋势桶
 */
public final class DashboardRangeHelper {

    public static final String TYPE_TODAY = "today";
    public static final String TYPE_YESTERDAY = "yesterday";
    public static final String TYPE_LAST7 = "last7days";
    public static final String TYPE_MONTH = "month";
    public static final String TYPE_YEAR = "year";
    public static final String TYPE_CUSTOM = "custom";

    public enum BucketGrain {
        HOUR, DAY, MONTH
    }

    @Getter
    public static class ResolvedRange {
        private final String rangeType;
        private final LocalDateTime startInclusive;
        private final LocalDateTime endExclusive;
        private final BucketGrain grain;
        private final List<String> buckets;

        public ResolvedRange(String rangeType, LocalDateTime startInclusive, LocalDateTime endExclusive,
                             BucketGrain grain, List<String> buckets) {
            this.rangeType = rangeType;
            this.startInclusive = startInclusive;
            this.endExclusive = endExclusive;
            this.grain = grain;
            this.buckets = buckets;
        }

        public String sqlBucketExpr(String column) {
            if (grain == BucketGrain.HOUR) {
                return "DATE_FORMAT(" + column + ",'%Y-%m-%d %H:00')";
            }
            if (grain == BucketGrain.MONTH) {
                return "DATE_FORMAT(" + column + ",'%Y-%m')";
            }
            return "DATE_FORMAT(" + column + ",'%Y-%m-%d')";
        }
    }

    private DashboardRangeHelper() {
    }

    public static ResolvedRange resolve(DashboardRangeBo bo) {
        String type = bo == null || bo.getRangeType() == null || bo.getRangeType().trim().isEmpty()
                ? TYPE_LAST7
                : bo.getRangeType().trim().toLowerCase();
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime endExclusive;

        switch (type) {
            case TYPE_TODAY:
                start = today.atStartOfDay();
                endExclusive = today.plusDays(1).atStartOfDay();
                break;
            case TYPE_YESTERDAY:
                start = today.minusDays(1).atStartOfDay();
                endExclusive = today.atStartOfDay();
                break;
            case TYPE_MONTH:
                start = today.withDayOfMonth(1).atStartOfDay();
                endExclusive = today.plusDays(1).atStartOfDay();
                break;
            case TYPE_YEAR:
                start = today.withDayOfYear(1).atStartOfDay();
                endExclusive = today.plusDays(1).atStartOfDay();
                break;
            case TYPE_CUSTOM:
                if (bo.getStartTime() == null || bo.getEndTime() == null) {
                    throw new IllegalArgumentException("自定义时间范围需同时传入 startTime 与 endTime");
                }
                start = bo.getStartTime();
                LocalDateTime end = bo.getEndTime();
                // 若只到日期零点，按含当天处理
                if (end.toLocalTime().equals(LocalTime.MIDNIGHT)
                        && !end.toLocalDate().isBefore(start.toLocalDate())) {
                    endExclusive = end.toLocalDate().plusDays(1).atStartOfDay();
                } else {
                    endExclusive = end.plusSeconds(1);
                }
                if (!endExclusive.isAfter(start)) {
                    throw new IllegalArgumentException("结束时间必须晚于开始时间");
                }
                break;
            case TYPE_LAST7:
            default:
                type = TYPE_LAST7;
                start = today.minusDays(6).atStartOfDay();
                endExclusive = today.plusDays(1).atStartOfDay();
                break;
        }

        BucketGrain grain = decideGrain(type, start, endExclusive);
        List<String> buckets = buildBuckets(start, endExclusive, grain);
        return new ResolvedRange(type, start, endExclusive, grain, buckets);
    }

    private static BucketGrain decideGrain(String type, LocalDateTime start, LocalDateTime endExclusive) {
        if (TYPE_TODAY.equals(type) || TYPE_YESTERDAY.equals(type)) {
            return BucketGrain.HOUR;
        }
        if (TYPE_YEAR.equals(type)) {
            return BucketGrain.MONTH;
        }
        long days = ChronoUnit.DAYS.between(start.toLocalDate(), endExclusive.toLocalDate());
        if (days > 62) {
            return BucketGrain.MONTH;
        }
        return BucketGrain.DAY;
    }

    private static List<String> buildBuckets(LocalDateTime start, LocalDateTime endExclusive, BucketGrain grain) {
        List<String> list = new ArrayList<>();
        if (grain == BucketGrain.HOUR) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
            LocalDateTime cursor = start.withMinute(0).withSecond(0).withNano(0);
            while (cursor.isBefore(endExclusive)) {
                list.add(cursor.format(fmt));
                cursor = cursor.plusHours(1);
            }
            return list;
        }
        if (grain == BucketGrain.MONTH) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");
            LocalDate cursor = start.toLocalDate().withDayOfMonth(1);
            LocalDate end = endExclusive.toLocalDate();
            while (cursor.isBefore(end)) {
                list.add(cursor.format(fmt));
                cursor = cursor.plusMonths(1);
            }
            return list;
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate cursor = start.toLocalDate();
        LocalDate end = endExclusive.toLocalDate();
        while (cursor.isBefore(end)) {
            list.add(cursor.format(fmt));
            cursor = cursor.plusDays(1);
        }
        return list;
    }
}
