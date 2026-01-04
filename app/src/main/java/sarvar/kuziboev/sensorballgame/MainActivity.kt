package sarvar.kuziboev.sensorballgame

import android.content.res.Resources.getSystem
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import sarvar.kuziboev.sensorballgame.databinding.ActivityMainBinding
import kotlin.math.abs
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {
	private lateinit var binding: ActivityMainBinding
	private val sensorManager by lazy { getSystemService(SENSOR_SERVICE)  as SensorManager}
	private val sensor by lazy { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }



	private val listener = object : SensorEventListener{
		override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

		}

		override fun onSensorChanged(event: SensorEvent) {
			binding.ball.x -= 5 * event.values[0]
			binding.ball.y += 5 * event.values[1]

			if (binding.ball.x < 0) binding.ball.x = 0f
			if (binding.ball.y < 0) binding.ball.y = 0f
			if (binding.ball.x + binding.ball.width > binding.root.width)
				binding.ball.x = (binding.root.width - binding.ball.width).toFloat()
			if (binding.ball.y + binding.ball.height > binding.root.height)
				binding.ball.y = (binding.root.height - binding.ball.height).toFloat()

			val ballLeft = binding.ball.x
			val ballRight = binding.ball.x + binding.ball.width
			val ballTop = binding.ball.y
			val ballBottom = binding.ball.y + binding.ball.height

			val wallLeft = binding.wall.x
			val wallRight = binding.wall.x + binding.wall.width
			val wallTop = binding.wall.y
			val wallBottom = binding.wall.y + binding.wall.height

			val overlapX = minOf(ballRight - wallLeft, wallRight - ballLeft)
			val overlapY = minOf(ballBottom - wallTop, wallBottom - ballTop)

			val isColliding = ballRight > wallLeft &&
				ballLeft < wallRight &&
				ballBottom > wallTop &&
				ballTop < wallBottom

			if (isColliding) {
				if (overlapX < overlapY) {
					if (ballRight > wallLeft && ballLeft < wallLeft) {
						binding.ball.x = wallLeft - binding.ball.width
					} else if (ballLeft < wallRight && ballRight > wallRight) {
						binding.ball.x = wallRight
					}
				} else {
					if (ballBottom > wallTop && ballTop < wallTop) {
						binding.ball.y = wallTop - binding.ball.height
					} else if (ballTop < wallBottom && ballBottom > wallBottom) {
						binding.ball.y = wallBottom
					}
				}
			}

			check()
		}



	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		binding = ActivityMainBinding.inflate(layoutInflater)
		setContentView(binding.root)

		binding.root.post {
			sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
		}


	}

	private fun check(){
		val deltaX = abs(binding.ball.x + binding.ball.width/2) - (binding.finish.x + binding.finish.width / 2)
		val deltaY = abs(binding.ball.y + binding.ball.width/2) - (binding.finish.y + binding.finish.width / 2)
		val distance = sqrt(deltaY * deltaY + deltaX * deltaX)

		if (distance < 32.dp){
			sensorManager.unregisterListener(listener)
			binding.ball.animate()
				.x(binding.finish.x + binding.finish.width/2 - binding.ball.width/2)
				.y(binding.finish.y + binding.finish.height/2 - binding.ball.height/2)
				.withEndAction {
					binding.ball.animate()
						.scaleX(0f)
						.scaleY(0f)
						.alpha(0f)
						.setDuration(1000)
						.start()
				}
				.setDuration(1000)
				.start()

			Toast.makeText(this, "VICTORY!", Toast.LENGTH_SHORT).show()

		}

	}

	override fun onDestroy() {
		super.onDestroy()
		sensorManager.unregisterListener(listener)
	}


}

val Int.dp: Int get() = (this / getSystem().displayMetrics.density).toInt()
val Int.px: Int get() = (this * getSystem().displayMetrics.density).toInt()
