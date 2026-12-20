package com.example.virtualdietitian.fragments;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.adapters.MessageAdapter;
import com.example.virtualdietitian.database.DatabaseHelper;
import com.example.virtualdietitian.models.Message;
import com.example.virtualdietitian.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatFragment extends Fragment {

    private RecyclerView rvMessages;
    private EditText etMessage;
    private Button btnSend;
    private LinearLayout headerChat;
    private ImageButton btnChatBack;
    private TextView tvChatTitle;

    private DatabaseHelper dbHelper;
    private SessionManager session;
    private MessageAdapter adapter;
    private List<Message> messageList = new ArrayList<>();

    private int otherUserId = -1;
    private String otherUserName = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        session = new SessionManager(requireContext());

        if (getArguments() != null) {
            otherUserId = getArguments().getInt("otherUserId", -1);
            otherUserName = getArguments().getString("otherUserName", "");
        }

        rvMessages = view.findViewById(R.id.rvMessages);
        etMessage = view.findViewById(R.id.etMessage);
        btnSend = view.findViewById(R.id.btnSend);
        headerChat = view.findViewById(R.id.headerChat);
        btnChatBack = view.findViewById(R.id.btnChatBack);
        tvChatTitle = view.findViewById(R.id.tvChatTitle);

        // Логика отображения кнопки "Назад" для админа
        if ("admin".equals(session.getRole()) && otherUserId != -1) {
            headerChat.setVisibility(View.VISIBLE);
            tvChatTitle.setText("Чат: " + otherUserName);

            btnChatBack.setOnClickListener(v -> {
                // Возвращаемся к списку чатов
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.adminContainer, new AdminChatListFragment())
                        .commit();
            });
        }

        rvMessages.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MessageAdapter(messageList, session.getUserId());
        rvMessages.setAdapter(adapter);

        btnSend.setOnClickListener(v -> sendMessage());
        loadMessages();

        return view;
    }

    private int getAdminId() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM users WHERE role='admin' LIMIT 1", null);
        int id = -1;
        if (c.moveToFirst()) id = c.getInt(0);
        c.close();
        db.close();
        return id;
    }

    private void loadMessages() {
        messageList.clear();
        int myId = session.getUserId();

        if ("admin".equals(session.getRole()) && otherUserId == -1) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor c = db.rawQuery("SELECT id FROM users WHERE role='user' LIMIT 1", null);
            if (c.moveToFirst()) {
                otherUserId = c.getInt(0);
            }
            c.close();
            db.close();
        }

        if (!"admin".equals(session.getRole())) {
            otherUserId = getAdminId();
        }

        if (otherUserId == -1) return;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, senderId, receiverId, text, timestamp FROM messages " +
                        "WHERE (senderId=? AND receiverId=?) OR (senderId=? AND receiverId=?) ORDER BY timestamp ASC",
                new String[]{String.valueOf(myId), String.valueOf(otherUserId), String.valueOf(otherUserId), String.valueOf(myId)});

        if (c.moveToFirst()) {
            do {
                Message msg = new Message();
                msg.id = c.getInt(0);
                msg.senderId = c.getInt(1);
                msg.receiverId = c.getInt(2);
                msg.text = c.getString(3);
                msg.timestamp = c.getString(4);
                messageList.add(msg);
            } while (c.moveToNext());
        }
        c.close();

        // Автоматическое приветствие (только для пользователя при пустом чате)
        if (messageList.isEmpty() && !"admin".equals(session.getRole())) {
            String welcomeText = "Здравствуйте! Я ваш виртуальный диетолог. Чем я могу вам помочь сегодня?";
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

            android.content.ContentValues cv = new android.content.ContentValues();
            cv.put("senderId", otherUserId);
            cv.put("receiverId", myId);
            cv.put("text", welcomeText);
            cv.put("timestamp", timestamp);
            cv.put("isRead", 0);

            SQLiteDatabase dbWrite = dbHelper.getWritableDatabase();
            dbWrite.insert("messages", null, cv);
            dbWrite.close();

            loadMessages();
            return;
        }

        db.close();

        adapter.notifyDataSetChanged();
        if (!messageList.isEmpty()) {
            rvMessages.scrollToPosition(messageList.size() - 1);
        }
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        int myId = session.getUserId();
        if (otherUserId == -1) {
            Toast.makeText(requireContext(), "Собеседник не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put("senderId", myId);
        cv.put("receiverId", otherUserId);
        cv.put("text", text);
        cv.put("timestamp", timestamp);
        cv.put("isRead", 0);
        db.insert("messages", null, cv);
        db.close();

        etMessage.setText("");
        loadMessages();
    }
}