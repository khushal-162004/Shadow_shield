package com.example.shadow_shield.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Looper;
import android.util.Log;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class LocationHelper {

    private static final String TAG = "ShadowShield_Location";
    private static final long LOCATION_TIMEOUT_MS = 30000; // 30 seconds max wait (increased)
    private static final long LOCATION_UPDATE_INTERVAL_MS = 2000; // 2 second interval
    private static final float MIN_ACCURACY_METERS = 50f; // Minimum acceptable accuracy
    private static final long GPS_WARMUP_TIME_MS = 5000; // Wait 5 seconds for GPS to lock
    private static final float NETWORK_MAX_ACCURACY = 1000f; // Accept network location if < 1km accuracy

    public interface LocationCallbackInterface {
        void onLocationReceived(double latitude, double longitude);
    }

    @SuppressLint("MissingPermission")
    public static void getCurrentLocation(
            Context context,
            LocationCallbackInterface callback) {

        FusedLocationProviderClient fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(context);

        Log.d(TAG, "🛰️ Starting location request...");

        // First, try to get last known location quickly
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null && location.hasAccuracy() 
                            && location.getAccuracy() <= MIN_ACCURACY_METERS) {
                        
                        Log.d(TAG, "✅ Using last known location - Lat: " + location.getLatitude() + 
                                ", Lng: " + location.getLongitude() + 
                                ", Accuracy: " + location.getAccuracy() + "m");
                        callback.onLocationReceived(
                                location.getLatitude(),
                                location.getLongitude()
                        );
                    } else {
                        if (location != null) {
                            Log.d(TAG, "⚠️ Last location accuracy too low (" + location.getAccuracy() + 
                                    "m), requesting fresh location");
                        } else {
                            Log.d(TAG, "⚠️ No last location available, requesting fresh location");
                        }
                        // Last location not accurate enough, request fresh location
                        requestFreshLocation(context, fusedLocationClient, callback);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Failed to get last known location: " + e.getMessage());
                    // Try requesting fresh location
                    requestFreshLocation(context, fusedLocationClient, callback);
                });
    }

    @SuppressLint("MissingPermission")
    private static void requestFreshLocation(
            Context context,
            FusedLocationProviderClient fusedLocationClient,
            LocationCallbackInterface callback) {

        Log.d(TAG, "📡 Requesting high-accuracy location (timeout: " + LOCATION_TIMEOUT_MS + "ms)...");

        // Create location request for high accuracy - uses both GPS and Network
        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                LOCATION_UPDATE_INTERVAL_MS
        )
        .setMinUpdateIntervalMillis(LOCATION_UPDATE_INTERVAL_MS)
        .setMaxUpdateDelayMillis(LOCATION_TIMEOUT_MS)
        .setWaitForAccurateLocation(false) // Don't wait, give us whatever we can get
        .build();

        // Track if we've already sent a location
        final boolean[] locationSent = {false};

        // Create location callback
        LocationCallback locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null || locationResult.getLocations().isEmpty()) {
                    Log.w(TAG, "⏳ Waiting for location...");
                    return;
                }

                // Get the most recent and accurate location
                Location bestLocation = null;
                for (Location location : locationResult.getLocations()) {
                    if (bestLocation == null || isBetterLocation(location, bestLocation)) {
                        bestLocation = location;
                    }
                }

                if (bestLocation != null && bestLocation.hasAccuracy()) {
                    
                    // Accept GPS location if accuracy is good
                    if (bestLocation.getAccuracy() <= MIN_ACCURACY_METERS) {
                        
                        if (!locationSent[0]) {
                            locationSent[0] = true;
                            Log.d(TAG, "✅ EXCELLENT GPS location - Lat: " + bestLocation.getLatitude() + 
                                    ", Lng: " + bestLocation.getLongitude() + 
                                    ", Accuracy: " + bestLocation.getAccuracy() + "m" +
                                    ", Provider: " + bestLocation.getProvider());
                            
                            callback.onLocationReceived(
                                    bestLocation.getLatitude(),
                                    bestLocation.getLongitude()
                            );

                            fusedLocationClient.removeLocationUpdates(this);
                        }
                        
                    } else if (bestLocation.getAccuracy() <= NETWORK_MAX_ACCURACY && 
                              LocationManager.NETWORK_PROVIDER.equals(bestLocation.getProvider())) {
                        
                        // Accept network location if it's reasonable (better than nothing)
                        if (!locationSent[0]) {
                            locationSent[0] = true;
                            Log.d(TAG, "⚠️ Using NETWORK location (GPS unavailable) - Lat: " + bestLocation.getLatitude() + 
                                    ", Lng: " + bestLocation.getLongitude() + 
                                    ", Accuracy: " + bestLocation.getAccuracy() + "m");
                            
                            callback.onLocationReceived(
                                    bestLocation.getLatitude(),
                                    bestLocation.getLongitude()
                            );

                            fusedLocationClient.removeLocationUpdates(this);
                        }
                    } else {
                        Log.d(TAG, "⏳ Location accuracy too low (" + bestLocation.getAccuracy() + 
                                "m), waiting for better signal...");
                    }
                }
            }
        };

        // Request location updates
        try {
            fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper()
            );

            // Timeout fallback - wait longer for GPS
            new android.os.Handler(Looper.getMainLooper()).postDelayed(() -> {
                Log.w(TAG, "⏰ Location timeout reached (" + LOCATION_TIMEOUT_MS + "ms)");
                fusedLocationClient.removeLocationUpdates(locationCallback);
                
                // Try one more time with getLastLocation - accept ANY accuracy at this point
                fusedLocationClient.getLastLocation()
                        .addOnSuccessListener(location -> {
                            if (location != null) {
                                Log.d(TAG, "📍 Using LAST RESORT fallback - Lat: " + location.getLatitude() + 
                                        ", Lng: " + location.getLongitude() + 
                                        ", Accuracy: " + location.getAccuracy() + "m");
                                
                                if (!locationSent[0]) {
                                    locationSent[0] = true;
                                    callback.onLocationReceived(
                                            location.getLatitude(),
                                            location.getLongitude()
                                    );
                                }
                            } else {
                                Log.e(TAG, "❌ No location available at all - using 0,0 fallback");
                                if (!locationSent[0]) {
                                    locationSent[0] = true;
                                    callback.onLocationReceived(0.0, 0.0);
                                }
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "❌ Fallback location request failed: " + e.getMessage());
                            if (!locationSent[0]) {
                                locationSent[0] = true;
                                callback.onLocationReceived(0.0, 0.0);
                            }
                        });
            }, LOCATION_TIMEOUT_MS + GPS_WARMUP_TIME_MS);

        } catch (SecurityException e) {
            Log.e(TAG, "❌ Permission denied for location updates: " + e.getMessage());
            if (!locationSent[0]) {
                locationSent[0] = true;
                callback.onLocationReceived(0.0, 0.0);
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error requesting location: " + e.getMessage());
            if (!locationSent[0]) {
                locationSent[0] = true;
                callback.onLocationReceived(0.0, 0.0);
            }
        }
    }

    /**
     * Determines whether one location reading is better than the current location fix
     */
    private static boolean isBetterLocation(Location location, Location currentBestLocation) {
        if (currentBestLocation == null) {
            return true;
        }

        // Check if the new location has a provider
        if (location.getProvider() == null) {
            return false;
        }

        // Determine whether one location is newer than the other
        long timeDelta = location.getTime() - currentBestLocation.getTime();
        boolean isSignificantlyNewer = timeDelta > 2000; // 2 seconds
        boolean isSignificantlyOlder = timeDelta < -2000;
        boolean isNewer = timeDelta > 0;

        // If it's been more than 2 minutes since the last location, use the new location
        if (timeDelta > 120000) { // 2 minutes
            return true;
        }

        // If the new location is significantly older, reject it
        if (isSignificantlyOlder) {
            return false;
        }

        // Check accuracy
        boolean hasAccuracy = location.hasAccuracy();
        boolean currentHasAccuracy = currentBestLocation.hasAccuracy();
        
        if (hasAccuracy && currentHasAccuracy) {
            int accuracyDelta = (int) (location.getAccuracy() - currentBestLocation.getAccuracy());
            boolean isLessAccurate = accuracyDelta > 0;
            boolean isMoreAccurate = accuracyDelta < 0;
            
            // If the new location is more accurate, use it
            if (isMoreAccurate) {
                return true;
            }
            
            // If both have same accuracy but new one is newer, use it
            if (isNewer && Math.abs(accuracyDelta) < 5) {
                return true;
            }
        }

        // Check provider type
        boolean isFromSameProvider = isSameProvider(location.getProvider(),
                currentBestLocation.getProvider());

        if (isFromSameProvider) {
            return isNewer;
        }

        // GPS is generally better than network
        if (LocationManager.GPS_PROVIDER.equals(location.getProvider())) {
            return true;
        } else if (LocationManager.NETWORK_PROVIDER.equals(currentBestLocation.getProvider())) {
            return false;
        }

        // Default to the newer location
        return isNewer;
    }

    private static boolean isSameProvider(String provider1, String provider2) {
        if (provider1 == null || provider2 == null) {
            return false;
        }
        return provider1.equals(provider2);
    }
}