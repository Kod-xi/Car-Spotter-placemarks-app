package io.github.Kodxi.carspotterapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import io.github.Kodxi.carspotterapp.details.CarDetails
import io.github.Kodxi.carspotterapp.ui.theme.CarSpotterAppTheme
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.config.Configuration
import org.osmdroid.views.overlay.CopyrightOverlay

@Composable
fun CarSpotterMapList(cars: List<CarDetails> ,onReturn: () -> Unit, onEdit: (CarDetails) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context)
    }
    var selected by remember { mutableStateOf<CarDetails?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()){
            AndroidView(
                factory = {
                    mapView.apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
                        overlays.add(CopyrightOverlay(context))
                        controller.setZoom(12.0)

                        val first = cars.lastOrNull { it.x != 0.0 || it.y != 0.0 }
                        controller.setCenter(first?.let { GeoPoint(it.x, it.y) } ?: GeoPoint(53.35, -6.26))                }
                },
                update = {
                    mapView.overlays.removeAll{it is Marker}
                    for (car in cars) {
                        val marker = Marker(mapView)
                        marker.position = GeoPoint(car.x, car.y)
                        if(marker.position == GeoPoint(0.0,0.0)){
                            continue
                        }
                        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        marker.setOnMarkerClickListener { _, _ ->
                            selected = car
                            true
                        }

                        mapView.overlays.add(marker)
                    }
                    mapView.invalidate()
                },
                modifier = Modifier.fillMaxSize()
            )
            if (selected == null) {

                Card(Modifier
                    .fillMaxWidth()
                    .padding(5.dp, 55.dp, 5.dp, 5.dp),) {
                    Text(
                        text = "Tap a marker to see more info",
                        modifier = Modifier.padding(5.dp, ),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(5.dp, 5.dp, 5.dp, 15.dp)
                        .heightIn(max = 220.dp)
                        .align(Alignment.BottomCenter),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(MaterialTheme.colorScheme.background),
                    elevation = CardDefaults.cardElevation(2.dp)
                ){
                    Row(){
                        Column(
                            Modifier.padding(5.dp)
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            Text(
                                text = "Brand / Model",
                                modifier = Modifier.padding(bottom = 5.dp),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = selected!!.brandModel,
                                modifier = Modifier.padding(bottom = 5.dp),
                                fontSize = 24.sp
                            )

                            Text(
                                text = "Description",
                                modifier = Modifier.padding(bottom = 5.dp),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = selected!!.description,
                                modifier = Modifier.padding(bottom = 5.dp),
                                fontSize = 24.sp
                            )

                            Text(
                                text = "Date Spotted",
                                modifier = Modifier.padding(bottom = 5.dp),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = selected!!.dateSpotted.toString(),
                                modifier = Modifier.padding(bottom = 5.dp),
                                fontSize = 24.sp
                            )
                        }
                        if(selected!!.imageUri != null){
                            AsyncImage(
                                model = selected!!.imageUri,
                                contentDescription = "Image of the spotted car.",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .padding(5.dp)
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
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
        ) {
            IconButton(
                onClick = {
                    onReturn()
                },
                Modifier.weight(1f)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }

            IconButton(
                onClick = { selected?.let { onEdit(it) } },
                Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = Color.Black
                )
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
fun CarSpotterMapListPreview() {
    CarSpotterAppTheme {
        CarSpotterMapList(cars = AppData.carStore.findAll() ,onReturn = {}, onEdit = {})
    }
}