package com.example.lab14;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    // Tìm kiếm
    private EditText etSearch;

    // Đo khoảng cách
    private final List<LatLng> distancePoints = new ArrayList<>();
    private final List<Marker> markers = new ArrayList<>();
    private Polyline currentPolyline;
    private CardView cardDistance;
    private TextView tvDistance;

    private final ActivityResultLauncher<String[]> locationPermissionRequest =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                    enableMyLocation();
                } else {
                    Toast.makeText(this, "Quyền vị trí bị từ chối", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Khởi tạo Maps renderer trước khi load fragment
        try {
            MapsInitializer.initialize(getApplicationContext(), MapsInitializer.Renderer.LATEST, r -> {});
        } catch (Exception e) {
            e.printStackTrace();
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // My location FAB
        FloatingActionButton fabMyLocation = findViewById(R.id.fab_my_location);
        fabMyLocation.setOnClickListener(v -> moveToCurrentLocation());

        // Clear FAB
        FloatingActionButton fabClear = findViewById(R.id.fab_clear);
        fabClear.setOnClickListener(v -> clearAll());

        // Search
        etSearch = findViewById(R.id.et_search);
        ImageButton btnSearch = findViewById(R.id.btn_search);
        btnSearch.setOnClickListener(v -> searchLocation());
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchLocation();
                return true;
            }
            return false;
        });

        // Map type buttons
        findViewById(R.id.btn_map_normal).setOnClickListener(v -> setMapType(GoogleMap.MAP_TYPE_NORMAL));
        findViewById(R.id.btn_map_satellite).setOnClickListener(v -> setMapType(GoogleMap.MAP_TYPE_SATELLITE));
        findViewById(R.id.btn_map_terrain).setOnClickListener(v -> setMapType(GoogleMap.MAP_TYPE_TERRAIN));

        // Distance views
        cardDistance = findViewById(R.id.card_distance);
        tvDistance = findViewById(R.id.tv_distance);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Vị trí mặc định: Hà Nội
        LatLng hanoi = new LatLng(21.0285, 105.8542);
        addMarker(hanoi, "Hà Nội", BitmapDescriptorFactory.HUE_RED);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(hanoi, 12f));

        // UI settings
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);

        // Click trên bản đồ → thêm marker & đo khoảng cách
        mMap.setOnMapClickListener(latLng -> {
            String label = String.format(Locale.getDefault(),
                    "📍 %.4f, %.4f", latLng.latitude, latLng.longitude);
            addMarker(latLng, label, BitmapDescriptorFactory.HUE_AZURE);
            distancePoints.add(latLng);
            drawPolylineAndDistance();
        });

        // Long-click → xem thông tin địa chỉ
        mMap.setOnMapLongClickListener(latLng -> reverseGeocode(latLng));

        requestLocationPermission();
    }

    // ─── Marker helper ──────────────────────────────────────────
    private void addMarker(LatLng position, String title, float hue) {
        Marker m = mMap.addMarker(new MarkerOptions()
                .position(position)
                .title(title)
                .icon(BitmapDescriptorFactory.defaultMarker(hue)));
        if (m != null) markers.add(m);
    }

    // ─── Tìm kiếm địa điểm ──────────────────────────────────────
    private void searchLocation() {
        String query = etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập địa điểm cần tìm", Toast.LENGTH_SHORT).show();
            return;
        }
        hideKeyboard();

        Geocoder geocoder = new Geocoder(this, new Locale("vi", "VN"));
        try {
            List<Address> addresses = geocoder.getFromLocationName(query, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
                String title = address.getFeatureName() != null ? address.getFeatureName() : query;
                addMarker(latLng, "🔍 " + title, BitmapDescriptorFactory.HUE_GREEN);
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f));
                distancePoints.add(latLng);
                drawPolylineAndDistance();
            } else {
                Toast.makeText(this, "Không tìm thấy địa điểm: " + query, Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Lỗi tìm kiếm: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // ─── Reverse geocode (long press) ───────────────────────────
    private void reverseGeocode(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, new Locale("vi", "VN"));
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            String info;
            if (addresses != null && !addresses.isEmpty()) {
                Address a = addresses.get(0);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i <= a.getMaxAddressLineIndex(); i++) sb.append(a.getAddressLine(i));
                info = sb.toString();
            } else {
                info = String.format(Locale.getDefault(), "%.5f, %.5f", latLng.latitude, latLng.longitude);
            }
            addMarker(latLng, info, BitmapDescriptorFactory.HUE_ORANGE);
            mMap.animateCamera(CameraUpdateFactory.newLatLng(latLng));
            Toast.makeText(this, info, Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, "Không thể lấy địa chỉ", Toast.LENGTH_SHORT).show();
        }
    }

    // ─── Đo khoảng cách & vẽ đường ──────────────────────────────
    private void drawPolylineAndDistance() {
        if (currentPolyline != null) currentPolyline.remove();
        if (distancePoints.size() < 2) { cardDistance.setVisibility(View.GONE); return; }

        currentPolyline = mMap.addPolyline(new PolylineOptions()
                .addAll(distancePoints)
                .width(8f)
                .color(0xFF1976D2)
                .geodesic(true));

        float[] results = new float[1];
        double totalMeters = 0;
        for (int i = 0; i < distancePoints.size() - 1; i++) {
            LatLng a = distancePoints.get(i), b = distancePoints.get(i + 1);
            android.location.Location.distanceBetween(
                    a.latitude, a.longitude, b.latitude, b.longitude, results);
            totalMeters += results[0];
        }
        String distText = totalMeters >= 1000
                ? String.format(Locale.getDefault(), "📏 Tổng: %.2f km", totalMeters / 1000)
                : String.format(Locale.getDefault(), "📏 Tổng: %.0f m", totalMeters);
        tvDistance.setText(distText);
        cardDistance.setVisibility(View.VISIBLE);
    }

    // ─── Chuyển loại bản đồ ─────────────────────────────────────
    private void setMapType(int type) {
        if (mMap != null) {
            mMap.setMapType(type);
            String msg = type == GoogleMap.MAP_TYPE_SATELLITE ? "Chế độ vệ tinh"
                    : type == GoogleMap.MAP_TYPE_TERRAIN ? "Chế độ địa hình" : "Chế độ bình thường";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        }
    }

    // ─── Xóa tất cả ─────────────────────────────────────────────
    private void clearAll() {
        if (mMap == null) return;
        mMap.clear();
        markers.clear();
        distancePoints.clear();
        if (currentPolyline != null) { currentPolyline.remove(); currentPolyline = null; }
        cardDistance.setVisibility(View.GONE);
        enableMyLocation();
        Toast.makeText(this, "Đã xóa tất cả", Toast.LENGTH_SHORT).show();
    }

    // ─── Vị trí hiện tại ────────────────────────────────────────
    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            locationPermissionRequest.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void enableMyLocation() {
        if (mMap == null) return;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }
    }

    private void moveToCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {
            requestLocationPermission();
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null && mMap != null) {
                LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f));
                addMarker(currentLatLng, "📌 Vị trí của bạn", BitmapDescriptorFactory.HUE_VIOLET);
                distancePoints.add(currentLatLng);
                drawPolylineAndDistance();
            } else {
                Toast.makeText(this, "Không tìm được vị trí hiện tại", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ─── Ẩn bàn phím ────────────────────────────────────────────
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        View view = getCurrentFocus();
        if (view != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}