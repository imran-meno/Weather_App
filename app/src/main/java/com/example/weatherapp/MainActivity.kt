package com.example.weatherapp

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.SearchView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.airbnb.lottie.LottieAnimationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var retrofit: apiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

            //Current Day
        val today = LocalDate.now()
        val dayOfWeek = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
        // Find the TextView and set the text
        val currentDay=findViewById<TextView>(R.id.textView13)

        val text = dayOfWeek
        currentDay.text = text
        // Initialize Retrofit
        retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .build()
            .create(apiInterface::class.java)

        // Initialize SearchView and set up query listener
        val searchView = findViewById<SearchView>(R.id.searchView)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (query != null) {
                    fetchWeatherData(query)
                    val name= query
                    val add=findViewById<TextView>(R.id.location)
                    add.text=name
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Optionally handle text change here if needed
                return true
            }
        })
    }

    private fun fetchWeatherData(city: String) {

        val apiKey = "737f91de7bb9aa86e3137310b65ee354"
        val response = retrofit.getData(city, apiKey, "metric")
        response.enqueue(object : Callback<weatherApp> {
            override fun onResponse(call: Call<weatherApp>, response: Response<weatherApp>) {
                if (response.isSuccessful && response.body() != null) {
                    val responseBody = response.body()!!
                    val temp = responseBody.main.temp.toString().subSequence(0,4)
                    val humidity = responseBody.main.humidity.toString()
                    val minTemp = responseBody.main.temp_min.toString()
                    val maxTemp = responseBody.main.temp_max.toString()
                    val windSpeed = responseBody.wind.speed.toString()
                    val sunSet = responseBody.sys.sunset.toString()
                    val sunRise = responseBody.sys.sunrise.toString()
                    val seaLevel = responseBody.main.sea_level.toString()
                    val condition=responseBody.weather.firstOrNull()?.main

                    // Update UI with fetched data


                    findViewById<TextView>(R.id.textView8).text = temp
                    findViewById<TextView>(R.id.textView10).text = "Min $minTemp"
                    findViewById<TextView>(R.id.textView12).text = "Max $maxTemp"
                    findViewById<TextView>(R.id.humidity).text = humidity
                    findViewById<TextView>(R.id.windSpeed).text = windSpeed
                    findViewById<TextView>(R.id.sunSet).text = sunSet
                    findViewById<TextView>(R.id.sunRise).text = sunRise
                    findViewById<TextView>(R.id.sea).text = seaLevel
                    findViewById<TextView>(R.id.textView9).text=condition


                    //Current day

                    if (condition != null) {
                        changeBackground(condition)
                    }


                } else {

                    Toast.makeText(this@MainActivity, "Error: ${response.message()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<weatherApp>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Failure: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })

    }
    private fun changeBackground(condition:String) {
       when(condition){
           "Clear Sky","Sunny","Clear"->{
               val main=findViewById<View>(R.id.main)
               main.setBackgroundResource(R.drawable.screen_4)
               val sunny=findViewById<ImageView>(R.id.imageView)
               sunny.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.sunny))
           }
           "Clouds","Partly Clouds","Over Cast","Foggy"->{
               val main=findViewById<View>(R.id.main)
               main.setBackgroundResource(R.drawable.screen_3)
               val sunny=findViewById<ImageView>(R.id.imageView)
               sunny.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.v))
           }
           "Rain","Light Rain","Heavy Rain"->{
               val main=findViewById<View>(R.id.main)
               main.setBackgroundResource(R.drawable.screen_5)
               val sunny=findViewById<ImageView>(R.id.imageView)
               sunny.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.rain1))
           }
           "Snow","Light Snow","Moderate Snow"->{
               val main=findViewById<View>(R.id.main)
               main.setBackgroundResource(R.drawable.screen_2)
               val sunny=findViewById<ImageView>(R.id.imageView)
               sunny.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.gr))
           }
        }

    }


}
