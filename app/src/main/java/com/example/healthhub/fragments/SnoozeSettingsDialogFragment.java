package com.example.healthhub.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.healthhub.R;
import com.example.healthhub.utils.NotificationHelper;

public class SnoozeSettingsDialogFragment extends DialogFragment {

    private SeekBar snoozeIntervalSeekBar;
    private TextView snoozeValueText;
    private Button saveButton;
    private Button cancelButton;

    // Minimum and maximum snooze intervals in minutes
    private static final int MIN_SNOOZE_MINUTES = 5;
    private static final int MAX_SNOOZE_MINUTES = 60;
    private static final int STEP_SIZE = 5;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());

        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_snooze_settings, null);

        snoozeIntervalSeekBar = view.findViewById(R.id.snoozeIntervalSeekBar);
        snoozeValueText = view.findViewById(R.id.snoozeValueText);
        saveButton = view.findViewById(R.id.saveButton);
        cancelButton = view.findViewById(R.id.cancelButton);

        // Set up the seek bar
        int currentInterval = NotificationHelper.getSnoozeInterval(requireContext());
        int seekBarProgress = (currentInterval - MIN_SNOOZE_MINUTES) / STEP_SIZE;
        snoozeIntervalSeekBar.setMax((MAX_SNOOZE_MINUTES - MIN_SNOOZE_MINUTES) / STEP_SIZE);
        snoozeIntervalSeekBar.setProgress(seekBarProgress);
        updateSnoozeValueText(currentInterval);

        snoozeIntervalSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int snoozeMinutes = MIN_SNOOZE_MINUTES + (progress * STEP_SIZE);
                updateSnoozeValueText(snoozeMinutes);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Not used
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Not used
            }
        });

        saveButton.setOnClickListener(v -> {
            int progress = snoozeIntervalSeekBar.getProgress();
            int snoozeMinutes = MIN_SNOOZE_MINUTES + (progress * STEP_SIZE);
            NotificationHelper.saveSnoozeInterval(requireContext(), snoozeMinutes);
            dismiss();
        });

        cancelButton.setOnClickListener(v -> dismiss());

        builder.setView(view)
                .setTitle("Snooze Settings");

        return builder.create();
    }

    private void updateSnoozeValueText(int minutes) {
        snoozeValueText.setText(minutes + " minutes");
    }
}