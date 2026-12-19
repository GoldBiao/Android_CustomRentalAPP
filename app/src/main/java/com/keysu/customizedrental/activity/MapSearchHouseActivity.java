package com.keysu.customizedrental.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.baidu.location.BDLocation;
import com.baidu.location.BDLocationListener;
import com.baidu.location.LocationClient;
import com.baidu.location.LocationClientOption;
import com.baidu.mapapi.map.BaiduMap;
import com.baidu.mapapi.map.BitmapDescriptor;
import com.baidu.mapapi.map.BitmapDescriptorFactory;
import com.baidu.mapapi.map.InfoWindow;
import com.baidu.mapapi.map.MapStatusUpdate;
import com.baidu.mapapi.map.MapStatusUpdateFactory;
import com.baidu.mapapi.map.MapView;
import com.baidu.mapapi.map.Marker;
import com.baidu.mapapi.map.MarkerOptions;
import com.baidu.mapapi.map.MyLocationData;
import com.baidu.mapapi.model.LatLng;
import com.baidu.mapapi.search.geocode.GeoCodeResult;
import com.baidu.mapapi.search.geocode.GeoCoder;
import com.baidu.mapapi.search.geocode.OnGetGeoCoderResultListener;
import com.baidu.mapapi.search.geocode.ReverseGeoCodeOption;
import com.baidu.mapapi.search.geocode.ReverseGeoCodeResult;
import com.keysu.customizedrental.R;
import com.keysu.customizedrental.entity.HouseList;
import com.keysu.customizedrental.utils.ToastUtil;
import com.kongzue.dialog.interfaces.OnMenuItemClickListener;
import com.kongzue.dialog.v3.BottomMenu;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

// 地图找房
public class MapSearchHouseActivity extends AppCompatActivity {

    private static final String TAG = "MapSearchHouseActivity";

    private MapView mMapView;
    private BaiduMap mBaiduMap;
    private Marker mMarkerA;
    private Marker mMarkerB;
    private Marker mMarkerC;
    private Marker mMarkerD;

    private InfoWindow mInfoWindow;
    private String markerId = "";
    private GeoCoder mSearch;

    // 复用同一个 BitmapDescriptor，避免重复创建并在 onDestroy 统一回收
    private BitmapDescriptor mMarkerBitmap;

    public LocationClient mLocationClient;
    private MyLocationListener mLocationListener;

    private boolean isFirstLocate = true;
    private String currentAddress = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mLocationClient = new LocationClient(getApplicationContext());
        mLocationListener = new MyLocationListener(this);
        mLocationClient.registerLocationListener(mLocationListener);
        setContentView(R.layout.activity_map_search_house);

        mMarkerBitmap = BitmapDescriptorFactory.fromResource(R.drawable.d71);
        mSearch = GeoCoder.newInstance();

        requestLocationPermissions();

        mMapView = findViewById(R.id.baidu_mapview);
        mBaiduMap = mMapView.getMap();
        mBaiduMap.setMyLocationEnabled(true);
        MapStatusUpdate mapStatusUpdate = MapStatusUpdateFactory.zoomTo(13.0f);
        mBaiduMap.setMapStatus(mapStatusUpdate);

