package local.pd5011.rotationfix;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class MainHook implements IXposedHookLoadPackage {
    private static final String TAG = "PD5011RotFix: ";
    private static final String TARGET_CLASS =
            "com.android.server.wm.WindowOrientationListener$OrientationSensorJudge";

    private static volatile int sLogged = 0;

    private static int readDisplayOffset() {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Method get = sp.getMethod("get", String.class, String.class);
            String val = (String) get.invoke(
                    null, "ro.surface_flinger.primary_display_orientation", "ORIENTATION_0");
            if ("ORIENTATION_90".equals(val)) return 3;   // -90 deg mod 4
            if ("ORIENTATION_180".equals(val)) return 2;  // 180 deg mod 4
            if ("ORIENTATION_270".equals(val)) return 1;  // +90 deg mod 4
        } catch (Throwable t) {
            if (sLogged < 5) {
                sLogged++;
                XposedBridge.log(TAG + "readProp err: " + t);
            }
        }
        return 0;
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"android".equals(lpparam.packageName)) return;
        try {
            Class<?> judgeCls = XposedHelpers.findClass(TARGET_CLASS, lpparam.classLoader);
            Class<?> eventCls = XposedHelpers.findClass(
                    "android.hardware.SensorEvent", lpparam.classLoader);
            final Field valuesField = eventCls.getField("values");
            final int offset = readDisplayOffset();
            XposedBridge.log(TAG + "hooked " + TARGET_CLASS + " offset=" + offset);
            XposedHelpers.findAndHookMethod(
                    judgeCls,
                    "onSensorChanged",
                    eventCls,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            int off = readDisplayOffset();
                            if (off == 0) return;
                            Object ev = param.args[0];
                            if (ev == null) return;
                            float[] values = (float[]) valuesField.get(ev);
                            if (values == null || values.length == 0) return;
                            int r = Math.round(values[0]);
                            if (r < 0 || r > 3) return;
                            int nr = (r + off) & 3;
                            values[0] = (float) nr;
                            if (sLogged < 8) {
                                sLogged++;
                                XposedBridge.log(TAG + "sensor " + r + " -> " + nr + " (off=" + off + ")");
                            }
                        }
                    });
        } catch (Throwable t) {
            XposedBridge.log(TAG + "init failed: " + t);
        }
    }
}
