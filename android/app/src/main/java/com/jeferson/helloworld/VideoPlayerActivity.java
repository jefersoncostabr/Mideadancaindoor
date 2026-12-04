package com.jeferson.helloworld;

import android.app.Activity;
import android.content.Intent;
import android.content.UriPermission;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.widget.VideoView;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class VideoPlayerActivity extends Activity {
    private static final String TAG = "OutdoorPlayer";
    private static final int FOLDER_REQUEST = 1;
    private static final String PREFERENCES = "outdoor_player";
    private static final String FOLDER_URI = "folder_uri";
    private final List<Uri> videos = new ArrayList<>();
    private VideoView videoView;
    private int currentVideo;
    private boolean playbackStarted;
    private boolean paused;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        videoView = new VideoView(this);
        videoView.setBackgroundColor(Color.BLACK);
        FrameLayout container = new FrameLayout(this);
        container.setBackgroundColor(Color.BLACK);
        container.addView(videoView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER));
        setContentView(container);
        hideSystemBars();

        videoView.setOnPreparedListener(player -> videoView.setBackgroundColor(Color.TRANSPARENT));
        videoView.setOnCompletionListener(player -> playNext());
        videoView.setOnErrorListener((player, what, extra) -> {
            Log.e(TAG, "Erro ao reproduzir vídeo: " + what + ", " + extra);
            Toast.makeText(this, "Não foi possível reproduzir um dos vídeos.", Toast.LENGTH_LONG).show();
            playNext();
            return true;
        });

        String savedUri = getSharedPreferences(PREFERENCES, MODE_PRIVATE).getString(FOLDER_URI, null);
        Uri folder = savedUri == null ? null : Uri.parse(savedUri);
        if (folder != null && hasFolderPermission(folder)) {
            loadVideos(folder);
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
            showMessageAndFinish("Selecione a pasta Outdoor Livre para reproduzir os vídeos.");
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
        loadVideos(folder);
    }

    private void loadVideos(Uri folder) {
        new Thread(() -> {
            List<VideoFile> found = new ArrayList<>();
            try {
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
                        if (name != null && mime != null && !DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)
                            && (mime.startsWith("video/") || name.toLowerCase(Locale.ROOT).endsWith(".mp4"))) {
                            Uri video = DocumentsContract.buildDocumentUriUsingTree(folder, cursor.getString(0));
                            found.add(new VideoFile(name, video));
                        }
                    }
                }
                found.sort(Comparator.comparing(video -> video.name, String.CASE_INSENSITIVE_ORDER));
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    if (found.isEmpty()) {
                        showMessageAndFinish("Nenhum vídeo encontrado em Armazenamento principal/Outdoor Livre.");
                    } else {
                        for (VideoFile video : found) {
                            videos.add(video.uri);
                        }
                        playNext();
                    }
                });
            } catch (RuntimeException error) {
                Log.e(TAG, "Erro ao consultar a pasta de vídeos", error);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        showMessageAndFinish("Não foi possível consultar os vídeos da pasta Outdoor Livre.");
                    }
                });
            }
        }).start();
    }

    private static class VideoFile {
        final String name;
        final Uri uri;

        VideoFile(String name, Uri uri) {
            this.name = name;
            this.uri = uri;
        }
    }

    private void playNext() {
        if (currentVideo >= videos.size()) {
            finish();
            return;
        }
        videoView.setBackgroundColor(Color.BLACK);
        videoView.setVideoURI(videos.get(currentVideo++));
        playbackStarted = true;
        if (!paused) {
            videoView.start();
        }
    }

    private void showMessageAndFinish(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        paused = true;
        if (playbackStarted) {
            videoView.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        paused = false;
        if (playbackStarted) {
            videoView.start();
        }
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
