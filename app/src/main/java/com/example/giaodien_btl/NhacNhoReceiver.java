package com.example.giaodien_btl;

import android.Manifest;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

/** Nhận báo thức từ AlarmManager và hiển thị thông báo nhắc nhở công việc. */
public class NhacNhoReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        int taskId = intent.getIntExtra("taskId", 0);
        String tieuDe = intent.getStringExtra("tieuDe");
        if (tieuDe == null || tieuDe.isEmpty()) tieuDe = "Công việc của bạn";

        android.util.Log.d("NhacNhoReceiver", "Nhận báo thức taskId=" + taskId
                + " vào lúc=" + new java.util.Date());

        TienIchNhacNho.taoKenhThongBao(context);

        Intent openIntent = new Intent(context, ManHinhChinhActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context, taskId, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, TienIchNhacNho.KENH_NHAC_NHO_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("Đến giờ thực hiện công việc")
                .setContentText(tieuDe)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            // Người dùng chưa cấp quyền hiển thị thông báo -> không thể bắn được, bỏ qua an toàn.
            return;
        }

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(taskId, builder.build());
        }
    }
}
