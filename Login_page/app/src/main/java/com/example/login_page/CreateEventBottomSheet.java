package com.example.login_page;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CreateEventBottomSheet extends BottomSheetDialogFragment {

    private final List<String> selectedTeams = new ArrayList<>();
    private Uri selectedImageUri = null;
    private ImageView previewImage;
    private TextView uploadLabel;

    public interface OnEventCreatedListener {
        void onEventCreated(EventsActivity.EventItem newEvent);
    }

    private OnEventCreatedListener listener;

    public void setOnEventCreatedListener(OnEventCreatedListener listener) {
        this.listener = listener;
    }

    // Gallery launcher
    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK
                                && result.getData() != null) {
                            selectedImageUri = result.getData().getData();
                            if (selectedImageUri != null) {
                                try {
                                    requireContext().getContentResolver()
                                            .takePersistableUriPermission(
                                                    selectedImageUri,
                                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                } catch (Exception ignored) {}
                                previewImage.setImageURI(selectedImageUri);
                                previewImage.setVisibility(View.VISIBLE);
                                uploadLabel.setVisibility(View.GONE);
                            }
                        }
                    }
            );

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_create_event,
                container, false);

        // Close
        ImageView btnClose = view.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> dismiss());

        // Image upload
        previewImage  = view.findViewById(R.id.eventImagePreview);
        uploadLabel   = view.findViewById(R.id.uploadImageLabel);
        LinearLayout uploadArea = view.findViewById(R.id.uploadImageArea);

        uploadArea.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            galleryLauncher.launch(intent);
        });

        // Spinner
        Spinner spinner = view.findViewById(R.id.spinnerClub);
        String[] clubs = {"Tech Club", "Music Society", "Art Club",
                "Science Club", "Drama Club"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, clubs);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        // Create button
        LinearLayout btnCreate = view.findViewById(R.id.btnCreateSubmit);
        // Find the TextView inside the LinearLayout
        TextView btnText = null;
        for (int i = 0; i < btnCreate.getChildCount(); i++) {
            View child = btnCreate.getChildAt(i);
            if (child instanceof TextView) {
                btnText = (TextView) child;
                break;
            }
        }

        final TextView finalBtnText = btnText;

        // Chips
        int[] chipIds = {
                R.id.chipDesign, R.id.chipLogistics, R.id.chipMarketing,
                R.id.chipFinance, R.id.chipSound, R.id.chipOrganizing,
                R.id.chipCuration, R.id.chipSponsorship
        };
        String[] chipNames = {
                "Design", "Logistics", "Marketing", "Finance",
                "Sound", "Organizing", "Curation", "Sponsorship"
        };

        for (int i = 0; i < chipIds.length; i++) {
            TextView chip = view.findViewById(chipIds[i]);
            String name = chipNames[i];
            chip.setOnClickListener(v -> {
                if (selectedTeams.contains(name)) {
                    selectedTeams.remove(name);
                    chip.setBackgroundResource(R.drawable.chip_unselected);
                    chip.setTextColor(requireContext().getColor(R.color.black));
                } else {
                    selectedTeams.add(name);
                    chip.setBackgroundResource(R.drawable.filter_active);
                    chip.setTextColor(requireContext().getColor(R.color.white));
                }
            });
        }

        // Name watcher
        EditText nameInput = view.findViewById(R.id.inputEventName);
        nameInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if (!s.toString().trim().isEmpty()) {
                    btnCreate.setBackgroundResource(R.drawable.stat_bg_yellow);
                    if (finalBtnText != null) {
                        finalBtnText.setTextColor(
                                requireContext().getColor(R.color.black));
                    }
                } else {
                    btnCreate.setBackgroundResource(
                            R.drawable.stat_bg_grey);
                    if (finalBtnText != null) {
                        finalBtnText.setTextColor(0xFF888888);
                    }
                }
            }
            public void afterTextChanged(Editable s) {}
        });

        // Create click
        btnCreate.setOnClickListener(v -> {
            String eventName = nameInput.getText().toString().trim();
            if (eventName.isEmpty()) {
                Toast.makeText(requireContext(),
                        "Please enter event name", Toast.LENGTH_SHORT).show();
                return;
            }

            EditText descInput     = view.findViewById(R.id.inputDescription);
            EditText dateInput     = view.findViewById(R.id.inputDate);
            EditText locationInput = view.findViewById(R.id.inputLocation);

            String description = descInput.getText().toString().trim();
            String date        = dateInput.getText().toString().trim();
            String location    = locationInput.getText().toString().trim();
            String club        = spinner.getSelectedItem().toString();

            if (description.isEmpty()) description = "No description provided.";
            if (date.isEmpty())        date        = "TBD";
            if (location.isEmpty())    location    = "TBD";

            List<String> tags = new ArrayList<>(selectedTeams);
            if (tags.isEmpty()) tags.add("General");

            // Agar gallery image nahi li toh default gradient
            int bgRes = (selectedImageUri == null)
                    ? R.drawable.event_bg_default
                    : 0;

            EventsActivity.EventItem newEvent = new EventsActivity.EventItem(
                    eventName, description, date, location,
                    club, "upcoming", 0, 0,
                    tags, selectedImageUri, bgRes
            );

            // 1. Add Deadline to Calendar
            String calendarDate = formatToIsoDate(date);
            CalendarStorage.saveEvent(requireContext(), new CalendarEvent(eventName + " Deadline", calendarDate, "Deadline"));

            // 2. Send Notifications to assigned team members
            sendNotifications(eventName, date);

            if (listener != null) listener.onEventCreated(newEvent);

            Toast.makeText(requireContext(),
                    "Event \"" + eventName + "\" Created!",
                    Toast.LENGTH_SHORT).show();
            dismiss();
        });

        return view;
    }

    private void sendNotifications(String eventName, String deadline) {
        List<MemberModel> members = MembersActivity.getMemberList();
        NotificationActivity.ensureDataInitialized();
        
        for (MemberModel member : members) {
            // If member's team is in selectedTeams, or if it's an Executive
            if (selectedTeams.contains(member.team) || member.team.equals("Executive")) {
                NotificationActivity.notifications.add(0, new NotificationActivity.NotificationItem(
                        "New Event: " + eventName,
                        "You've been assigned to help organizing this event. Deadline: " + deadline,
                        "Just now",
                        "info",
                        false
                ));
            }
        }
    }

    private String formatToIsoDate(String inputDate) {
        // Simple attempt to convert "Apr 15, 2026" or similar to "2026-04-15"
        try {
            // Common formats users might type
            String[] formats = {"MMM dd, yyyy", "dd MMM yyyy", "yyyy-MM-dd", "MMM d, yyyy"};
            for (String format : formats) {
                try {
                    SimpleDateFormat sdfInput = new SimpleDateFormat(format, Locale.getDefault());
                    Date date = sdfInput.parse(inputDate);
                    if (date != null) {
                        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Fallback to today if parsing fails
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}
