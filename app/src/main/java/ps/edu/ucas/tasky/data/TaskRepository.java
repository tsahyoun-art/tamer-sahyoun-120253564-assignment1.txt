package ps.edu.ucas.tasky.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

/** Single source of data for the UI: hides Room and runs writes on a background thread. */
public class TaskRepository {

    private final TaskDao taskDao;
    private final LiveData<List<TaskEntity>> allTasks;

    public TaskRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        taskDao = db.taskDao();
        allTasks = taskDao.getAllTasks();
    }

    public LiveData<List<TaskEntity>> getAllTasks() {
        return allTasks;
    }

    public void insert(TaskEntity task) {
        AppDatabase.databaseWriteExecutor.execute(() -> taskDao.insert(task));
    }

    public void update(TaskEntity task) {
        AppDatabase.databaseWriteExecutor.execute(() -> taskDao.update(task));
    }

    public void delete(TaskEntity task) {
        AppDatabase.databaseWriteExecutor.execute(() -> taskDao.delete(task));
    }
}
