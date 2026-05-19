package com.cookandroid.robotinspector.db;

import android.content.Context;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import android.database.sqlite.SQLiteOpenHelper;

import com.cookandroid.robotinspector.model.Robot;

import java.io.File;

import java.io.FileOutputStream;

import java.io.IOException;

import java.io.InputStream;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class RobotDBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "robots.db";
    private static final int DB_VERSION = 1;
    private final Context context;
    public RobotDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
        // 생성자에서 assets → 내부 저장소 복사 시도
        copyDatabaseFromAssets();
    }
    public List<Robot> getAllRobots() {
        List<Robot> list = new ArrayList<>();
        SQLiteDatabase sqlDB = this.getReadableDatabase();
        Cursor cursor;
        cursor = sqlDB.rawQuery("SELECT * FROM robots;", null);
        android.util.Log.i("로봇DB", "SELECT * FROM robots — 행 수=" + cursor.getCount());
        // TODO: while 루프 안에서 Cursor의 각 컬럼을 읽어 Robot 객체로 만들고 list에 add
        // 컬럼 순서: 0=id, 1=name, 2=status, 3=battery, 4=latitude, 5=longitude, 6=last_inspected
        while (cursor.moveToNext()) {
            Robot robot = new Robot();
            robot.setId(cursor.getInt(0));
            robot.setName(cursor.getString(1));
            robot.setStatus(cursor.getString(2));
            robot.setBattery(cursor.getInt(3));
            robot.setLatitude(cursor.getDouble(4));
            robot.setLongitude(cursor.getDouble(5));
            list.add(robot);

            android.util.Log.d("로봇DB", "로드: " + robot.getName() + " (" + robot.getStatus() + ")");
        }
        cursor.close();
        sqlDB.close();
        return list;
    }


    // TODO ①: assets/databases/robots.db 를 내부 저장소로 복사
    private void copyDatabaseFromAssets() {
        File dbFile = context.getDatabasePath(DB_NAME);
        if (dbFile.exists()) {
            android.util.Log.i("로봇DB", "DB 이미 존재 — 복사 생략: " + dbFile.getPath());
            return;
        }
        dbFile.getParentFile().mkdirs();
        try (InputStream is = context.getAssets().open("databases/" + DB_NAME);
             OutputStream os = new FileOutputStream(dbFile)) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = is.read(buf)) > 0) {
                os.write(buf, 0, len);
            }
            android.util.Log.i("로봇DB", "assets → " + dbFile.getPath() + " 복사 완료");
        } catch (IOException e) {
            android.util.Log.e("로봇DB", "DB 복사 실패", e);

        }

    }

    @Override

    public void onCreate(SQLiteDatabase db) {
        // assets에서 미리 만든 DB를 사용하므로 비워둡니다.
        // (이 메서드는 DB 파일이 존재하지 않을 때만 호출되는데, 우리는 항상 복사 후 열기 때문에 사실상 호출되지 않습니다)
        android.util.Log.w("로봇DB", "onCreate() 호출됨 — assets 복사가 실패했을 가능성");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 버전 업그레이드 시 처리 (이번 실습에서는 생략)
    }

    public void insertInspection(int robotId, String memo) {
        SQLiteDatabase sqlDB = this.getWritableDatabase();
        // 현재 날짜·시간 문자열 생성
        String createdAt = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
                .format(new java.util.Date());
        // TODO: INSERT INTO inspections VALUES (NULL, robotId, '메모', '날짜시간')
        // 힌트: Project12_2의 btnInsert와 동일한 문자열 연결 패턴
        String sql = "INSERT INTO inspections VALUES (NULL, "
                + robotId + ", '"
                + memo + "', '"
                + createdAt + "');";
        android.util.Log.d("로봇DB", "INSERT 실행: " + sql);
        sqlDB.execSQL(sql);
        android.util.Log.i("로봇DB", "점검 메모 저장 완료 (robotId=" + robotId + ")");
        sqlDB.close();
    }

    public List<Robot> getLowBatteryRobots(int threshold) {
        List<Robot> list = new ArrayList<>();
        SQLiteDatabase sqlDB = this.getReadableDatabase();
        Cursor cursor = sqlDB.rawQuery(
                "SELECT * FROM robots WHERE battery < " + threshold + ";", null);
        android.util.Log.i("로봇DB", "배터리 < " + threshold + "% 조회 — " + cursor.getCount() + "건");
        while (cursor.moveToNext()) {
            Robot r = new Robot();
            r.setName(cursor.getString(1));
            r.setBattery(cursor.getInt(3));
            list.add(r);
        }
        cursor.close();
        sqlDB.close();
        return list;
    }
    // getAllRobots(), insertInspection(), getLowBatteryRobots() 메서드는 아래 추가
}