        initMarker();
        initListener();
    }

    private void navigateTo(BDLocation location) {
        if (mBaiduMap == null) {
            return;
        }
        if (isFirstLocate) {
            LatLng ll = new LatLng(location.getLatitude(), location.getLongitude());
            MapStatusUpdate update = MapStatusUpdateFactory.newLatLng(ll);
            mBaiduMap.animateMapStatus(update);
            update = MapStatusUpdateFactory.zoomTo(12f);
            mBaiduMap.animateMapStatus(update);
            isFirstLocate = false;
        }
        MyLocationData locationData = new MyLocationData.Builder()
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .build();
        mBaiduMap.setMyLocationData(locationData);
    }

    private static class MyLocationListener implements BDLocationListener {
        private final WeakReference<MapSearchHouseActivity> activityRef;

        MyLocationListener(MapSearchHouseActivity activity) {
            this.activityRef = new WeakReference<>(activity);
        }

        @Override
        public void onReceiveLocation(BDLocation location) {
            MapSearchHouseActivity activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed() || location == null) {
                return;
            }
            if (location.getLocType() == BDLocation.TypeGpsLocation
                    || location.getLocType() == BDLocation.TypeNetWorkLocation) {
                activity.navigateTo(location);
            }
        }
    }

    private void requestLocationPermissions() {
        List<String> permissionList = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(MapSearchHouseActivity.this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionList.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (ContextCompat.checkSelfPermission(MapSearchHouseActivity.this,
                Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionList.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P
                && ContextCompat.checkSelfPermission(MapSearchHouseActivity.this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissionList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (!permissionList.isEmpty()) {
            String[] permissions = permissionList.toArray(new String[0]);
            ActivityCompat.requestPermissions(MapSearchHouseActivity.this, permissions, 1);
        } else {
            requestLocation();
        }
    }

    private void requestLocation() {
        initLocation();
        if (mLocationClient != null) {
            mLocationClient.start();
        }
    }

    private void initLocation() {
        LocationClientOption option = new LocationClientOption();
        option.setScanSpan(5000);
        option.setLocationMode(LocationClientOption.LocationMode.Hight_Accuracy);
        option.setIsNeedAddress(true);
        option.setAddrType("all");
        mLocationClient.setLocOption(option);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0) {
                for (int result : grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        Toast.makeText(this, "必须通过定位权限才能使用地图找房", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                }
                requestLocation();
            } else {
                Toast.makeText(this, "权限请求被取消", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void initListener() {
        LatLng latLngA = new LatLng(39.916042, 116.401825);
        LatLng latLngB = new LatLng(39.934042, 116.423482);
        LatLng latLngC = new LatLng(39.926042, 116.481321);
        LatLng latLngD = new LatLng(39.909042, 116.442153);

        MarkerOptions markerOptionsA = new MarkerOptions()
                .position(latLngA)
                .icon(mMarkerBitmap)
                .zIndex(9)
                .draggable(false);
        markerOptionsA.animateType(MarkerOptions.MarkerAnimateType.grow);
        mMarkerA = (Marker) (mBaiduMap.addOverlay(markerOptionsA));

        MarkerOptions markerOptionsB = new MarkerOptions()
                .position(latLngB)
                .icon(mMarkerBitmap)
                .zIndex(5);
        markerOptionsB.animateType(MarkerOptions.MarkerAnimateType.grow);
        mMarkerB = (Marker) (mBaiduMap.addOverlay(markerOptionsB));

        MarkerOptions markerOptionsC = new MarkerOptions()
                .position(latLngC)
                .icon(mMarkerBitmap)
                .zIndex(5);
        markerOptionsC.animateType(MarkerOptions.MarkerAnimateType.grow);
        mMarkerC = (Marker) (mBaiduMap.addOverlay(markerOptionsC));

        MarkerOptions markerOptionsD = new MarkerOptions()
                .position(latLngD)
                .icon(mMarkerBitmap)
                .zIndex(5);
        markerOptionsD.animateType(MarkerOptions.MarkerAnimateType.grow);
        mMarkerD = (Marker) (mBaiduMap.addOverlay(markerOptionsD));
    }

    private void openBaiduNavigation(LatLng latLng, String address, String mode, boolean isTransit) {
        String destParam = !TextUtils.isEmpty(address)
                ? "name:" + address + "|latlng:" + latLng.latitude + "," + latLng.longitude
                : latLng.latitude + "," + latLng.longitude;
        StringBuilder uriBuilder = new StringBuilder("baidumap://map/direction?")
                .append("destination=").append(Uri.encode(destParam))
                .append("&coord_type=bd09ll")
                .append("&mode=").append(mode);
        if (isTransit) {
            uriBuilder.append("&sy=0&index=0&target=1");
        }
        uriBuilder.append("&src=andr.customizedrental.app");

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriBuilder.toString()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            ToastUtil.show("未检测到百度地图客户端，请先安装百度地图");
        }
    }

    private void initMarker() {
        mBaiduMap.setOnMarkerClickListener(new BaiduMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(final Marker marker) {
                mBaiduMap.hideInfoWindow();
                final LatLng latLng = marker.getPosition();
                final View infoWindowView = getLayoutInflater().inflate(R.layout.bubble_map_item_info, null);
                infoWindowView.setBackgroundResource(R.drawable.triangle_down);
                final TextView tvDiagIntro = infoWindowView.findViewById(R.id.dialog_intro);

                if (mSearch != null) {
                    mSearch.setOnGetGeoCodeResultListener(new OnGetGeoCoderResultListener() {
                        @Override
                        public void onGetGeoCodeResult(GeoCodeResult geoCodeResult) {
                        }

                        @Override
                        public void onGetReverseGeoCodeResult(ReverseGeoCodeResult reverseGeoCodeResult) {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            currentAddress = (reverseGeoCodeResult != null && !TextUtils.isEmpty(reverseGeoCodeResult.getAddress()))
                                    ? reverseGeoCodeResult.getAddress()
                                    : String.format("%.4f, %.4f", latLng.latitude, latLng.longitude);
                            tvDiagIntro.setText(currentAddress);

                            if (!markerId.equals(marker.getId())) {
                                mBaiduMap.showInfoWindow(mInfoWindow);
                                markerId = marker.getId();
                            } else {
                                mBaiduMap.hideInfoWindow();
                                markerId = "";
                            }
                        }
                    });
                    mSearch.reverseGeoCode(new ReverseGeoCodeOption()
                            .location(latLng)
                            .newVersion(1));
                }

                TextView tvSeeInfo = infoWindowView.findViewById(R.id.see_info);
                TextView tvMapGo = infoWindowView.findViewById(R.id.dialog_mapgo);
                ImageView ivClose = infoWindowView.findViewById(R.id.dialog_close);

                View.OnClickListener onClickListener = new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        int id = v.getId();
                        if (id == R.id.see_info) {
                            String addr = !TextUtils.isEmpty(currentAddress) ? currentAddress : "地图选点房源";
                            HouseList house = new HouseList(R.mipmap.h1, addr, "75m²",
                                    "地图找房推荐房源，交通便利，拎包入住", "1年", 2400, false);
                            Intent detailIntent = new Intent(MapSearchHouseActivity.this, HouseDetailActivity.class);
                            detailIntent.putExtra(HouseDetailActivity.EXTRA_HOUSE, house);
                            startActivity(detailIntent);
                        } else if (id == R.id.dialog_mapgo) {
                            BottomMenu.show(MapSearchHouseActivity.this,
                                    new String[]{"公交路线", "驾车路线", "步行路线", "骑行路线"},
                                    new OnMenuItemClickListener() {
                                        @Override
                                        public void onClick(String text, int index) {
                                            switch (index) {
                                                case 0:
                                                    openBaiduNavigation(latLng, currentAddress, "transit", true);
                                                    break;
                                                case 1:
                                                    openBaiduNavigation(latLng, currentAddress, "driving", false);
                                                    break;
                                                case 2:
                                                    openBaiduNavigation(latLng, currentAddress, "walking", false);
                                                    break;
                                                case 3:
                                                    openBaiduNavigation(latLng, currentAddress, "riding", false);
                                                    break;
                                            }
                                        }
                                    }).setCustomView(R.layout.layout_baidu_map_buttom_menu, new BottomMenu.OnBindView() {
                                @Override
                                public void onBind(BottomMenu bottomMenu, View v) {
                                    v.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                        }
                                    });
                                }
                            });
                        } else if (id == R.id.dialog_close) {
                            ToastUtil.show("点击了“关闭”");
                        }
                        mBaiduMap.hideInfoWindow();
                        markerId = "";
                    }
                };
                tvSeeInfo.setOnClickListener(onClickListener);
                tvMapGo.setOnClickListener(onClickListener);
                ivClose.setOnClickListener(onClickListener);

                infoWindowView.setMinimumHeight(550);
                mInfoWindow = new InfoWindow(infoWindowView, latLng, -47);
                return false;
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        mMapView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mMapView.onResume();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mSearch != null) {
            mSearch.destroy();
            mSearch = null;
        }
        if (mLocationClient != null) {
            if (mLocationListener != null) {
                mLocationClient.unRegisterLocationListener(mLocationListener);
                mLocationListener = null;
            }
            mLocationClient.stop();
        }
        if (mBaiduMap != null) {
            mBaiduMap.setMyLocationEnabled(false);
            mBaiduMap.clear();
        }
        if (mMarkerBitmap != null) {
            mMarkerBitmap.recycle();
            mMarkerBitmap = null;
        }
        if (mMapView != null) {
            mMapView.onDestroy();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Log.d(TAG, "onBackPressed: ");
    }
}
