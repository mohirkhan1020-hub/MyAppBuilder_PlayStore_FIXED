package com.myappbuilder.ui.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.myappbuilder.databinding.FragmentSupportBinding;

public class SupportFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentSupportBinding b = FragmentSupportBinding.inflate(i, c, false);
        b.btnSupSend.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Support ticket submitted!", Toast.LENGTH_SHORT).show();
            b.etSupSubject.setText("");
            b.etSupMsg.setText("");
        });
        b.btnSupMailto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@myappbuilder.dev"));
            startActivity(Intent.createChooser(intent, "Send Email"));
        });
        return b.getRoot();
    }
}
