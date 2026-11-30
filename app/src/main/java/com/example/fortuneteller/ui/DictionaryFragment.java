package com.example.fortuneteller.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fortuneteller.R;
import com.example.fortuneteller.db.FortuneRepository;
import com.example.fortuneteller.model.Hexagram;

import java.util.ArrayList;
import java.util.List;

public class DictionaryFragment extends Fragment implements DictionaryAdapter.OnHexagramClickListener {

    private EditText etSearch;
    private RecyclerView rvDictionary;
    private DictionaryAdapter adapter;
    private FortuneRepository repository;
    private List<Hexagram> allHexagrams = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_dictionary, container, false);
        repository = new FortuneRepository(requireContext());

        etSearch = root.findViewById(R.id.et_dict_search);
        rvDictionary = root.findViewById(R.id.rv_dictionary);

        rvDictionary.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DictionaryAdapter(this);
        rvDictionary.setAdapter(adapter);

        allHexagrams = repository.getAllHexagrams();
        adapter.setHexagrams(allHexagrams);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterHexagrams(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        return root;
    }

    private void filterHexagrams(String query) {
        if (query == null || query.trim().isEmpty()) {
            adapter.setHexagrams(allHexagrams);
            return;
        }
        String q = query.trim().toLowerCase();
        List<Hexagram> filtered = new ArrayList<>();
        for (Hexagram h : allHexagrams) {
            if (h.getName().toLowerCase().contains(q) || h.getBinaryCode().contains(q)) {
                filtered.add(h);
            }
        }
        adapter.setHexagrams(filtered);
    }

    @Override
    public void onHexagramClick(Hexagram hexagram) {
        String info = "第 " + hexagram.getSequenceNumber() + " 卦：" + hexagram.getName() + "\n" +
                     "上卦：" + hexagram.getUpperTrigramName() + " ｜ 下卦：" + hexagram.getLowerTrigramName() + "\n" +
                     "卦宮屬性：" + hexagram.getPalaceElement() + "宮";

        new AlertDialog.Builder(requireContext())
            .setTitle(hexagram.getName())
            .setMessage(info)
            .setPositiveButton("確定", null)
            .show();
    }
}
