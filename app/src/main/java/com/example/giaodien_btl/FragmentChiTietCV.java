package com.example.giaodien_btl;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.giaodien_btl.databinding.LayoutChiTietCvBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FragmentChiTietCV extends Fragment {

    private LayoutChiTietCvBinding binding;
    private CongViec congViec;
    private AdapterGhiChu adapter;
    private AdapterSubTask adapterSubTask;
    private final List<GhiChu> originalNotes = new ArrayList<>();
    private final List<CongViecCon> subTasks = new ArrayList<>();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            congViec = (CongViec) getArguments().getSerializable("congViec");
        }
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = LayoutChiTietCvBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (congViec != null) {
            binding.textDetailTitle.setText(congViec.getTieuDe());
            binding.textDetailTime.setText("Thời gian: " + congViec.getThoiGian());
            binding.checkTaskStatus.setChecked(congViec.isDaHoanThanh());

            setupRecyclerView();
            setupSubTaskRecyclerView();
            taiDuLieuGhiChu();
            taiDuLieuSubTask();
            setupSearch();

            binding.checkTaskStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                congViec.setDaHoanThanh(isChecked);
                QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                    QuanLyDuLieu.getInstance(getContext()).dao().updateTask(congViec);
                });
            });

            binding.toolbarDetail.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_delete) {
                    confirmDelete();
                    return true;
                }
                return false;
            });

            binding.fabAddNote.setOnClickListener(v -> showAddNoteDialog());
            binding.btnAddSubtask.setOnClickListener(v -> showAddSubTaskDialog());
            binding.toolbarDetail.setNavigationOnClickListener(v -> requireActivity().onBackPressed());
        }
    }

    private void taiDuLieuSubTask() {
        QuanLyDuLieu.getInstance(getContext()).dao().getSubTasksLiveData(congViec.getId()).observe(getViewLifecycleOwner(), list -> {
            subTasks.clear();
            subTasks.addAll(list);
            adapterSubTask.notifyDataSetChanged();
        });
    }

    private void setupSubTaskRecyclerView() {
        adapterSubTask = new AdapterSubTask(subTasks, (subTask, isChecked) -> {
            subTask.setDaHoanThanh(isChecked);
            QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                QuanLyDuLieu.getInstance(getContext()).dao().updateSubTask(subTask);
            });
        });
        binding.recyclerViewSubtasks.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewSubtasks.setAdapter(adapterSubTask);
        // Tránh lỗi hiển thị chậm/không hiện item mới khi RecyclerView wrap_content
        // nằm lồng trong ScrollView (giống màn Thêm công việc)
        binding.recyclerViewSubtasks.setItemAnimator(null);
    }

    private void showAddSubTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Thêm công việc phụ");
        final EditText input = new EditText(requireContext());
        builder.setView(input);
        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String content = input.getText().toString().trim();
            if (!content.isEmpty()) {
                CongViecCon sub = new CongViecCon(congViec.getId(), content, false);
                QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                    QuanLyDuLieu.getInstance(getContext()).dao().insertSubTask(sub);
                });
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(getContext())
            .setTitle("Xóa công việc")
            .setMessage("Bạn có chắc chắn muốn xóa công việc này không?")
            .setPositiveButton("Xóa", (dialog, which) -> {
                TienIchNhacNho.huyNhacNho(requireContext().getApplicationContext(), congViec.getId());
                QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                    QuanLyDuLieu.getInstance(getContext()).dao().deleteTask(congViec);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Đã xóa công việc", Toast.LENGTH_SHORT).show();
                            requireActivity().onBackPressed();
                        });
                    }
                });
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void taiDuLieuGhiChu() {
        QuanLyDuLieu.getInstance(getContext()).dao().getNotesByTask(congViec.getId()).observe(getViewLifecycleOwner(), notes -> {
            originalNotes.clear();
            originalNotes.addAll(notes);
            adapter.filterList(originalNotes);
        });
    }

    private void setupRecyclerView() {
        adapter = new AdapterGhiChu(new ArrayList<>(), ghiChu -> {
            QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                QuanLyDuLieu.getInstance(getContext()).dao().deleteNote(ghiChu);
            });
        });
        binding.recyclerViewNotes.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewNotes.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.editSearchNotes.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterNotes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterNotes(String query) {
        List<GhiChu> filteredList = new ArrayList<>();
        for (GhiChu note : originalNotes) {
            if (note.getNoiDung().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(note);
            }
        }
        adapter.filterList(filteredList);
    }

    private void showAddNoteDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.layout_them_ghi_chu, null);
        
        EditText editContent = view.findViewById(R.id.edit_note_content);
        MaterialButton btnSave = view.findViewById(R.id.btn_save_note);

        btnSave.setOnClickListener(v -> {
            String content = editContent.getText().toString();
            if (!content.isEmpty()) {
                GhiChu newNote = new GhiChu(UUID.randomUUID().toString(), content, System.currentTimeMillis());
                newNote.setIdCongViec(congViec.getId());
                
                QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                    QuanLyDuLieu.getInstance(getContext()).dao().insertNote(newNote);
                });

                dialog.dismiss();
            }
        });

        dialog.setContentView(view);
        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}