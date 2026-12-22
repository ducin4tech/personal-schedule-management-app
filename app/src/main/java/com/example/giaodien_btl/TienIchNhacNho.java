package com.example.giaodien_btl;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/**
 * Tiện ích đặt lịch / hủy thông báo nhắc nhở thực hiện công việc,
 * dùng AlarmManager để bắn thông báo đúng giờ đã chọn dù app đang tắt.
 */
public class TienIchNhacNho {

    public static final String KENH_NHAC_NHO_ID = "kenh_nhac_nho_cong_viec";

    /** Tạo kênh thông báo (bắt buộc từ Android 8.0 trở lên). Gọi nhiều lần cũng an toàn. */
    public static void taoKenhThongBao(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null && manager.getNotificationChannel(KENH_NHAC_NHO_ID) == null) {
            NotificationChannel channel = new NotificationChannel(
                    KENH_NHAC_NHO_ID,
                    "Nhắc nhở công việc",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Thông báo nhắc nhở khi đến giờ thực hiện công việc");
            manager.createNotificationChannel(channel);
        }
    }

    /**
     * Đặt lịch báo thức để bắn thông báo vào đúng thời điểm thoiGianMillis.
     * taskId dùng làm mã yêu cầu (request code) để mỗi công việc có 1 lịch nhắc riêng.
     */
    /**
     * Kiểm tra app đã được cấp quyền đặt báo thức chính xác (Alarms & reminders) chưa.
     * Từ Android 12+ (API 31), đây là quyền đặc biệt phải cấp qua màn Settings của hệ thống,
     * không cấp được qua popup runtime như quyền thông báo.
     */
    public static boolean coQuyenDatBaoThucChinhXac(Context context) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) return true;
        AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
        return alarmManager != null && alarmManager.canScheduleExactAlarms();
    }

    /** Mở màn Settings hệ thống để người dùng tự cấp quyền "Alarms & reminders" cho app. */
    public static void moManHinhXinQuyenBaoThuc(Context context) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) return;
        Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
        intent.setData(android.net.Uri.parse("package:" + context.getPackageName()));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    @SuppressLint("MissingPermission")
    public static void datLichNhacNho(Context context, int taskId, String tieuDe, long thoiGianMillis) {
        if (thoiGianMillis <= System.currentTimeMillis()) return; // Giờ đã qua thì không đặt nữa

        AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
        if (alarmManager == null) return;

        if (!coQuyenDatBaoThucChinhXac(context)) {
            android.util.Log.w("TienIchNhacNho", "Chưa được cấp quyền Alarms & reminders, "
                    + "không thể đặt báo thức taskId=" + taskId);
            return;
        }

        PendingIntent pendingIntent = taoPendingIntent(context, taskId, tieuDe);

        android.util.Log.d("TienIchNhacNho", "Đặt nhắc nhở taskId=" + taskId
                + " lúc=" + new java.util.Date(thoiGianMillis)
                + " (hiện tại=" + new java.util.Date() + ")");

        // Dùng setAlarmClock() thay vì setExactAndAllowWhileIdle()/setAndAllowWhileIdle():
        // đây là cơ chế app Đồng hồ dùng để đặt báo thức, được hệ thống MIỄN HOÀN TOÀN
        // khỏi Doze/App Standby -> không bị trì hoãn dù đặt xa bao lâu, và không cần
        // xin thêm quyền "Báo thức & lời nhắc" như các API setExact khác.
        // Đổi lại, hệ thống sẽ hiện icon hình đồng hồ nhỏ trên thanh trạng thái khi có
        // báo thức đang chờ (giống app Đồng hồ), đây là hành vi chuẩn của Android.
        //
        // QUAN TRỌNG: từ Android 12+, "showIntent" của AlarmClockInfo BẮT BUỘC phải là
        // PendingIntent trỏ tới 1 Activity (không được là broadcast) - nếu không hệ thống
        // sẽ ném IllegalArgumentException ngay khi gọi setAlarmClock(). Vì vậy showIntent
        // và "operation" (thứ thực sự chạy khi báo thức tới giờ) phải là 2 PendingIntent khác nhau.
        Intent openAppIntent = new Intent(context, ManHinhChinhActivity.class);
        openAppIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent showIntent = PendingIntent.getActivity(
                context, taskId, openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        try {
            AlarmManager.AlarmClockInfo alarmClockInfo =
                    new AlarmManager.AlarmClockInfo(thoiGianMillis, showIntent);
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent);
        } catch (Exception e) {
            android.util.Log.e("TienIchNhacNho", "Không thể đặt báo thức", e);
        }
    }

    /** Hủy lịch nhắc nhở đã đặt cho 1 công việc (gọi khi xóa công việc, hoặc tắt nhắc nhở). */
    public static void huyNhacNho(Context context, int taskId) {
        AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
        if (alarmManager == null) return;
        alarmManager.cancel(taoPendingIntent(context, taskId, null));
    }

    private static PendingIntent taoPendingIntent(Context context, int taskId, String tieuDe) {
        Intent intent = new Intent(context, NhacNhoReceiver.class);
        intent.putExtra("taskId", taskId);
        intent.putExtra("tieuDe", tieuDe);
        return PendingIntent.getBroadcast(
                context, taskId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
