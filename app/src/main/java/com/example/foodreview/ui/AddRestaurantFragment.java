package com.example.foodreview.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import com.example.foodreview.R;
import com.example.foodreview.databinding.FragmentAddRestaurantBinding;

public class AddRestaurantFragment extends Fragment {
    public AddRestaurantFragment() { super(R.layout.fragment_add_restaurant); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentAddRestaurantBinding binding = FragmentAddRestaurantBinding.bind(view);
        AddRestaurantViewModel viewModel = new ViewModelProvider(
                this, AddRestaurantViewModel.FACTORY
        ).get(AddRestaurantViewModel.class);

        AddRestaurantUiState initial = viewModel.getState().getValue();
        if (initial != null) {
            binding.nameInput.setText(initial.name);
            binding.addressInput.setText(initial.address);
            binding.phoneInput.setText(initial.phone);
            binding.cuisineInput.setText(initial.cuisine);
            binding.districtInput.setText(initial.district);
            binding.openingHoursInput.setText(initial.openingHours);
        }

        Runnable updateDraft = () -> viewModel.updateDraft(
                binding.nameInput.getText().toString(),
                binding.addressInput.getText().toString(),
                binding.phoneInput.getText().toString(),
                binding.cuisineInput.getText().toString(),
                binding.districtInput.getText().toString(),
                binding.openingHoursInput.getText().toString()
        );
        watch(binding.nameInput, updateDraft);
        watch(binding.addressInput, updateDraft);
        watch(binding.phoneInput, updateDraft);
        watch(binding.cuisineInput, updateDraft);
        watch(binding.districtInput, updateDraft);
        watch(binding.openingHoursInput, updateDraft);

        binding.saveButton.setOnClickListener(v -> {
            updateDraft.run();
            viewModel.save();
        });
        binding.cancelButton.setOnClickListener(v -> NavHostFragment
                .findNavController(this).popBackStack());
        binding.backButton.setOnClickListener(v -> NavHostFragment
                .findNavController(this).popBackStack());

        viewModel.getState().observe(getViewLifecycleOwner(), ui -> {
            binding.nameInput.setEnabled(!ui.saving);
            binding.addressInput.setEnabled(!ui.saving);
            binding.phoneInput.setEnabled(!ui.saving);
            binding.cuisineInput.setEnabled(!ui.saving);
            binding.districtInput.setEnabled(!ui.saving);
            binding.openingHoursInput.setEnabled(!ui.saving);
            binding.saveButton.setEnabled(!ui.saving);
            binding.cancelButton.setEnabled(!ui.saving);
            binding.backButton.setEnabled(!ui.saving);
            binding.progress.setVisibility(ui.saving ? View.VISIBLE : View.GONE);
            binding.messageText.setVisibility(ui.messageRes == 0 ? View.GONE : View.VISIBLE);
            if (ui.messageRes != 0) binding.messageText.setText(ui.messageRes);
            boolean missingRequired = ui.messageRes == R.string.required_fields;
            binding.nameField.setError(missingRequired && ui.name.trim().isEmpty()
                    ? getString(R.string.form_name_required) : null);
            binding.addressField.setError(missingRequired && ui.address.trim().isEmpty()
                    ? getString(R.string.form_address_required) : null);

            if (ui.saved) {
                viewModel.consumeSaved();
                NavHostFragment.findNavController(this).popBackStack();
            }
        });
    }

    private static void watch(EditText input, Runnable action) {
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable text) { action.run(); }
        });
    }
}
