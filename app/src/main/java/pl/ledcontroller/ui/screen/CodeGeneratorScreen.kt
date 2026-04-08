package pl.ledcontroller.ui.screen

import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.ledcontroller.espCode.CodeGenerator

@Composable
fun CodeGeneratorScreen() {
}

@Composable
fun BoxForGeneratedCode(generatedCode: String) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        if (generatedCode.isNotEmpty()) {
//            Row(
//                horizontalArrangement = Arrangement.SpaceEvenly,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(16.dp)
//            ) {
//                Button(onClick = { CodeGenerator.shareCodeAsText(context, generatedCode) }) {
//                    Text("Share as Text")
//                }
//                Button(onClick = { CodeGenerator.shareCodeAsFile(context, generatedCode) }) {
//                    Text("Save as File")
//                }
//            }
//            Button(
//                onClick = { generatedCode = generateCode() }
//            ) {
//                Text("Generate Code")
//            }
//            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
            ) {
                val scrollState = rememberScrollState()

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SelectionContainer {
                        Text(
                            text = generatedCode,
                            modifier = Modifier
                                .padding(16.dp)
                                .verticalScroll(scrollState),
                            //style = MaterialTheme.typography.body1
                        )
                    }
                }

                    // Przycisk do udostępniania w prawym górnym rogu
                IconButton(
                    onClick = {
                        val shareIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, generatedCode)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Udostępnij tekst"))
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Udostępnij"
                        )
                    }
                }
            } else {
            Text("First configure controller.")
        }
    }
}