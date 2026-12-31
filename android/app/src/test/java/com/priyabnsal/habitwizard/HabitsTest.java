package com.priyabnsal.habitwizard;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

public class HabitsTest {
    private static final String DAY = "2026-12-31";

    private static JSONObject state(String entries, String journal) throws Exception {
        return new JSONObject("{habits:["
            + "{id:'workout',name:'Workout',kind:'check',target:1,step:1},"
            + "{id:'sleep',name:'Sleep',kind:'counter',target:7,step:0.5,unit:'h'},"
            + "{id:'calories',name:'Calories',kind:'counter',target:2000,step:50,unit:'kcal'}],"
            + "entries:{'" + DAY + "':" + entries + "},journal:{'" + DAY + "':'" + journal + "'}}");
    }

    @Test
    public void countsLikeTheRing() throws Exception {
        Habits habits = new Habits(state("{workout:1,sleep:7,calories:1400}", "A good day"), DAY);
        assertEquals(4, habits.done);
        assertEquals(4, habits.total);
        habits = new Habits(state("{workout:0,sleep:6.5,calories:2001}", "  "), DAY);
        assertEquals(0, habits.done);
        assertTrue(habits.rows.get(2).over());
        assertEquals(0, new Habits(state("{workout:1}", ""), "2027-01-01").done);
    }

    @Test
    public void tapsTickAndAdd() throws Exception {
        JSONObject state = state("{sleep:6.5}", "");
        assertTrue(Habits.tap(state, "workout", DAY));
        assertTrue(Habits.tap(state, "sleep", DAY));
        assertTrue(Habits.tap(state, "sleep", "2027-01-01"));
        JSONObject entries = state.getJSONObject("entries");
        assertEquals(1, entries.getJSONObject(DAY).getDouble("workout"), 0);
        assertEquals(7, entries.getJSONObject(DAY).getDouble("sleep"), 0);
        assertEquals(0.5, entries.getJSONObject("2027-01-01").getDouble("sleep"), 0);
        assertTrue(Habits.tap(state, "workout", DAY));
        assertEquals(0, entries.getJSONObject(DAY).getDouble("workout"), 0);
        assertFalse(Habits.tap(state, "removed", DAY));
    }
}
