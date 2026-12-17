package ru.novsu.studyavka.ui.common;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.ui.login.LoginActivity;
import ru.novsu.studyavka.util.Session;

/**
 * Общий родитель всех экранов после входа.
 * Если пользователь не вошёл (например, система перезапустила приложение), открывает экран входа.
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = Session.user();
        if (user == null) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    /** true, если экран закрывается из-за отсутствия входа. */
    protected boolean noUser() {
        return user == null;
    }

    protected void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}
