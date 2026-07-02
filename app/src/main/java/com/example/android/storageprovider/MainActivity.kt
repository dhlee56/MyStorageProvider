package com.example.android.storageprovider

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.DocumentsContract
import android.util.AttributeSet
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.android.common.logger.Log
import com.example.android.common.logger.LogView
import com.example.android.common.logger.LogWrapper
import com.example.android.common.logger.MessageOnlyLogFilter
import com.example.android.storageprovider.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainActivity : ComponentActivity() {
    val TAG: String = "MyCloudProvider"
    val AUTHORITY: String = "com.example.android.storageprovider.documents"

    val mainViewModel: MainViewModel by viewModels()
    private var mLoggedIn = false
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mLoggedIn = readLoginValue()
        initializeLogging(
            viewModel = mainViewModel,
        )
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
                    //val viewModel: MainViewModel = viewModel()
                    val terminalLines by mainViewModel.items.collectAsState()
                    Column(Modifier.padding(innerPadding)) {
                        Text("A simple implementation of a documents provider using the storage access")
                        Spacer(Modifier
                            .fillMaxWidth()
                            .size(2.dp)
                            .background(color = Black))
                        TerminalWindow(
                            terminalLines
                        )
                        if(openAlertDialog.value) {
                            MinimalDialog(mLoggedIn, {
                                toggleLogin()
                                getContentResolver().notifyChange(
                                    DocumentsContract.buildRootsUri(AUTHORITY),
                                    null,
                                    false
                                )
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

    override fun onCreateView(name: String, context: Context, attrs: AttributeSet): View? {
        return super.onCreateView(name, context, attrs)
    }

    fun initializeLogging(viewModel: MainViewModel) {
        // Wraps Android's native log framework.
        val logWrapper = LogWrapper()
        // Using Log, front-end to the logging chain, emulates android.util.log method signatures.
        Log.setLogNode(logWrapper)

        // Filter strips out everything except the message text.
        val msgFilter = MessageOnlyLogFilter()
        logWrapper.setNext(msgFilter)

        // On screen logging via a fragment with a TextView.
        val logView = LogView(viewModel)
        msgFilter.setNext(logView)

        Log.i(TAG, "Ready")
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