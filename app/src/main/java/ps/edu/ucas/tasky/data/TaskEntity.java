package ps.edu.ucas.tasky.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * One row in the "tasks" table.
 * The image is saved as a file in the app's private storage and only its path is stored here,
 * because storing big images (BLOB) inside SQLite makes the database slow and can crash the cursor.
 */
@Entity(tableName = "tasks")
public class TaskEntity {

    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_COMPLETED = "Completed";

    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @NonNull
    @ColumnInfo(name = "location")
    private String location;

    @NonNull
    @ColumnInfo(name = "status")
    private String status;

    @Nullable
    @ColumnInfo(name = "image_path")
    private String imagePath;

    @NonNull
    @ColumnInfo(name = "created_at")
    private Date createdAt;

    public TaskEntity(@NonNull String title, @NonNull String location, @NonNull String status,
                      @Nullable String imagePath, @NonNull Date createdAt) {
        this.title = title;
        this.location = location;
        this.status = status;
        this.imagePath = imagePath;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    @NonNull public String getLocation() { return location; }
    public void setLocation(@NonNull String location) { this.location = location; }

    @NonNull public String getStatus() { return status; }
    public void setStatus(@NonNull String status) { this.status = status; }

    @Nullable public String getImagePath() { return imagePath; }
    public void setImagePath(@Nullable String imagePath) { this.imagePath = imagePath; }

    @NonNull public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(@NonNull Date createdAt) { this.createdAt = createdAt; }
}
