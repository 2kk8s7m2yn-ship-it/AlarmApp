package com.example.alarmapp;

import static org.junit.Assert.assertEquals;

import java.util.Calendar;
import java.util.TimeZone;

import org.junit.Test;

/** MainActivity.nextTrigger(次に鳴らす時刻の計算)のテスト */
public class NextTriggerTest {

    private static Calendar at(int year, int month, int day, int hour, int minute, int second) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        c.clear();
        c.set(year, month, day, hour, minute, second);
        return c;
    }

    @Test
    public void 今日のまだ来ていない時刻なら今日に鳴らす() {
        Calendar now = at(2026, Calendar.DECEMBER, 26, 7, 0, 0);
        assertEquals(at(2026, Calendar.DECEMBER, 26, 7, 30, 0).getTimeInMillis(),
                MainActivity.nextTrigger(now, 7, 30).getTimeInMillis());
    }

    @Test
    public void 過ぎた時刻なら翌日に鳴らす() {
        Calendar now = at(2026, Calendar.DECEMBER, 26, 8, 0, 0);
        assertEquals(at(2026, Calendar.DECEMBER, 27, 7, 30, 0).getTimeInMillis(),
                MainActivity.nextTrigger(now, 7, 30).getTimeInMillis());
    }

    @Test
    public void ちょうど今の時刻なら翌日に鳴らす() {
        Calendar now = at(2026, Calendar.DECEMBER, 26, 7, 30, 0);
        assertEquals(at(2026, Calendar.DECEMBER, 27, 7, 30, 0).getTimeInMillis(),
                MainActivity.nextTrigger(now, 7, 30).getTimeInMillis());
    }

    @Test
    public void 同じ分の途中なら翌日に鳴らす() {
        Calendar now = at(2026, Calendar.DECEMBER, 26, 7, 30, 20);
        assertEquals(at(2026, Calendar.DECEMBER, 27, 7, 30, 0).getTimeInMillis(),
                MainActivity.nextTrigger(now, 7, 30).getTimeInMillis());
    }

    @Test
    public void 大みそかに過ぎた時刻なら翌年の元日に鳴らす() {
        Calendar now = at(2026, Calendar.DECEMBER, 31, 23, 0, 0);
        assertEquals(at(2027, Calendar.JANUARY, 1, 6, 0, 0).getTimeInMillis(),
                MainActivity.nextTrigger(now, 6, 0).getTimeInMillis());
    }

    @Test
    public void 秒は0にそろえる() {
        Calendar now = at(2026, Calendar.DECEMBER, 26, 6, 0, 45);
        assertEquals(0, MainActivity.nextTrigger(now, 9, 15).get(Calendar.SECOND));
    }
}
