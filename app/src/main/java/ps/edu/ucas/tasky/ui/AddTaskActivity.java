package ps.edu.ucas.tasky.ui;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.io.IOException;
import java.util.Date;

import ps.edu.ucas.tasky.R;
import ps.edu.ucas.tasky.data.AppDatabase;
import ps.edu.ucas.tasky.data.TaskEntity;
import ps.edu.ucas.tasky.databinding.ActivityAddTaskBinding;
import ps.edu.ucas.tasky.util.ImageStorage;

/** Screen 2: the user enters a new task (with an image) and saves it in Room. */
public class AddTaskActivity extends AppCompatActivity {

    private ActivityAddTaskBinding binding;
    private TaskViewModel viewModel;
    private Uri selectedImage;

    /** Android Photo Picker: lets the user choose an image without asking for storage permission. */
    private final ActivityResultLauncher<PickVisualMediaRequest> pickImage =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    selectedImage = uri;
                    binding.imagePreview.setImageURI(uri);
                    binding.textImageHint.setText(R.string.change_image);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        binding.cardImage.setOnClickListener(v -> pickImage.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        binding.buttonSave.setOnClickListener(v -> saveTask());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void saveTask() {
        String title = String.valueOf(binding.editTitle.getText()).trim();
        String location = String.valueOf(binding.editLocation.getText()).trim();

        binding.inputTitle.setError(null);
        binding.inputLocation.setError(null);
        if (TextUtils.isEmpty(title)) {
            binding.inputTitle.setError(getString(R.string.error_required));
            return;
        }
        if (TextUtils.isEmpty(location)) {
            binding.inputLocation.setError(getString(R.string.error_required));
            return;
        }

        String status = TaskEntity.STATUS_PENDING;
        int checked = binding.chipGroupStatus.getCheckedChipId();
        if (checked == R.id.chipInProgress) {
            status = TaskEntity.STATUS_IN_PROGRESS;
        } else if (checked == R.id.chipCompleted) {
            status = TaskEntity.STATUS_COMPLETED;
        }

        binding.buttonSave.setEnabled(false);
        final String finalStatus = status;
        // Copying the image is file work, so it runs off the UI thread
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String imagePath = null;
            if (selectedImage != null) {
                try {
                    imagePath = ImageStorage.saveImage(getApplicationContext(), selectedImage);
                } catch (IOException e) {
                    runOnUiThread(() -> {
                        binding.buttonSave.setEnabled(true);
                        Toast.makeText(this, R.string.error_image, Toast.LENGTH_LONG).show();
                    });
                    return;
                }
            }
            TaskEntity task = new TaskEntity(title, location, finalStatus, imagePath, new Date());
            viewModel.insert(task);
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.task_saved, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
