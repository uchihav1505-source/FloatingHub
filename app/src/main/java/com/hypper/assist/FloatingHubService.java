package com.hypper.assist;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Toast;

public class FloatingHubService extends Service {
    private WindowManager windowManager;
    private View hubView;
    private WindowManager.LayoutParams params;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        
        // Inflar o layout do hub
        hubView = getLayoutInflater().inflate(R.layout.floating_hub, null);

        // Configurações da Janela de Sobreposição [3][6]
        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 100;
        params.y = 100;

        // Lógica de Arrastar (Drag and Drop) [4][5]
        hubView.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(hubView, params);
                        return true;
                }
                return false;
            }
        });

        // Configuração dos botões internos
        Button btnToggle = hubView.findViewById(R.id.btn_toggle);
        btnToggle.setOnClickListener(v -> {
            Toast.makeText(this, "AimAssist Toggled!", Toast.LENGTH_SHORT).show();
        });

        windowManager.addView(hubView, params);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (hubView != null) windowManager.removeView(hubView);
    }
}
