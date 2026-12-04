package ps.edu.ucas.tasky.data;

import androidx.room.TypeConverter;

import java.util.Date;

/** Room cannot store Date directly, so it is converted to a long timestamp and back. */
public class Converters {

    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
}
