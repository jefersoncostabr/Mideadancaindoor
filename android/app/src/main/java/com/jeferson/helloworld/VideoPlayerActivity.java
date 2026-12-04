package com.jeferson.helloworld;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.UriPermission;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.DocumentsContract;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.VideoView;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class VideoPlayerActivity extends Activity {
    private static final String TAG = "OutdoorPlayer";
    private static final int FOLDER_REQUEST = 1;
    private static final String PREFERENCES = "outdoor_player";
    private static final String FOLDER_URI = "folder_uri";
    private final List<MediaFile> playlist = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable advanceImage = this::playNext;
    private CropVideoView videoView;
    private ImageView imageView;
    private PlaybackOrder playbackOrder;
    private long mediaSequence;
    private boolean playingVideo;
    private boolean showingImage;
    private boolean paused;
    private boolean ajustar;
    private long imageDurationMs = PlaylistConfig.DEFAULT_IMAGE_DURATION_MS;
    private long imageRemainingMs;
    private long imageStartedAt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        videoView = new CropVideoView(this);
        videoView.setBackgroundColor(Color.BLACK);
        FrameLayout container = new FrameLayout(this);
        container.setBackgroundColor(Color.BLACK);
        imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setVisibility(View.GONE);
        container.addView(imageView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        container.addView(videoView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER));
        setContentView(container);
        hideSystemBars();

        videoView.setOnPreparedListener(player -> videoView.setBackgroundColor(Color.TRANSPARENT));
        videoView.setOnCompletionListener(player -> {
            playbackOrder.recordSuccess();
            playNext();
        });
        videoView.setOnErrorListener((player, what, extra) -> {
            Log.e(TAG, "Erro ao reproduzir vídeo: " + what + ", " + extra);
            Toast.makeText(this, "Não foi possível reproduzir um dos vídeos.", Toast.LENGTH_LONG).show();
            playbackOrder.recordFailure();
            playNext();
            return true;
        });

        String savedUri = getSharedPreferences(PREFERENCES, MODE_PRIVATE).getString(FOLDER_URI, null);
        Uri folder = savedUri == null ? null : Uri.parse(savedUri);
        if (folder != null && hasFolderPermission(folder)) {
            loadMedia(folder);
        } else {
            chooseFolder();
        }
    }

    private boolean hasFolderPermission(Uri folder) {
        for (UriPermission permission : getContentResolver().getPersistedUriPermissions()) {
            if (permission.isReadPermission() && permission.getUri().equals(folder)) {
                return true;
            }
        }
        return false;
    }

    private void chooseFolder() {
        Toast.makeText(this, "Selecione a pasta Outdoor Livre no armazenamento principal.", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI,
            DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Outdoor Livre"));
        startActivityForResult(intent, FOLDER_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != FOLDER_REQUEST) {
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            showMessageAndFinish("Selecione a pasta Outdoor Livre para reproduzir os arquivos.");
            return;
        }
        Uri folder = data.getData();
        if (!"com.android.externalstorage.documents".equals(folder.getAuthority())
            || !"primary:Outdoor Livre".equalsIgnoreCase(DocumentsContract.getTreeDocumentId(folder))) {
            showMessageAndFinish("Selecione Outdoor Livre diretamente no armazenamento principal.");
            return;
        }
        try {
            getContentResolver().takePersistableUriPermission(folder, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException error) {
            Log.e(TAG, "Não foi possível manter o acesso à pasta", error);
            showMessageAndFinish("Não foi possível obter acesso à pasta Outdoor Livre.");
            return;
        }
        getSharedPreferences(PREFERENCES, MODE_PRIVATE).edit().putString(FOLDER_URI, folder.toString()).apply();
        loadMedia(folder);
    }

    private void loadMedia(Uri folder) {
        new Thread(() -> {
            List<MediaFile> found = new ArrayList<>();
            try {
                Uri configFile = null;
                Uri orderFile = null;
                Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(
                    folder, DocumentsContract.getTreeDocumentId(folder));
                try (Cursor cursor = getContentResolver().query(children, new String[] {
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE
                }, null, null, null)) {
                    if (cursor == null) {
                        throw new IllegalStateException("A consulta à pasta não retornou resultados.");
                    }
                    while (cursor.moveToNext()) {
                        String name = cursor.getString(1);
                        String mime = cursor.getString(2);
                        if ("config.json".equals(name) && !DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                            configFile = DocumentsContract.buildDocumentUriUsingTree(folder, cursor.getString(0));
                            continue;
                        }
                        if ("ordenacaomidea.json".equals(name) && !DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                            orderFile = DocumentsContract.buildDocumentUriUsingTree(folder, cursor.getString(0));
                            continue;
                        }
                        MediaType type = mediaType(name, mime);
                        if (type != MediaType.OTHER) {
                            Uri uri = DocumentsContract.buildDocumentUriUsingTree(folder, cursor.getString(0));
                            found.add(new MediaFile(name, uri, type));
                        }
                    }
                }
                PlaylistConfig config = new PlaylistConfig(true, false);
                if (configFile != null) {
                    try (InputStream input = openConfigFile(configFile)) {
                        config = PlaylistConfig.readConfig(input);
                    } catch (IOException error) {
                        Log.w(TAG, "config.json inválido; usando configurações padrão: " + error.getMessage(), error);
                    }
                }
                Map<String, Long> order = Collections.emptyMap();
                if (orderFile != null) {
                    try (InputStream input = openConfigFile(orderFile)) {
                        order = PlaylistConfig.readOrder(input);
                    } catch (IOException error) {
                        throw new IOException("Erro em ordenacaomidea.json: " + error.getMessage(), error);
                    }
                }
                Set<String> mediaNames = new HashSet<>();
                for (MediaFile media : found) {
                    mediaNames.add(media.name);
                }
                for (String name : order.keySet()) {
                    if (!mediaNames.contains(name)) {
                        Log.w(TAG, "Arquivo em ordenacaomidea.json não encontrado; entrada ignorada: " + name);
                    }
                }
                Map<String, Long> mediaOrder = order;
                found.sort((left, right) -> PlaylistConfig.compareNames(left.name, right.name, mediaOrder));
                boolean looping = config.looping;
                boolean configuredAjustar = config.ajustar;
                long configuredImageDurationMs = config.imageDurationMs;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    if (found.isEmpty()) {
                        showMessageAndFinish("Nenhum vídeo ou imagem encontrado em Armazenamento principal/Outdoor Livre.");
                    } else {
                        ajustar = configuredAjustar;
                        imageView.setScaleType(ajustar ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
                        videoView.setCenterCrop(ajustar);
                        imageDurationMs = configuredImageDurationMs;
                        playlist.addAll(found);
                        playbackOrder = new PlaybackOrder(playlist.size(), looping);
                        playNext();
                    }
                });
            } catch (IOException error) {
                Log.e(TAG, "Erro nos arquivos de configuração", error);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        showMessageAndFinish(error.getMessage());
                    }
                });
            } catch (RuntimeException error) {
                Log.e(TAG, "Erro ao consultar a pasta de mídias", error);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        showMessageAndFinish("Não foi possível consultar os arquivos da pasta Outdoor Livre.");
                    }
                });
            }
        }).start();
    }

    private InputStream openConfigFile(Uri uri) throws IOException {
        InputStream input = getContentResolver().openInputStream(uri);
        if (input == null) {
            throw new IOException("Não foi possível abrir o arquivo.");
        }
        return input;
    }

    enum MediaType { VIDEO, IMAGE, OTHER }

    static int[] cropVideoSize(int width, int height, int viewportWidth, int viewportHeight) {
        double scale = Math.max((double) viewportWidth / width, (double) viewportHeight / height);
        return new int[] { (int) Math.ceil(width * scale), (int) Math.ceil(height * scale) };
    }

    private static class CropVideoView extends VideoView {
        private boolean centerCrop;

        CropVideoView(Context context) {
            super(context);
        }

        void setCenterCrop(boolean centerCrop) {
            this.centerCrop = centerCrop;
            requestLayout();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            int width = getMeasuredWidth();
            int height = getMeasuredHeight();
            int viewportWidth = MeasureSpec.getSize(widthMeasureSpec);
            int viewportHeight = MeasureSpec.getSize(heightMeasureSpec);
            if (centerCrop && width > 0 && height > 0 && viewportWidth > 0 && viewportHeight > 0) {
                int[] size = cropVideoSize(width, height, viewportWidth, viewportHeight);
                setMeasuredDimension(size[0], size[1]);
            }
        }
    }

    static class PlaybackOrder {
        private final int size;
        private final boolean looping;
        private int nextIndex;
        private int consecutiveFailures;

        PlaybackOrder(int size, boolean looping) {
            if (size <= 0) {
                throw new IllegalArgumentException("A playlist não pode estar vazia.");
            }
            this.size = size;
            this.looping = looping;
        }

        int next() {
            if (consecutiveFailures >= size) {
                return -2;
            }
            if (nextIndex == size) {
                if (!looping) {
                    return -1;
                }
                nextIndex = 0;
            }
            return nextIndex++;
        }

        void recordSuccess() {
            consecutiveFailures = 0;
        }

        void recordFailure() {
            consecutiveFailures++;
        }
    }

    static MediaType mediaType(String name, String mime) {
        if (name == null || DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
            return MediaType.OTHER;
        }
        if (mime != null && mime.startsWith("video/")) {
            return MediaType.VIDEO;
        }
        if (mime != null && mime.startsWith("image/")) {
            return MediaType.IMAGE;
        }
        String lowerName = name.toLowerCase(Locale.ROOT);
        if (lowerName.endsWith(".mp4")) {
            return MediaType.VIDEO;
        }
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png")
            || lowerName.endsWith(".webp") || lowerName.endsWith(".gif") || lowerName.endsWith(".bmp")
            || lowerName.endsWith(".heic") || lowerName.endsWith(".heif") || lowerName.endsWith(".avif")) {
            return MediaType.IMAGE;
        }
        return MediaType.OTHER;
    }

    private static class MediaFile {
        final String name;
        final Uri uri;
        final MediaType type;

        MediaFile(String name, Uri uri, MediaType type) {
            this.name = name;
            this.uri = uri;
            this.type = type;
        }
    }

    private void playNext() {
        handler.removeCallbacks(advanceImage);
        showingImage = false;
        imageView.setImageDrawable(null);
        imageView.setVisibility(View.GONE);
        if (playingVideo) {
            videoView.stopPlayback();
            playingVideo = false;
        }
        int index = playbackOrder.next();
        if (index == -1) {
            finish();
            return;
        }
        if (index == -2) {
            showMessageAndFinish("Não foi possível reproduzir nenhum arquivo da playlist.");
            return;
        }
        MediaFile media = playlist.get(index);
        long sequence = ++mediaSequence;
        if (media.type == MediaType.VIDEO) {
            videoView.setVisibility(View.VISIBLE);
            videoView.setBackgroundColor(Color.BLACK);
            videoView.setVideoURI(media.uri);
            playingVideo = true;
            if (!paused) {
                videoView.start();
            }
        } else {
            videoView.setVisibility(View.GONE);
            loadImage(media.uri, sequence);
        }
    }

    private void loadImage(Uri uri, long sequence) {
        int width = Math.max(1, getResources().getDisplayMetrics().widthPixels);
        int height = Math.max(1, getResources().getDisplayMetrics().heightPixels);
        new Thread(() -> {
            try {
                Bitmap bitmap = decodeImage(uri, width, height);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed() || mediaSequence != sequence) {
                        bitmap.recycle();
                        return;
                    }
                    imageView.setImageBitmap(bitmap);
                    imageView.setVisibility(View.VISIBLE);
                    playbackOrder.recordSuccess();
                    showingImage = true;
                    imageRemainingMs = imageDurationMs;
                    if (!paused) {
                        scheduleImageAdvance();
                    }
                });
            } catch (IOException | RuntimeException error) {
                Log.e(TAG, "Erro ao abrir imagem", error);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed() && mediaSequence == sequence) {
                        Toast.makeText(this, "Não foi possível abrir uma das imagens.", Toast.LENGTH_LONG).show();
                        playbackOrder.recordFailure();
                        playNext();
                    }
                });
            }
        }).start();
    }

    private Bitmap decodeImage(Uri uri, int width, int height) throws IOException {
        if (Build.VERSION.SDK_INT >= 28) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), uri),
                (decoder, info, source) -> {
                    int imageWidth = info.getSize().getWidth();
                    int imageHeight = info.getSize().getHeight();
                    float widthScale = (float) width / imageWidth;
                    float heightScale = (float) height / imageHeight;
                    float scale = Math.min(1f, ajustar ? Math.max(widthScale, heightScale)
                        : Math.min(widthScale, heightScale));
                    decoder.setTargetSize(Math.max(1, Math.round(imageWidth * scale)),
                        Math.max(1, Math.round(imageHeight * scale)));
                });
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(stream, null, options);
        }
        if (options.outWidth <= 0 || options.outHeight <= 0) {
            throw new IOException("Formato de imagem inválido ou não suportado.");
        }
        options.inSampleSize = 1;
        while (ajustar
            ? options.outWidth / (options.inSampleSize * 2) >= Math.max(width, height)
                && options.outHeight / (options.inSampleSize * 2) >= Math.max(width, height)
            : options.outWidth / (options.inSampleSize * 2) >= width
                || options.outHeight / (options.inSampleSize * 2) >= height) {
            options.inSampleSize *= 2;
        }
        options.inJustDecodeBounds = false;
        Bitmap bitmap;
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            bitmap = BitmapFactory.decodeStream(stream, null, options);
        }
        if (bitmap == null) {
            throw new IOException("Não foi possível decodificar a imagem.");
        }
        if (!"image/jpeg".equalsIgnoreCase(options.outMimeType)) {
            return bitmap;
        }
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            int orientation = new ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            Matrix matrix = new Matrix();
            switch (orientation) {
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL: matrix.setScale(-1, 1); break;
                case ExifInterface.ORIENTATION_ROTATE_180: matrix.setRotate(180); break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL: matrix.setScale(1, -1); break;
                case ExifInterface.ORIENTATION_TRANSPOSE: matrix.setRotate(90); matrix.postScale(-1, 1); break;
                case ExifInterface.ORIENTATION_ROTATE_90: matrix.setRotate(90); break;
                case ExifInterface.ORIENTATION_TRANSVERSE: matrix.setRotate(270); matrix.postScale(-1, 1); break;
                case ExifInterface.ORIENTATION_ROTATE_270: matrix.setRotate(270); break;
                default: return bitmap;
            }
            Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            if (rotated != bitmap) {
                bitmap.recycle();
            }
            return rotated;
        }
    }

    private void scheduleImageAdvance() {
        imageStartedAt = SystemClock.uptimeMillis();
        handler.postDelayed(advanceImage, imageRemainingMs);
    }

    private void showMessageAndFinish(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        paused = true;
        if (playingVideo) {
            videoView.pause();
        }
        if (showingImage) {
            handler.removeCallbacks(advanceImage);
            imageRemainingMs = Math.max(0, imageRemainingMs - (SystemClock.uptimeMillis() - imageStartedAt));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        paused = false;
        if (playingVideo) {
            videoView.start();
        }
        if (showingImage) {
            scheduleImageAdvance();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(advanceImage);
        videoView.stopPlayback();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
}
