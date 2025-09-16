package com.digitalisandroidapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.digitalisandroidapp.ui.theme.DigitalisAndroidAppTheme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DigitalisAndroidAppTheme { //design der App
                Scaffold(
                    topBar = {Text(text = "hello world")},
                    //modifier = Composible von layout/ Design fine tunen
                    modifier = Modifier.fillMaxSize())
                { innerPadding ->
                    Greeting(
                        name = "Android",
                        from = "hihihi",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

//UI Elemente -> @Composable

@Composable
fun Greeting(name: String, from: String, modifier: Modifier = Modifier) {
    // Use a Column to arrange Text composables vertically
    Column(modifier = modifier) { // Pass the modifier to the Column
        Text(
            text = "Hello $name!",
            fontSize = 70.sp,
            lineHeight = 76.sp
        )
        Text(
            text = from,
            fontSize = 30.sp
        )
    }
}

//Ansicht ohne Emulator/ Handy
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    DigitalisAndroidAppTheme {
        Greeting("Android", from = "hihihi")
    }
}


// Vorschau ganzer Bildschirm
@Preview(showBackground = true)
@Composable
fun AppPreview() {
    DigitalisAndroidAppTheme { // Design der App
        Scaffold(
            topBar = { Text(text = "hello world") },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            // Use a Column to arrange items vertically
            Column(modifier = Modifier.padding(innerPadding)) { // Apply padding to the Column
                GreetingImage(
                    message = "test",
                    from = "test"
                    // Removed redundant padding from here
                )

                Greeting(
                    name = "Android",
                    from = "hihihi"
                    // Removed redundant padding from here
                )
            }
        }
    }
}
