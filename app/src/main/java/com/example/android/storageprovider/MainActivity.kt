package com.example.android.storageprovider

import android.app.PendingIntent.getActivity
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.android.common.logger.Log
import com.example.android.storageprovider.ui.theme.MyApplicationTheme
import androidx.core.content.edit

class MainActivity : ComponentActivity() {
    val TAG: String = "StorageProviderFragment"
    val AUTHORITY: String = "com.example.android.storageprovider.documents"
    private var mLoggedIn = false
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mLoggedIn = readLoginValue()
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val openAlertDialog = remember { mutableStateOf(false) }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = {Text("StorageProvider")},
                            Modifier.padding(5.dp),
                            navigationIcon = { Icon(
                                painter = painterResource(R.drawable.icon_web),
                                contentDescription = "",
                                tint = Color.Magenta,
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(Black)
                                    .padding(3.dp)
                            )},
                            actions = {
                                IconButton(onClick = {
                                    openAlertDialog.value = true
                                }) {
                                    Icon(
                                        painter = painterResource(R.drawable.tile_9),
                                        contentDescription = "",
                                        tint = Black,
                                        modifier = Modifier
                                            .size(height = 50.dp, width = 10.dp)
                                            .background(Black)
                                            .padding(10.dp)
                                    )
                                }
                            }
                        )
                    }
                ) { innerPadding ->

                    Column(Modifier.padding(innerPadding)) {
                        Text("A simple implementation of a documents provider using the storage access")
                        Spacer(Modifier
                            .fillMaxWidth()
                            .size(2.dp)
                            .background(color = Black))
                        Text("Ready")
                        if(openAlertDialog.value) {
                            MinimalDialog(mLoggedIn, {
                                toggleLogin()
                            }) { openAlertDialog.value = false }
                       }
                    }
                }
            }
        }
    }

    /**
     * Dummy function to change the user's authorization status.
     */
    private fun toggleLogin() {
        // Replace this with your standard method of authentication to determine if your app
        // should make the user's documents available.
        mLoggedIn = !mLoggedIn
        writeLoginValue(mLoggedIn)
        Log.i(
            TAG,
            getString(if (mLoggedIn) R.string.logged_in_info else R.string.logged_out_info)
        )
    }

    /**
     * Dummy function to save whether the user is logged in.
     */
    private fun writeLoginValue(loggedIn: Boolean) {
        val sharedPreferences: SharedPreferences =
            getSharedPreferences(
                getString(R.string.app_name),
                MODE_PRIVATE
            )
        sharedPreferences.edit(commit = true) {
            putBoolean(
                getString(R.string.key_logged_in),
                loggedIn
            )
        }
    }

    /**
     * Dummy function to determine whether the user is logged in.
     */
    private fun readLoginValue(): Boolean {
        val sharedPreferences: SharedPreferences =
            getSharedPreferences(
                getString(R.string.app_name),
                MODE_PRIVATE
            )
        return sharedPreferences.getBoolean(getString(R.string.key_logged_in), false)
    }

}
@Composable
fun MinimalDialog(logInFlag: Boolean, toggleLogin:() -> Unit, onDismissRequest: () -> Unit) {
    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = if(!logInFlag) "Log In" else "Log Out",
                modifier = Modifier
                    .clickable {
                        toggleLogin()
                        onDismissRequest()
                    }
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center),
                textAlign = TextAlign.Center,
            )
        }
    }
}