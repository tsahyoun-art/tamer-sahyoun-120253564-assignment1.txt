package ps.edu.ucas.tasky.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/** Copies a picked image into the app's private folder so it stays available after a restart. */
public final class ImageStorage {

    private static final int MAX_SIZE = 1080;

    private ImageStorage() {
    }

    /** Saves a scaled-down JPEG copy of the image and returns its absolute path. */
    public static String saveImage(Context context, Uri uri) throws IOException {
        Bitmap bitmap = decodeScaled(context, uri);
        if (bitmap == null) {
            throw new IOException("Cannot read the selected image");
        }
        File dir = new File(context.getFilesDir(), "images");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Cannot create images folder");
        }
        File file = new File(dir, UUID.randomUUID().toString() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
        }
        return file.getAbsolutePath();
    }

    /** Deletes the image file of a removed task. */
    public static void deleteImage(@Nullable String path) {
        if (path != null) {
            File file = new File(path);
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
    }

    @Nullable
    private static Bitmap decodeScaled(Context context, Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sample = 1;
        while (bounds.outWidth / sample > MAX_SIZE || bounds.outHeight / sample > MAX_SIZE) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(in, null, opts);
        }
    }
}
