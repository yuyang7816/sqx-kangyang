package com.sqx.app.consultation.ai;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 全天固定可预约时段（所有医生共用模板）。
 * 预约时按「医生 + 日期 + 时段」查是否已被约，无需按天给每个医生排班。
 */
public final class DoctorSlotTemplate {

    private DoctorSlotTemplate() {
    }

    /** 08:00-18:00，每小时一段 */
    public static List<SlotDef> allDaySlots() {
        List<SlotDef> list = new ArrayList<>();
        for (int h = 8; h < 18; h++) {
            LocalTime start = LocalTime.of(h, 0);
            LocalTime end = LocalTime.of(h + 1, 0);
            list.add(new SlotDef(
                    String.format("%02d:00", h),
                    String.format("%02d:00-%02d:00", h, h + 1),
                    start,
                    end
            ));
        }
        return Collections.unmodifiableList(list);
    }

    public static final class SlotDef {
        private final String code;
        private final String label;
        private final LocalTime start;
        private final LocalTime end;

        public SlotDef(String code, String label, LocalTime start, LocalTime end) {
            this.code = code;
            this.label = label;
            this.start = start;
            this.end = end;
        }

        public String getCode() {
            return code;
        }

        public String getLabel() {
            return label;
        }

        public LocalTime getStart() {
            return start;
        }

        public LocalTime getEnd() {
            return end;
        }
    }
}
