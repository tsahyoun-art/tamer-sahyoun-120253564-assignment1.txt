package ps.edu.ucas.tasky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import ps.edu.ucas.tasky.R;
import ps.edu.ucas.tasky.data.TaskEntity;
import ps.edu.ucas.tasky.databinding.ActivityMainBinding;
import ps.edu.ucas.tasky.util.ImageStorage;

/** Screen 1: shows all tasks from Room; the Floating Action Button opens the add screen. */
public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private ActivityMainBinding binding;
    private TaskViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        TaskAdapter adapter = new TaskAdapter(this);
        binding.recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewTasks.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        // LiveData: every insert / update / delete refreshes the list automatically
        viewModel.getAllTasks().observe(this, tasks -> {
            adapter.submitList(tasks);
            boolean empty = tasks == null || tasks.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.recyclerViewTasks.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.toolbar.setSubtitle(getResources().getQuantityString(
                    R.plurals.task_count, empty ? 0 : tasks.size(), empty ? 0 : tasks.size()));
        });

        binding.fabAddTask.setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));
    }

    /** Tap the status chip to move the task to the next status. */
    @Override
    public void onStatusClick(TaskEntity task) {
        String next;
        switch (task.getStatus()) {
            case TaskEntity.STATUS_PENDING:
                next = TaskEntity.STATUS_IN_PROGRESS;
                break;
            case TaskEntity.STATUS_IN_PROGRESS:
                next = TaskEntity.STATUS_COMPLETED;
                break;
            default:
                next = TaskEntity.STATUS_PENDING;
                break;
        }
        task.setStatus(next);
        viewModel.update(task);
    }

    /** Long-press a card to delete it (with confirmation and undo). */
    @Override
    public void onTaskLongClick(TaskEntity task) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, task.getTitle()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    viewModel.delete(task);
                    Snackbar.make(binding.getRoot(), R.string.task_deleted, Snackbar.LENGTH_LONG)
                            .setAction(R.string.undo, v -> viewModel.insert(task))
                            .addCallback(new Snackbar.Callback() {
                                @Override
                                public void onDismissed(Snackbar bar, int event) {
                                    if (event != DISMISS_EVENT_ACTION) {
                                        ImageStorage.deleteImage(task.getImagePath());
                                    }
                                }
                            })
                            .show();
                })
                .show();
    }
}
