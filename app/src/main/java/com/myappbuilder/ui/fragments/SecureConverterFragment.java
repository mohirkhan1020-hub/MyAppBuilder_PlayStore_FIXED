package com.myappbuilder.ui.fragments;

import android.content.*;
import android.os.Bundle;
import android.util.Base64;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.myappbuilder.databinding.FragmentSecureConverterBinding;
import java.nio.charset.StandardCharsets;

public class SecureConverterFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentSecureConverterBinding b = FragmentSecureConverterBinding.inflate(i, c, false);

        b.btnSecConvert.setOnClickListener(v -> {
            String raw = b.etSecInput.getText().toString();
            String encoded = Base64.encodeToString(raw.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
            b.etSecOutput.setText("<script>document.write(decodeURIComponent(escape(atob('" + encoded + "'))));</script>");
        });

        b.btnSecCopy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("protected_html", b.etSecOutput.getText().toString()));
            Toast.makeText(getContext(), "Copied protected code!", Toast.LENGTH_SHORT).show();
        });

        b.btnSecClear.setOnClickListener(v -> { b.etSecInput.setText(""); b.etSecOutput.setText(""); });
        return b.getRoot();
    }
}
