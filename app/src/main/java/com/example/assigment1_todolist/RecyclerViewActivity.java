package com.example.assigment1_todolist;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.assigment1_todolist.classes.Item;
import com.example.assigment1_todolist.classes.ItemAdapter;

import java.util.ArrayList;
import java.util.List;

public class RecyclerViewActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ItemAdapter adapter;
    private List<Item> itemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycler_view);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        itemList = new ArrayList<>();
        itemList.add(new Item("Item 1", R.mipmap.ic_launcher));
        itemList.add(new Item("Item 2", R.mipmap.ic_launcher));
        itemList.add(new Item("Item 3", R.mipmap.ic_launcher));

        adapter = new ItemAdapter(itemList);
        recyclerView.setAdapter(adapter);
        // Set click listener for items
        adapter.setOnClickListener(position ->  {
            Toast.makeText(this, "Click on: " + itemList.get(position).getName(), Toast.LENGTH_SHORT).show();
        });
    }
}