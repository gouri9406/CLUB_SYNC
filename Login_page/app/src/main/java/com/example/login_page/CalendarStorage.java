package com.example.login_page;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class CalendarStorage {

    private static final String PREF = "calendar_pref";
    private static final String KEY = "events";

    public static void saveEvent(Context context, CalendarEvent event) {

        try {
            SharedPreferences sp =
                    context.getSharedPreferences(PREF, Context.MODE_PRIVATE);

            JSONArray arr = new JSONArray(
                    sp.getString(KEY, "[]")
            );

            JSONObject obj = new JSONObject();

            obj.put("title", event.title);
            obj.put("type", event.type);
            obj.put("date", event.date);

            arr.put(obj);

            sp.edit().putString(KEY, arr.toString()).apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<CalendarEvent> getEvents(Context context) {

        ArrayList<CalendarEvent> list = new ArrayList<>();

        try {
            SharedPreferences sp =
                    context.getSharedPreferences(PREF, Context.MODE_PRIVATE);

            JSONArray arr = new JSONArray(
                    sp.getString(KEY, "[]")
            );

            for (int i = 0; i < arr.length(); i++) {

                JSONObject obj = arr.getJSONObject(i);

                list.add(new CalendarEvent(
                        obj.getString("title"),
                        obj.getString("date"),
                        obj.getString("type")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static void deleteEvent(Context context, CalendarEvent target) {

        try {

            ArrayList<CalendarEvent> list = getEvents(context);
            JSONArray arr = new JSONArray();

            for (CalendarEvent e : list) {

                boolean same =
                        e.title.equals(target.title)
                                && e.type.equals(target.type)
                                && e.date.equals(target.date);

                if (!same) {

                    JSONObject obj = new JSONObject();

                    obj.put("title", e.title);
                    obj.put("type", e.type);
                    obj.put("date", e.date);

                    arr.put(obj);
                }
            }

            SharedPreferences sp =
                    context.getSharedPreferences(PREF, Context.MODE_PRIVATE);

            sp.edit().putString(KEY, arr.toString()).apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
