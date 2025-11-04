package com.example.practicaexamen;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AccelerometerFragment extends Fragment implements SensorEventListener {

	public interface MotionEventsHandler {
		void onMotionStateChanged(boolean isMoving);
	}

	private SensorManager sensorManager;
	private Sensor accelerometerSensor;
	private TextView textX;
	private TextView textY;
	private TextView textZ;
	private MotionEventsHandler motionEventsHandler;
	private boolean lastMovingState = false;
	private long lastNotifyElapsedMs = 0L;
	private static final float MOVING_THRESHOLD = 1.5f; // más sensible para caminar
	private static final long MOVING_HOLD_MS = 1200L; // mantener estado de movimiento tras última aceleración
	private long lastMovementAtMs = 0L;

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
		View root = inflater.inflate(R.layout.fragment_acelerometro, container, false);
		textX = root.findViewById(R.id.text_x);
		textY = root.findViewById(R.id.text_y);
		textZ = root.findViewById(R.id.text_z);
		return root;
	}

	@Override
	public void onAttach(@NonNull Context context) {
		super.onAttach(context);
		sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
		if (sensorManager != null) {
			accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
		}
		if (context instanceof MotionEventsHandler) {
			motionEventsHandler = (MotionEventsHandler) context;
		}
	}

	@Override
	public void onResume() {
		super.onResume();
		if (accelerometerSensor != null) {
			sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_UI);
		}
	}

	@Override
	public void onPause() {
		super.onPause();
		sensorManager.unregisterListener(this);
	}

	@Override
	public void onSensorChanged(SensorEvent event) {
		if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;

		float x = event.values[0];
		float y = event.values[1];
		float z = event.values[2];

		if (textX != null) textX.setText(getString(R.string.accelerometer_label_x) + " " + String.format(java.util.Locale.getDefault(), "%.2f", x));
		if (textY != null) textY.setText(getString(R.string.accelerometer_label_y) + " " + String.format(java.util.Locale.getDefault(), "%.2f", y));
		if (textZ != null) textZ.setText(getString(R.string.accelerometer_label_z) + " " + String.format(java.util.Locale.getDefault(), "%.2f", z));

		float magnitude = (float) Math.sqrt(x * x + y * y + z * z);
		float linearAccelerationApprox = Math.abs(magnitude - SensorManager.GRAVITY_EARTH);

		long now = android.os.SystemClock.elapsedRealtime();
		if (linearAccelerationApprox > MOVING_THRESHOLD) {
			lastMovementAtMs = now;
		}
		boolean isMoving = (lastMovementAtMs != 0L) && (now - lastMovementAtMs < MOVING_HOLD_MS);
		if (motionEventsHandler != null && (isMoving != lastMovingState || now - lastNotifyElapsedMs > 500)) {
			lastMovingState = isMoving;
			lastNotifyElapsedMs = now;
			motionEventsHandler.onMotionStateChanged(isMoving);
		}
	}

	@Override
	public void onAccuracyChanged(Sensor sensor, int accuracy) {
		// No-op
	}
}


