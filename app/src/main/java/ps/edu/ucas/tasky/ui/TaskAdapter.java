package ps.edu.ucas.tasky.ui;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Locale;

import ps.edu.ucas.tasky.R;
import ps.edu.ucas.tasky.data.TaskEntity;
import ps.edu.ucas.tasky.databinding.ItemTaskBinding;

/** Shows each task as a card with its image, title, location, status and date. */
public class TaskAdapter extends ListAdapter<TaskEntity, TaskAdapter.TaskViewHolder> {

    /** Callbacks for clicks on a card. */
    public interface OnTaskActionListener {
        void onStatusClick(TaskEntity task);

        void onTaskLongClick(TaskEntity task);
    }

    private final OnTaskActionListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    public TaskAdapter(OnTaskActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /** DiffUtil only redraws the cards that really changed. */
    private static final DiffUtil.ItemCallback<TaskEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<TaskEntity>() {
        @Override
        public boolean areItemsTheSame(@NonNull TaskEntity oldItem, @NonNull TaskEntity newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull TaskEntity oldItem, @NonNull TaskEntity newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getLocation().equals(newItem.getLocation())
                    && oldItem.getStatus().equals(newItem.getStatus())
                    && String.valueOf(oldItem.getImagePath()).equals(String.valueOf(newItem.getImagePath()));
        }
    };

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTaskBinding binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new TaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final ItemTaskBinding binding;

        TaskViewHolder(ItemTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(TaskEntity task) {
            binding.textTitle.setText(task.getTitle());
            binding.textLocation.setText(task.getLocation());
            binding.textDate.setText(dateFormat.format(task.getCreatedAt()));
            binding.chipStatus.setText(task.getStatus());
            binding.chipStatus.setChipBackgroundColor(ColorStateList.valueOf(
                    ContextCompat.getColor(binding.getRoot().getContext(), statusColor(task.getStatus()))));

            Bitmap bitmap = task.getImagePath() == null ? null : BitmapFactory.decodeFile(task.getImagePath());
            if (bitmap != null) {
                binding.imageTask.setImageBitmap(bitmap);
            } else {
                binding.imageTask.setImageResource(R.drawable.ic_image_placeholder);
            }

            binding.chipStatus.setOnClickListener(v -> listener.onStatusClick(task));
            binding.getRoot().setOnLongClickListener(v -> {
                listener.onTaskLongClick(task);
                return true;
            });
        }

        private int statusColor(String status) {
            switch (status) {
                case TaskEntity.STATUS_COMPLETED:
                    return R.color.status_completed;
                case TaskEntity.STATUS_IN_PROGRESS:
                    return R.color.status_in_progress;
                default:
                    return R.color.status_pending;
            }
        }
    }
}
