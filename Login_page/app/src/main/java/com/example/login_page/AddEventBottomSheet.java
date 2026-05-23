package com.example.login_page;

import android.app.Dialog;
import android.content.Context;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

public class AddEventBottomSheet {

    public static void show(Context context,
                            String selectedDate,
                            Runnable refresh) {

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.bottom_sheet_add_event);

        EditText title = dialog.findViewById(R.id.eventTitle);
        Spinner type = dialog.findViewById(R.id.typeSpinner);
        Button saveBtn = dialog.findViewById(R.id.saveBtn);

        String[] arr = {
                "Event",
                "Deadline",
                "Meeting"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        context,
                        android.R.layout.simple_spinner_dropdown_item,
                        arr
                );

        type.setAdapter(adapter);

        saveBtn.setOnClickListener(v -> {

            String t = title.getText().toString().trim();

            if (t.isEmpty()) return;

            String tp = type.getSelectedItem().toString();

            CalendarStorage.saveEvent(
                    context,
                    new CalendarEvent(t, tp, selectedDate)
            );

            dialog.dismiss();

            refresh.run();
        });

        Window window = dialog.getWindow();

        if (window != null) {

            window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT
            );

            window.setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            WindowManager.LayoutParams params =
                    window.getAttributes();

            params.gravity = android.view.Gravity.BOTTOM;
            window.setAttributes(params);
        }

        dialog.show();
    }
}