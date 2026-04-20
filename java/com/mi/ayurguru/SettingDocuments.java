package com.mi.ayurguru;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class SettingDocuments extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private DocumentAdapter adapter;
    private List<File> documentList;
    private File storageDir;

    // Launcher to pick a file
    private final ActivityResultLauncher<String> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    saveFileToInternalStorage(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_documents);

        // Setup Views
        recyclerView = findViewById(R.id.recyclerDocuments);
        tvEmpty = findViewById(R.id.tvEmpty);
        ImageView btnBack = findViewById(R.id.btnBack);
        View fabAdd = findViewById(R.id.fabAdd);

        // Setup Storage Directory (Private to app)
        storageDir = new File(getFilesDir(), "documents");
        if (!storageDir.exists()) storageDir.mkdir();

        // Setup Recycler
        documentList = new ArrayList<>();
        adapter = new DocumentAdapter(documentList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadDocuments();

        // Listeners
        btnBack.setOnClickListener(v -> finish());
        fabAdd.setOnClickListener(v -> filePickerLauncher.launch("*/*")); // Allow all file types
    }

    private void loadDocuments() {
        documentList.clear();
        File[] files = storageDir.listFiles();
        if (files != null) {
            for (File file : files) {
                documentList.add(file);
            }
        }
        adapter.notifyDataSetChanged();
        toggleEmptyState();
    }

    private void toggleEmptyState() {
        if (documentList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    // --- File Operations ---

    private void saveFileToInternalStorage(Uri sourceUri) {
        try {
            // 1. Get original file name
            String fileName = getFileName(sourceUri);
            if (fileName == null) fileName = "doc_" + System.currentTimeMillis();

            // 2. Create destination file
            File destFile = new File(storageDir, fileName);

            // 3. Copy Stream
            InputStream is = getContentResolver().openInputStream(sourceUri);
            FileOutputStream fos = new FileOutputStream(destFile);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }

            is.close();
            fos.close();

            Toast.makeText(this, "Document Imported", Toast.LENGTH_SHORT).show();
            loadDocuments(); // Refresh list

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save file", Toast.LENGTH_SHORT).show();
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if(index >= 0) result = cursor.getString(index);
                }
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private void openDocument(File file) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);

            // Determine MIME type
            String mime = "*/*";
            String extension = MimeTypeMap.getFileExtensionFromUrl(Uri.fromFile(file).toString());
            if (extension != null) {
                mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase());
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No app found to open this file", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteDocument(File file) {
        if (file.delete()) {
            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            loadDocuments();
        } else {
            Toast.makeText(this, "Could not delete file", Toast.LENGTH_SHORT).show();
        }
    }

    // --- Adapter Class ---

    private class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.DocViewHolder> {
        private final List<File> files;

        public DocumentAdapter(List<File> files) {
            this.files = files;
        }

        @NonNull
        @Override
        public DocViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_document, parent, false);
            return new DocViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull DocViewHolder holder, int position) {
            File file = files.get(position);
            holder.tvName.setText(file.getName());

            // Click to open
            holder.itemView.setOnClickListener(v -> openDocument(file));

            // Click delete
            holder.btnDelete.setOnClickListener(v -> deleteDocument(file));
        }

        @Override
        public int getItemCount() {
            return files.size();
        }

        class DocViewHolder extends RecyclerView.ViewHolder {
            TextView tvName;
            ImageView btnDelete;

            public DocViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvDocName);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}