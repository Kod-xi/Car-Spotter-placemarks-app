@file:
OptIn(ExperimentalUuidApi::class, ExperimentalMaterial3Api::class, ExperimentalTime::class)

package io.github.Kodxi.carspotterapp

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.getSelectedDate
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.Kodxi.carspotterapp.details.CarDetails
import io.github.Kodxi.carspotterapp.ui.theme.CarSpotterAppTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinLocalDate
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.painterResource
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.color.MaterialColors
import timber.log.Timber


@Composable
fun CarSpotterAdd(onSave: (CarDetails) -> Unit, onReturn: () -> Unit, hasLocationPermission: Boolean, onRequestLocation: () -> Unit) {

    val brandModelState = rememberTextFieldState(initialText = "")

    var isbrandModelError by rememberSaveable { mutableStateOf(false) }

    val descriptionState = rememberTextFieldState(initialText = "")
    val datePickerState = rememberDatePickerState(
        initialSelectedDate = Clock.System.todayIn(TimeZone.currentSystemDefault()).toJavaLocalDate(),
        initialDisplayMode = DisplayMode.Input
    )
    var imageUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val contentResolver = context.contentResolver
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            // Keep access to the document URI for later use, when supported.
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some providers may not grant persistable access.
            }

            imageUri = uri
        }
    }
    val xCoordState = rememberTextFieldState(initialText = "")
    val yCoordState = rememberTextFieldState(initialText = "")

    var isCoordError by rememberSaveable { mutableStateOf(false) }

    var showMap by remember {
        mutableStateOf(false)
    }

    var deviceLocation by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    LaunchedEffect(hasLocationPermission){
        if(hasLocationPermission){
            try{
                val client = LocationServices.getFusedLocationProviderClient(context)
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { location ->
                        if(location != null){
                            deviceLocation = Pair(location.latitude, location.longitude)
                        }
                        else{
                            Timber.d("Location is null")
                        }
                    }
            } catch (e: SecurityException){
                Timber.d("Location Permission Denied")
            }

        }
    }

    if(!showMap){
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            Card(
                shape = RoundedCornerShape(0.dp),
                colors = CardDefaults.cardColors(MaterialTheme.colorScheme.background),
            ){
                Text(
                    text = "Add Car",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp, 30.dp, 12.dp, 12.dp),

                    textAlign = TextAlign.Center,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                )

            }
            HorizontalDivider(
                thickness = 2.dp,
                color = Color(0xFFC78EFF)
            )


            Card(
                Modifier.weight(1f)
                    .padding(5.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(MaterialTheme.colorScheme.background),
                elevation = CardDefaults.cardElevation(2.dp)
            ){
                Column(
                    modifier = Modifier
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Brand / Model",
                        modifier = Modifier.padding(bottom = 5.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        state = brandModelState,
                        modifier = Modifier.padding(bottom = 5.dp),
                        lineLimits = TextFieldLineLimits.Default,
                        textStyle =
                            TextStyle(
                                fontSize = 22.sp,
                            ),
                        shape = RoundedCornerShape(48.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            errorContainerColor = Color.Transparent,
                            focusedBorderColor = Color(0xFFC78EFF),
                            unfocusedBorderColor = Color(0xFFC78EFF),
                            disabledBorderColor = Color(0xFFC78EFF),
                            errorBorderColor = Color(0xFFC78EFF),),
                        isError = isbrandModelError,
                        supportingText = {
                            if (isbrandModelError) {
                                Text(
                                    text = "Brand / Model cannot be empty",
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        },
                        trailingIcon = {
                            if (isbrandModelError) {
                                Icon(
                                    imageVector = Icons.Filled.Error,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )

                    Text(
                        text = "Description",
                        modifier = Modifier.padding(bottom = 5.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        state = descriptionState,
                        modifier = Modifier.padding(bottom = 5.dp),
                        lineLimits = TextFieldLineLimits.Default,
                        textStyle =
                            TextStyle(
                                fontSize = 22.sp,
                            ),
                        shape = RoundedCornerShape(48.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            errorContainerColor = Color.Transparent,
                            focusedBorderColor = Color(0xFFC78EFF),
                            unfocusedBorderColor = Color(0xFFC78EFF),
                            disabledBorderColor = Color(0xFFC78EFF),
                            errorBorderColor = Color(0xFFC78EFF),)
                    )

                    Text(
                        text = "Date Spotted",
                        modifier = Modifier.padding(bottom = 5.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    DatePicker(
                        state = datePickerState,
                        showModeToggle = true,
                        modifier = Modifier
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .border(1.dp, Color(0xFFC78EFF), RoundedCornerShape(28.dp)),
                        colors = DatePickerDefaults.colors(
                            containerColor = Color.Transparent,
                            navigationContentColor = Color(0xFFC78EFF),
                            dividerColor = Color(0xFFC78EFF),
                            dateTextFieldColors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                errorContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color(0xFFC78EFF),
                                focusedLabelColor = Color(0xFFC78EFF)
                            ),

                        ),
                        focusRequester = null
                    )

                    Text(
                        text = "Photo of Car",
                        modifier = Modifier.padding(bottom = 5.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if(imageUri != null){
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Image of the spotted car.",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth()
                                .height(180.dp)
                                .clickable{
                                    picker.launch(arrayOf("image/*"))
                                }
                                .padding(bottom = 5.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .border(1.dp, Color(0xFFC78EFF), RoundedCornerShape(28.dp)),
                        )
                    }
                    else{
                        Image(
                            painterResource(android.R.drawable.ic_menu_gallery),
                            contentDescription = "No image provided yet.",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth()
                                .height(180.dp)
                                .clickable{
                                    picker.launch(arrayOf("image/*"))
                                }
                                .padding(bottom = 5.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .border(1.dp, Color(0xFFC78EFF), RoundedCornerShape(28.dp))
                        )
                    }

                    Text(
                        text = "Location",
                        modifier = Modifier.padding(bottom = 5.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "X:",
                            modifier = Modifier.padding(bottom = 5.dp, end = 5.dp),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            state = xCoordState,
                            modifier = Modifier.padding(bottom = 5.dp, end = 5.dp)
                                .weight(2f),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            textStyle =
                                TextStyle(
                                    fontSize = 22.sp,
                                ),
                            shape = RoundedCornerShape(48.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                errorContainerColor = Color.Transparent,
                                focusedBorderColor = Color(0xFFC78EFF),
                                unfocusedBorderColor = Color(0xFFC78EFF),
                                disabledBorderColor = Color(0xFFC78EFF),
                                errorBorderColor = Color(0xFFC78EFF),),
                            isError = isCoordError,
                            supportingText = {
                                if (isCoordError) {
                                    Text(
                                        text = "Invalid Coordinates",
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            },
                            trailingIcon = {
                                if (isCoordError) {
                                    Icon(
                                        imageVector = Icons.Filled.Error,
                                        contentDescription = "Error",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        )

                        Text(
                            text = "Y:",
                            modifier = Modifier.padding(bottom = 5.dp, end = 5.dp),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            state = yCoordState,
                            modifier = Modifier.padding(bottom = 5.dp, end = 5.dp)
                                .weight(2f),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            textStyle =
                                TextStyle(
                                    fontSize = 22.sp,
                                ),
                            shape = RoundedCornerShape(48.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                errorContainerColor = Color.Transparent,
                                focusedBorderColor = Color(0xFFC78EFF),
                                unfocusedBorderColor = Color(0xFFC78EFF),
                                disabledBorderColor = Color(0xFFC78EFF),
                                errorBorderColor = Color(0xFFC78EFF),),
                            isError = isCoordError,
                            supportingText = {
                                if (isCoordError) {
                                    Text(
                                        text = "Invalid Coordinates",
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            },
                            trailingIcon = {
                                if (isCoordError) {
                                    Icon(
                                        imageVector = Icons.Filled.Error,
                                        contentDescription = "Error",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        )

                        IconButton(
                            onClick = {
                                if(!hasLocationPermission){
                                    onRequestLocation()
                                }
                                showMap = true;
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = "Map"
                            )
                        }

                    }



                }

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(Color(0xFFC78EFF)),
                verticalAlignment = Alignment.CenterVertically
            ){
                IconButton(
                    onClick = {


                        if(!brandModelState.text.toString().trim().isBlank()) {
                            isbrandModelError = false
                            if (xCoordState.text.toString().toDoubleOrNull() != null &&
                                yCoordState.text.toString().toDoubleOrNull() != null
                            ) {
                                if(xCoordState.text.toString().toDouble() in -90.0..90.0 &&
                                    yCoordState.text.toString().toDouble() in -90.0..90.0){
                                    val newCar = CarDetails(
                                        brandModel = brandModelState.text.toString().trim(),
                                        description = descriptionState.text.toString().trim(),
                                        dateSpotted = datePickerState.getSelectedDate()?.toKotlinLocalDate(),
                                        imageUri = imageUri?.toString(),
                                        x = xCoordState.text.toString().toDouble(),
                                        y = yCoordState.text.toString().toDouble()
                                    )

                                    onSave(newCar)
                                }
                                else{
                                    isCoordError = true
                                }
                            }
                            else{
                                isCoordError = true
                            }
                        }
                        else{
                            isbrandModelError = true
                        }






                    },
                    Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Check",
                        tint = Color.Black
                    )
                }

                IconButton(
                    onClick = {
                        onReturn()
                    },
                    Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Filled.Clear,
                        contentDescription = "Clear",
                        tint = Color.Black
                    )
                }
            }
        }
    }
    else {
        val startLat = xCoordState.text.toString().toDoubleOrNull() ?: deviceLocation?.first ?: 53.35
        val startLon = yCoordState.text.toString().toDoubleOrNull() ?: deviceLocation?.second ?: -6.25

        MapPicker(
            startLat = startLat,
            startLon = startLon,
            onConfirm = { lat, lon ->
                xCoordState.setTextAndPlaceCursorAtEnd(lat.toString())
                yCoordState.setTextAndPlaceCursorAtEnd(lon.toString())
                showMap = false
            },
            onCancel = { showMap = false }
        )
    }


}

@Preview(showBackground = true)
@Composable
fun GreetingPreview2() {
    CarSpotterAppTheme {
        CarSpotterAdd(
            onSave = {},
            onReturn = {},
            false,
            {}
        )
    }
}